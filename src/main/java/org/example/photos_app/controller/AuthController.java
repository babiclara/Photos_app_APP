package org.example.photos_app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.service.SubscriptionPackageService;
import org.example.photos_app.service.UserService;
import org.example.photos_app.web.dto.RegistrationForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

//MVC

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final SubscriptionPackageService subscriptionPackageService;

    @ModelAttribute("packages")
    public List<SubscriptionPackage> packages() {
        return subscriptionPackageService.findAll();
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String handleRegister(
            @Valid @ModelAttribute("form") RegistrationForm form,
            BindingResult bindingResult
    ) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        }

        if (!bindingResult.hasErrors() && userService.findByEmail(form.getEmail()).isPresent()) {
            bindingResult.rejectValue("email", "email.exists", "Email already in use");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        SubscriptionPackage pack = subscriptionPackageService
                .findByName(form.getPackageName())
                .orElse(null);

        if (pack == null) {
            bindingResult.rejectValue("packageName", "package.invalid", "Invalid package selected");
            return "auth/register";
        }

        userService.registerLocalUser(form.getDisplayName(), form.getEmail(), form.getPassword(), pack);
        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }
}
