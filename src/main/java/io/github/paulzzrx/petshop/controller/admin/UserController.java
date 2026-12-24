package io.github.paulzzrx.petshop.controller.admin;

import io.github.paulzzrx.petshop.dto.UserForm;
import io.github.paulzzrx.petshop.model.Role;
import io.github.paulzzrx.petshop.service.BusinessException;
import io.github.paulzzrx.petshop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        model.addAttribute("roles", Role.values());
        return "admin/users/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                userService.create(form);
                redirect.addFlashAttribute("success", "User " + form.getUsername() + " created.");
                return "redirect:/admin/users";
            } catch (BusinessException e) {
                result.rejectValue("username", "duplicate", e.getMessage());
            }
        }
        form.setPassword(null); // never send the typed password back to the page
        model.addAttribute("roles", Role.values());
        return "admin/users/form";
    }

    /** @AuthenticationPrincipal gives us the logged-in user (like User.Identity in ASP.NET). */
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, @AuthenticationPrincipal UserDetails currentUser,
                         RedirectAttributes redirect) {
        try {
            var user = userService.toggleEnabled(id, currentUser.getUsername());
            redirect.addFlashAttribute("success",
                    "User " + user.getUsername() + (user.isEnabled() ? " enabled." : " disabled."));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
