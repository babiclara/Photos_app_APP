package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.example.photos_app.service.PhotoService;
import org.example.photos_app.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/photos")
public class PhotoController {

    private final PhotoService photoService;
    private final UserService userService;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails userDetails)) {
            throw new IllegalStateException("No authenticated user");
        }
        String email = userDetails.getUsername();
        return userService.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
    }

    @GetMapping("/upload")
    public String showUploadForm() {
        return "photos/upload";
    }

    @PostMapping("/upload")
    public String handleUpload(@RequestParam("file") MultipartFile file,
                               RedirectAttributes redirectAttributes) {
        try {
            User owner = getCurrentUser();
            photoService.uploadPhoto(owner, file);
            redirectAttributes.addFlashAttribute("success", "Photo uploaded successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/photos/my";
    }

    @GetMapping("/my")
    public String myPhotos(@PageableDefault(size = 12) Pageable pageable,
                           Model model) {

        User owner = getCurrentUser();
        Page<Photo> page = photoService.getPhotosByOwner(owner, pageable);

        model.addAttribute("page", page);
        return "photos/my-photos";
    }
}
