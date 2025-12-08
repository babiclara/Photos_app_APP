package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;
import org.example.photos_app.service.SubscriptionPackageService;
import org.example.photos_app.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PackageController {

    private final UserService userService;
    private final SubscriptionPackageService subscriptionPackageService;

    @GetMapping("/packages/change")
    public String showChangePackagePage(@AuthenticationPrincipal UserDetails principal, Model model) {

        User currentUser = userService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        List<SubscriptionPackage> packages = subscriptionPackageService.findAll();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("packages", packages);

        return "user/change-package";
    }

    @PostMapping("/packages/change")
    public String submitChangePackage(@AuthenticationPrincipal UserDetails principal,
                                      @RequestParam("selectedPackageId") Long selectedPackageId,
                                      Model model) {

        User currentUser = userService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        SubscriptionPackage newPackage = subscriptionPackageService.findById(selectedPackageId)
                .orElseThrow(() -> new IllegalStateException("Package not found"));

        try {
            userService.changeUserPackage(currentUser, newPackage);
            model.addAttribute("successMessage", "Package change requested successfully.");
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
        }

        List<SubscriptionPackage> packages = subscriptionPackageService.findAll();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("packages", packages);

        return "user/change-package";
    }

    @GetMapping("/user/usage")
    public String showUsage(@AuthenticationPrincipal UserDetails principal, Model model) {
        User currentUser = userService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        model.addAttribute("currentUser", currentUser);
        return "user/usage";
    }

}
