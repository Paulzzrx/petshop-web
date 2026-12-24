package io.github.paulzzrx.petshop.controller;

import io.github.paulzzrx.petshop.dto.TutorForm;
import io.github.paulzzrx.petshop.model.Tutor;
import io.github.paulzzrx.petshop.service.BusinessException;
import io.github.paulzzrx.petshop.service.TutorService;
import jakarta.validation.Valid;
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

@Controller
@RequestMapping("/tutors")
public class TutorController {

    private final TutorService tutorService;

    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("page", tutorService.search(q, page));
        model.addAttribute("q", q);
        return "tutors/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("tutorForm", new TutorForm());
        return "tutors/form";
    }

    // Post/Redirect/Get: on success we redirect, so refreshing the page does not submit twice
    @PostMapping
    public String create(@Valid @ModelAttribute("tutorForm") TutorForm form, BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "tutors/form"; // same page again, now with the field errors
        }
        Tutor tutor = tutorService.create(form);
        redirect.addFlashAttribute("success", "Tutor " + tutor.getName() + " created.");
        return "redirect:/tutors/" + tutor.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("tutor", tutorService.findById(id));
        return "tutors/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("tutorForm", tutorService.toForm(tutorService.findById(id)));
        return "tutors/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("tutorForm") TutorForm form,
                         BindingResult result, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return "tutors/form";
        }
        tutorService.update(id, form);
        redirect.addFlashAttribute("success", "Tutor updated.");
        return "redirect:/tutors/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            tutorService.delete(id);
            redirect.addFlashAttribute("success", "Tutor deleted.");
            return "redirect:/tutors";
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/tutors/" + id;
        }
    }
}
