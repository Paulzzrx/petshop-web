package io.github.paulzzrx.petshop.controller.admin;

import io.github.paulzzrx.petshop.dto.ServiceTypeForm;
import io.github.paulzzrx.petshop.service.BusinessException;
import io.github.paulzzrx.petshop.service.ServiceTypeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Services and prices. Everything under /admin requires ROLE_ADMIN (see SecurityConfig).
 */
@Controller
@RequestMapping("/admin/services")
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    public ServiceTypeController(ServiceTypeService serviceTypeService) {
        this.serviceTypeService = serviceTypeService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("serviceTypes", serviceTypeService.findAll());
        return "admin/services/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("serviceTypeForm", new ServiceTypeForm());
        return "admin/services/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("serviceTypeForm") ServiceTypeForm form, BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/services/form";
        }
        try {
            serviceTypeService.create(form);
        } catch (BusinessException e) {
            result.rejectValue("name", "duplicate", e.getMessage());
            return "admin/services/form";
        }
        redirect.addFlashAttribute("success", "Service created.");
        return "redirect:/admin/services";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("serviceTypeForm", serviceTypeService.toForm(serviceTypeService.findById(id)));
        return "admin/services/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("serviceTypeForm") ServiceTypeForm form,
                         BindingResult result, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return "admin/services/form";
        }
        try {
            serviceTypeService.update(id, form);
        } catch (BusinessException e) {
            result.rejectValue("name", "duplicate", e.getMessage());
            return "admin/services/form";
        }
        redirect.addFlashAttribute("success", "Service updated.");
        return "redirect:/admin/services";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            serviceTypeService.delete(id);
            redirect.addFlashAttribute("success", "Service deleted.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/services";
    }
}
