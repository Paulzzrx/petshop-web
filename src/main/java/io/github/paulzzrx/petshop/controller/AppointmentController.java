package io.github.paulzzrx.petshop.controller;

import io.github.paulzzrx.petshop.dto.AppointmentForm;
import io.github.paulzzrx.petshop.model.Appointment;
import io.github.paulzzrx.petshop.service.AppointmentService;
import io.github.paulzzrx.petshop.service.BusinessException;
import io.github.paulzzrx.petshop.service.PetService;
import io.github.paulzzrx.petshop.service.ServiceTypeService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PetService petService;
    private final ServiceTypeService serviceTypeService;

    public AppointmentController(AppointmentService appointmentService, PetService petService,
                                 ServiceTypeService serviceTypeService) {
        this.appointmentService = appointmentService;
        this.petService = petService;
        this.serviceTypeService = serviceTypeService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("page", appointmentService.list(date, page));
        model.addAttribute("date", date);
        return "appointments/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long petId, Model model) {
        AppointmentForm form = new AppointmentForm();
        form.setPetId(petId);
        form.setDate(LocalDate.now());
        model.addAttribute("appointmentForm", form);
        return formView(model);
    }

    @PostMapping
    public String book(@Valid @ModelAttribute("appointmentForm") AppointmentForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return formView(model);
        }
        try {
            Appointment appointment = appointmentService.book(form);
            redirect.addFlashAttribute("success", "Appointment booked for " + appointment.getPet().getName() + ".");
            return "redirect:/appointments?date=" + appointment.getStartAt().toLocalDate();
        } catch (BusinessException e) {
            // A rule failed (e.g. slot already taken): show it as a form-level error
            result.reject("booking", e.getMessage());
            return formView(model);
        }
    }

    @PostMapping("/{id}/done")
    public String markDone(@PathVariable Long id, @RequestParam(defaultValue = "list") String from,
                           RedirectAttributes redirect) {
        try {
            appointmentService.markDone(id);
            redirect.addFlashAttribute("success", "Appointment marked as done.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return redirectBack(from);
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, @RequestParam(defaultValue = "list") String from,
                         RedirectAttributes redirect) {
        try {
            appointmentService.cancel(id);
            redirect.addFlashAttribute("success", "Appointment canceled.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return redirectBack(from);
    }

    // Only two known targets, so the user cannot be redirected to another site
    private String redirectBack(String from) {
        return "dashboard".equals(from) ? "redirect:/" : "redirect:/appointments";
    }

    private String formView(Model model) {
        model.addAttribute("pets", petService.findAll());
        model.addAttribute("serviceTypes", serviceTypeService.findActive());
        model.addAttribute("timeSlots", appointmentService.timeSlots());
        return "appointments/form";
    }
}
