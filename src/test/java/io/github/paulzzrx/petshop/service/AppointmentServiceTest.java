package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.AppointmentForm;
import io.github.paulzzrx.petshop.model.Appointment;
import io.github.paulzzrx.petshop.model.AppointmentStatus;
import io.github.paulzzrx.petshop.model.Pet;
import io.github.paulzzrx.petshop.model.ServiceType;
import io.github.paulzzrx.petshop.repository.AppointmentRepository;
import io.github.paulzzrx.petshop.repository.PetRepository;
import io.github.paulzzrx.petshop.repository.ServiceTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pure unit tests: no Spring, no database. Repositories are Mockito mocks.
 */
@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    // "Now" is always 2026-03-10 09:00 in these tests
    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final Clock FIXED_CLOCK = Clock.fixed(
            LocalDateTime.of(2026, 3, 10, 9, 0).atZone(ZONE).toInstant(), ZONE);

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private PetRepository petRepository;
    @Mock
    private ServiceTypeRepository serviceTypeRepository;

    private AppointmentService service;
    private Pet thor;
    private ServiceType bath;

    @BeforeEach
    void setUp() {
        service = new AppointmentService(appointmentRepository, petRepository, serviceTypeRepository, FIXED_CLOCK);

        thor = new Pet();
        thor.setId(1L);
        thor.setName("Thor");

        bath = new ServiceType();
        bath.setId(2L);
        bath.setName("Bath");
        bath.setPrice(new BigDecimal("60.00"));
        bath.setDurationMinutes(60);
        bath.setActive(true);
    }

    private AppointmentForm form(LocalDate date, LocalTime time) {
        AppointmentForm form = new AppointmentForm();
        form.setPetId(1L);
        form.setServiceTypeId(2L);
        form.setDate(date);
        form.setTime(time);
        return form;
    }

    private void petAndServiceExist() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(thor));
        when(serviceTypeRepository.findById(2L)).thenReturn(Optional.of(bath));
    }

    @Test
    void book_freeSlot_savesScheduledAppointmentWithPriceSnapshot() {
        petAndServiceExist();
        LocalDateTime slot = LocalDateTime.of(2026, 3, 11, 10, 30);
        when(appointmentRepository.existsByStartAtAndStatusNot(slot, AppointmentStatus.CANCELED)).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(call -> call.getArgument(0));

        Appointment saved = service.book(form(slot.toLocalDate(), slot.toLocalTime()));

        assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
        assertThat(saved.getStartAt()).isEqualTo(slot);
        assertThat(saved.getPrice()).isEqualByComparingTo("60.00");
        assertThat(saved.getPet()).isSameAs(thor);
    }

    @Test
    void book_slotAlreadyTaken_throwsAndDoesNotSave() {
        petAndServiceExist();
        LocalDateTime slot = LocalDateTime.of(2026, 3, 11, 10, 0);
        // canceled appointments are ignored by the query, so only active ones block the slot
        when(appointmentRepository.existsByStartAtAndStatusNot(slot, AppointmentStatus.CANCELED)).thenReturn(true);

        assertThatThrownBy(() -> service.book(form(slot.toLocalDate(), slot.toLocalTime())))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already booked");
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void book_inThePast_throws() {
        petAndServiceExist();

        assertThatThrownBy(() -> service.book(form(LocalDate.of(2026, 3, 10), LocalTime.of(8, 30))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("past");
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void book_timeNotOnHalfHour_throws() {
        petAndServiceExist();

        assertThatThrownBy(() -> service.book(form(LocalDate.of(2026, 3, 11), LocalTime.of(10, 15))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("half hour");
    }

    @Test
    void book_outsideOpeningHours_throws() {
        petAndServiceExist();

        assertThatThrownBy(() -> service.book(form(LocalDate.of(2026, 3, 11), LocalTime.of(18, 0))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("08:00 to 18:00");
    }

    @Test
    void book_inactiveService_throws() {
        bath.setActive(false);
        petAndServiceExist();

        assertThatThrownBy(() -> service.book(form(LocalDate.of(2026, 3, 11), LocalTime.of(10, 0))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not offered");
    }

    @Test
    void markDone_scheduledAppointment_becomesDone() {
        Appointment appointment = new Appointment();
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(appointment));

        service.markDone(5L);

        assertThat(appointment.getStatus()).isEqualTo(AppointmentStatus.DONE);
    }

    @Test
    void cancel_appointmentAlreadyDone_throws() {
        Appointment appointment = new Appointment();
        appointment.setStatus(AppointmentStatus.DONE);
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> service.cancel(5L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only scheduled");
        assertThat(appointment.getStatus()).isEqualTo(AppointmentStatus.DONE);
    }

    @Test
    void markDone_canceledAppointment_throws() {
        Appointment appointment = new Appointment();
        appointment.setStatus(AppointmentStatus.CANCELED);
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> service.markDone(5L)).isInstanceOf(BusinessException.class);
    }

    @Test
    void timeSlots_areEveryThirtyMinutesFromOpeningToClosing() {
        assertThat(service.timeSlots())
                .hasSize(20)
                .startsWith(LocalTime.of(8, 0))
                .endsWith(LocalTime.of(17, 30));
    }
}
