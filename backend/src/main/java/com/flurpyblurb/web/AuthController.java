package com.flurpyblurb.web;

import com.flurpyblurb.service.PlayerService;
import com.flurpyblurb.web.Forms.RegisterForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/** Сторінки логіну й реєстрації. Сам логін обробляє Spring Security (POST /login). */
@Controller
public class AuthController {

    private final PlayerService playerService;

    public AuthController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult errors) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            errors.rejectValue("confirmPassword", "mismatch", "Паролі не збігаються");
        }
        if (errors.hasErrors()) {
            return "register";
        }
        try {
            playerService.register(form.getUsername(), form.getEmail(), form.getPassword());
        } catch (ResponseStatusException e) {
            errors.reject("conflict", e.getReason());
            return "register";
        }
        return "redirect:/login?registered";
    }
}
