package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;
import org.example.photos_app.service.SubscriptionPackageService;
import org.example.photos_app.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;
    private final SubscriptionPackageService packageService;

    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userService.findAllUsers();
        List<SubscriptionPackage> packages = packageService.findAll();

        model.addAttribute("users", users);
        model.addAttribute("packages", packages);
        return "admin/users";
    }

    @PostMapping("/{id}/package")
    public String updateUserPackage(@PathVariable Long id,
                                    @RequestParam Long packageId,
                                    @RequestHeader(value = "Referer", required = false) String referer,
                                    RedirectAttributes ra) {
        try {
            userService.adminUpdateUserPackage(id, packageId);
            ra.addFlashAttribute("success", "User package updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + (referer != null ? referer : "/admin/users");
    }
}
