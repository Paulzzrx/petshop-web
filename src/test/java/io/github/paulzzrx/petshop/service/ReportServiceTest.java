package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.MonthlyRevenue;
import io.github.paulzzrx.petshop.model.Appointment;
import io.github.paulzzrx.petshop.model.AppointmentStatus;
import io.github.paulzzrx.petshop.repository.AppointmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private ReportService reportService;

    private Appointment done(String startAt, String price) {
        Appointment appointment = new Appointment();
        appointment.setStartAt(LocalDateTime.parse(startAt));
        appointment.setPrice(new BigDecimal(price));
        appointment.setStatus(AppointmentStatus.DONE);
        return appointment;
    }

    @Test
    void monthlyRevenue_groupsDoneAppointmentsByMonth_newestFirst() {
        when(appointmentRepository.findByStatus(AppointmentStatus.DONE)).thenReturn(List.of(
                done("2026-01-05T10:00", "60.00"),
                done("2026-02-10T09:00", "85.00"),
                done("2026-01-20T14:30", "130.00")));

        List<MonthlyRevenue> report = reportService.monthlyRevenue();

        assertThat(report).hasSize(2);
        assertThat(report.get(0).month()).isEqualTo(YearMonth.of(2026, 2));
        assertThat(report.get(0).total()).isEqualByComparingTo("85.00");
        assertThat(report.get(1).month()).isEqualTo(YearMonth.of(2026, 1));
        assertThat(report.get(1).appointments()).isEqualTo(2);
        assertThat(report.get(1).total()).isEqualByComparingTo("190.00");
    }

    @Test
    void monthlyRevenue_noDoneAppointments_isEmpty() {
        when(appointmentRepository.findByStatus(AppointmentStatus.DONE)).thenReturn(List.of());

        assertThat(reportService.monthlyRevenue()).isEmpty();
    }
}
