package io.github.paulzzrx.petshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    /** Shows our own login page. The POST /login is handled by Spring Security itself. */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
