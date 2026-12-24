package io.github.paulzzrx.petshop.controller;

import io.github.paulzzrx.petshop.dto.PetForm;
import io.github.paulzzrx.petshop.model.Pet;
import io.github.paulzzrx.petshop.model.Species;
import io.github.paulzzrx.petshop.service.BusinessException;
import io.github.paulzzrx.petshop.service.PetService;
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
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;
    private final TutorService tutorService;

    public PetController(PetService petService, TutorService tutorService) {
        this.petService = petService;
        this.tutorService = tutorService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("page", petService.search(q, page));
        model.addAttribute("q", q);
        return "pets/list";
    }

    /** /pets/new?tutorId=3 pre-selects the tutor (used by the "Add pet" button on the tutor page). */
    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long tutorId, Model model) {
        PetForm form = new PetForm();
        form.setTutorId(tutorId);
        model.addAttribute("petForm", form);
        return formView(model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("petForm") PetForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return formView(model);
        }
        try {
            Pet pet = petService.create(form);
            redirect.addFlashAttribute("success", "Pet " + pet.getName() + " created.");
            return "redirect:/tutors/" + form.getTutorId();
        } catch (BusinessException e) {
            result.reject("pet", e.getMessage());
            return formView(model);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("petForm", petService.toForm(petService.findById(id)));
        return formView(model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("petForm") PetForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return formView(model);
        }
        try {
            petService.update(id, form);
            redirect.addFlashAttribute("success", "Pet updated.");
            return "redirect:/tutors/" + form.getTutorId();
        } catch (BusinessException e) {
            result.reject("pet", e.getMessage());
            return formView(model);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Long tutorId = petService.findById(id).getTutor().getId();
        try {
            petService.delete(id);
            redirect.addFlashAttribute("success", "Pet deleted.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tutors/" + tutorId;
    }

    /** The form needs the dropdown options, both on first load and when validation fails. */
    private String formView(Model model) {
        model.addAttribute("tutors", tutorService.findAll());
        model.addAttribute("speciesList", Species.values());
        return "pets/form";
    }
}
