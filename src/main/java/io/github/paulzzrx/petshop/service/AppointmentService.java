package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.AppointmentForm;
import io.github.paulzzrx.petshop.model.Appointment;
import io.github.paulzzrx.petshop.model.AppointmentStatus;
import io.github.paulzzrx.petshop.model.Pet;
import io.github.paulzzrx.petshop.model.ServiceType;
import io.github.paulzzrx.petshop.repository.AppointmentRepository;
import io.github.paulzzrx.petshop.repository.PetRepository;
import io.github.paulzzrx.petshop.repository.ServiceTypeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Booking rules live here (not in the controller), so they are easy to unit test.
 */
@Service
public class AppointmentService {

    public static final int PAGE_SIZE = 10;
    public static final int SLOT_MINUTES = 30;
    public static final LocalTime OPENING_TIME = LocalTime.of(8, 0);
    public static final LocalTime CLOSING_TIME = LocalTime.of(18, 0);

    private final AppointmentRepository appointmentRepository;
    private final PetRepository petRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final Clock clock;

    public AppointmentService(AppointmentRepository appointmentRepository, PetRepository petRepository,
                              ServiceTypeRepository serviceTypeRepository, Clock clock) {
        this.appointmentRepository = appointmentRepository;
        this.petRepository = petRepository;
        this.serviceTypeRepository = serviceTypeRepository;
        this.clock = clock;
    }

    /**
     * Books a service for a pet. Rules:
     * the service must be active, the slot must be a 30-minute slot inside opening hours,
     * it cannot be in the past, and nobody else can hold the same slot (canceled ones don't count).
     */
    @Transactional
    public Appointment book(AppointmentForm form) {
        Pet pet = petRepository.findById(form.getPetId())
                .orElseThrow(() -> new BusinessException("The selected pet does not exist."));
        ServiceType serviceType = serviceTypeRepository.findById(form.getServiceTypeId())
                .orElseThrow(() -> new BusinessException("The selected service does not exist."));

        if (!serviceType.isActive()) {
            throw new BusinessException("This service is not offered anymore.");
        }

        LocalTime time = form.getTime();
        if (time.getMinute() % SLOT_MINUTES != 0 || time.getSecond() != 0) {
            throw new BusinessException("Appointments start on the hour or half hour (e.g. 09:00, 09:30).");
        }
        if (time.isBefore(OPENING_TIME) || !time.isBefore(CLOSING_TIME)) {
            throw new BusinessException("The shop is open from 08:00 to 18:00.");
        }

        LocalDateTime startAt = LocalDateTime.of(form.getDate(), time);
        if (startAt.isBefore(LocalDateTime.now(clock))) {
            throw new BusinessException("You cannot book an appointment in the past.");
        }

        // The shop has one grooming table, so one appointment per slot
        if (appointmentRepository.existsByStartAtAndStatusNot(startAt, AppointmentStatus.CANCELED)) {
            throw new BusinessException("This time slot is already booked. Please choose another time.");
        }

        Appointment appointment = new Appointment();
        appointment.setPet(pet);
        appointment.setServiceType(serviceType);
        appointment.setStartAt(startAt);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setPrice(serviceType.getPrice()); // price snapshot
        appointment.setNotes(form.getNotes() == null || form.getNotes().isBlank() ? null : form.getNotes().trim());
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment markDone(Long id) {
        Appointment appointment = findById(id);
        requireScheduled(appointment);
        appointment.setStatus(AppointmentStatus.DONE);
        return appointment;
    }

    @Transactional
    public Appointment cancel(Long id) {
        Appointment appointment = findById(id);
        requireScheduled(appointment);
        appointment.setStatus(AppointmentStatus.CANCELED);
        return appointment;
    }

    @Transactional(readOnly = true)
    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Appointment> findToday() {
        LocalDate today = LocalDate.now(clock);
        return appointmentRepository.findByStartAtBetweenOrderByStartAtAsc(
                today.atStartOfDay(), today.plusDays(1).atStartOfDay());
    }

    /** All appointments (newest first) or just one day (earliest first). */
    @Transactional(readOnly = true)
    public Page<Appointment> list(LocalDate date, int page) {
        if (date == null) {
            return appointmentRepository.findAll(
                    PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("startAt").descending()));
        }
        return appointmentRepository.findByStartAtBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay(),
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("startAt")));
    }

    @Transactional(readOnly = true)
    public long countScheduled() {
        return appointmentRepository.countByStatus(AppointmentStatus.SCHEDULED);
    }

    /** 08:00, 08:30 ... 17:30 for the time dropdown. */
    public List<LocalTime> timeSlots() {
        List<LocalTime> slots = new ArrayList<>();
        for (LocalTime t = OPENING_TIME; t.isBefore(CLOSING_TIME); t = t.plusMinutes(SLOT_MINUTES)) {
            slots.add(t);
        }
        return slots;
    }

    private void requireScheduled(Appointment appointment) {
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new BusinessException("Only scheduled appointments can be changed. This one is "
                    + appointment.getStatus().name().toLowerCase() + ".");
        }
    }
}
