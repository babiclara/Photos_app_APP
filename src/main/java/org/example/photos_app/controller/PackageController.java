package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;
import org.example.photos_app.service.SubscriptionPackageService;
import org.example.photos_app.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class PackageController {

    private final UserService userService;
    private final SubscriptionPackageService subscriptionPackageService;

    @GetMapping("/packages/change")
    public String showChangePackagePage(@ModelAttribute("currentUser") User currentUser,
                                        Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }

        List<SubscriptionPackage> packages = subscriptionPackageService.findAll();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("packages", packages);

        return "user/change-package";
    }

    @PostMapping("/packages/change")
    public String submitChangePackage(@ModelAttribute("currentUser") User currentUser,
                                      @RequestParam("selectedPackageId") Long selectedPackageId,
                                      Model model) {

        if (currentUser == null) {
            return "redirect:/login";
        }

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

    @GetMapping("/usage")
    public String showUsage(@ModelAttribute("currentUser") User currentUser,
                            Model model) {

        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("subscriptionPackage", currentUser.getSubscriptionPackage());

        return "user/usage";
    }

}
