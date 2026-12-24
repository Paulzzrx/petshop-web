package io.github.paulzzrx.petshop.controller.admin;

import io.github.paulzzrx.petshop.dto.MonthlyRevenue;
import io.github.paulzzrx.petshop.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/admin/reports/revenue")
    public String revenue(Model model) {
        List<MonthlyRevenue> rows = reportService.monthlyRevenue();
        BigDecimal grandTotal = rows.stream().map(MonthlyRevenue::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalAppointments = rows.stream().mapToLong(MonthlyRevenue::appointments).sum();
        // The biggest month is the 100% width of the little bars in the table
        BigDecimal maxTotal = rows.stream().map(MonthlyRevenue::total).max(BigDecimal::compareTo).orElse(BigDecimal.ONE);

        model.addAttribute("maxTotal", maxTotal);

        model.addAttribute("rows", rows);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("totalAppointments", totalAppointments);
        return "admin/reports/revenue";
    }
}
