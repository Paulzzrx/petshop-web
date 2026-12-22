package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.MonthlyRevenue;
import io.github.paulzzrx.petshop.model.Appointment;
import io.github.paulzzrx.petshop.model.AppointmentStatus;
import io.github.paulzzrx.petshop.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class ReportService {

    private final AppointmentRepository appointmentRepository;

    public ReportService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Revenue per month, counting only DONE appointments. Newest month first.
     * Grouping is done in Java to keep it simple and database-independent.
     */
    @Transactional(readOnly = true)
    public List<MonthlyRevenue> monthlyRevenue() {
        Map<YearMonth, BigDecimal> totals = new TreeMap<>(Comparator.reverseOrder());
        Map<YearMonth, Long> counts = new TreeMap<>();

        for (Appointment appointment : appointmentRepository.findByStatus(AppointmentStatus.DONE)) {
            YearMonth month = YearMonth.from(appointment.getStartAt());
            totals.merge(month, appointment.getPrice(), BigDecimal::add);
            counts.merge(month, 1L, Long::sum);
        }

        List<MonthlyRevenue> report = new ArrayList<>();
        for (Map.Entry<YearMonth, BigDecimal> entry : totals.entrySet()) {
            report.add(new MonthlyRevenue(entry.getKey(), counts.get(entry.getKey()), entry.getValue()));
        }
        return report;
    }
}
