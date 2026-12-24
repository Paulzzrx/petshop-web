package io.github.paulzzrx.petshop.controller;

import io.github.paulzzrx.petshop.service.AppointmentService;
import io.github.paulzzrx.petshop.service.PetService;
import io.github.paulzzrx.petshop.service.TutorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class DashboardController {

    private final TutorService tutorService;
    private final PetService petService;
    private final AppointmentService appointmentService;

    public DashboardController(TutorService tutorService, PetService petService,
                               AppointmentService appointmentService) {
        this.tutorService = tutorService;
        this.petService = petService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        // Model works like ViewBag/ViewData in ASP.NET: values the template can read
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("todayAppointments", appointmentService.findToday());
        model.addAttribute("tutorCount", tutorService.count());
        model.addAttribute("petCount", petService.count());
        model.addAttribute("scheduledCount", appointmentService.countScheduled());
        return "dashboard";
    }
}
