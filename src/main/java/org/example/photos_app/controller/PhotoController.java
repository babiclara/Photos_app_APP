package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.example.photos_app.model.enums.UserActionType;
import org.example.photos_app.service.ImageProcessingService;
import org.example.photos_app.service.PhotoService;
import org.example.photos_app.service.UserActionLogService;
import org.example.photos_app.service.UserService;
import org.example.photos_app.util.PhotoSearchHelper;
import org.example.photos_app.web.dto.DownloadOptions;
import org.example.photos_app.web.dto.ProcessedImageResult;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

//ADAPTER - converting authentification and OAuth2User to user
//Adapt external representation (security principal) into internal domain object (User)

@Controller
@RequiredArgsConstructor
@RequestMapping("/photos")
public class PhotoController {

    private final PhotoService photoService;
    private final UserService userService;
    private final ImageProcessingService imageProcessingService;
    private final UserActionLogService userActionLogService;



    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new IllegalStateException("No authenticated user");
        }

        if (auth instanceof OAuth2AuthenticationToken oauthToken) {
            return resolveOAuth2User(oauthToken);
        }

        if (auth.getPrincipal() instanceof UserDetails userDetails) {
            String email = userDetails.getUsername();
            return userService.findByEmail(email)
                    .orElseThrow(() -> new IllegalStateException("User not found: " + email));
        }

        throw new IllegalStateException("Unsupported authentication type: " + auth.getClass());
    }

    private User resolveOAuth2User(OAuth2AuthenticationToken oauthToken) {
        OAuth2User oAuth2User = oauthToken.getPrincipal();
        String registrationId = oauthToken.getAuthorizedClientRegistrationId();

        String email;
        String displayName;

        if ("google".equals(registrationId)) {
            email = (String) oAuth2User.getAttribute("email");
            displayName = (String) oAuth2User.getAttribute("name");
        } else if ("github".equals(registrationId)) {
            email = (String) oAuth2User.getAttribute("email");
            String login = (String) oAuth2User.getAttribute("login");

            if (email == null && login != null) {
                email = login + "@github.local";
            }

            displayName = (String) oAuth2User.getAttribute("name");
            if (displayName == null) {
                displayName = login;
            }
        } else {
            throw new IllegalStateException("Unsupported OAuth2 provider: " + registrationId);
        }

        if (email == null) {
            throw new IllegalStateException("Cannot determine email for OAuth2 user");
        }

        String providerUserId = oAuth2User.getName();

        return userService.handleOAuthLogin(registrationId, email, displayName, providerUserId);
    }


    @GetMapping("/upload")
    public String showUploadForm() {
        return "photos/upload";
    }

    @PostMapping("/upload")
    public String handleUpload(@RequestParam("file") MultipartFile file,
                               @RequestParam(value = "description", required = false) String description,
                               @RequestParam(value = "hashtags", required = false) String rawHashtags,
                               @RequestParam(value = "format", defaultValue = "ORIGINAL") String format,
                               @RequestParam(value = "resizeOption", defaultValue = "ORIGINAL") String resizeOption,
                               RedirectAttributes redirectAttributes) {
        try {
            User owner = getCurrentUser();
            photoService.uploadPhoto(owner, file, description, rawHashtags, format, resizeOption);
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

    @GetMapping("/search")
    public String searchPhotos(@RequestParam(required = false) String hashtag,
                               @RequestParam(required = false) String author,
                               @RequestParam(required = false) Long minSize,
                               @RequestParam(required = false) Long maxSize,
                               @RequestParam(required = false) String from,
                               @RequestParam(required = false) String to,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "24") int size,
                               @RequestParam(name = "showAll", defaultValue = "false") boolean showAll,
                               Model model) {

        LocalDateTime fromDt = parseDateTime(from);
        LocalDateTime toDt = parseDateTime(to);

        if (!PhotoSearchHelper.hasAnyFilter(hashtag, author, minSize, maxSize, fromDt, toDt)) {
            return "redirect:/photos/all?showAll=" + showAll;
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "uploadDateTime"));
        Page<Photo> basePage = photoService.search(
                minSize,
                maxSize,
                fromDt,
                toDt,
                pageable
        );

        List<Photo> filtered = PhotoSearchHelper.applyTextFilters(basePage.getContent(), hashtag, author);

        model.addAttribute("photos", filtered);
        model.addAttribute("page", basePage);
        model.addAttribute("isSearch", true);
        model.addAttribute("showAll", showAll);

        model.addAttribute("hashtag", hashtag);
        model.addAttribute("author", author);
        model.addAttribute("minSize", minSize);
        model.addAttribute("maxSize", maxSize);
        model.addAttribute("from", from);
        model.addAttribute("to", to);

        return "photos/latest";
    }


    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value);
    }


    @PostMapping("/{id}/edit")
    public String editPhoto(@PathVariable Long id,
                            @RequestParam String description,
                            @RequestParam(required = false) String hashtags,
                            @RequestHeader(value = "Referer", required = false) String referer,
                            RedirectAttributes redirectAttributes) {

        try {
            User currentUser = getCurrentUser();

            boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            photoService.updatePhotoDetails(id, currentUser, description, hashtags, isAdmin);
            redirectAttributes.addFlashAttribute("success", "Photo updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:" + (referer != null ? referer : "/photos/my");
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadPhoto(
            @PathVariable Long id,
            @RequestParam(defaultValue = "ORIGINAL") String mode,
            @RequestParam(defaultValue = "ORIGINAL") String format,
            @RequestParam(defaultValue = "ORIGINAL") String resizeOption,
            @RequestParam(defaultValue = "false") boolean sepia,
            @RequestParam(defaultValue = "false") boolean blur,
            @RequestParam(defaultValue = "MEDIUM") String blurStrength
    ) {
        User currentUser = getCurrentUser();

        Photo photo = photoService.getById(id);

        if (photo == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "there is no photo to download.");
        }



        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = photo.getOwner() != null && photo.getOwner().getId().equals(currentUser.getId());

        if (!isOwner && !isAdmin) {
            throw new IllegalStateException("You are not allowed to download this photo.");
        }

        if ("ORIGINAL".equalsIgnoreCase(mode)) {

            Path originalPath;
            try {
                originalPath = resolveOriginalPath(photo);
            } catch (IllegalStateException ex) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "There is no photo to download."
                );
            }

            Resource resource = new FileSystemResource(originalPath);
            userActionLogService.log(
                    currentUser,
                    UserActionType.DOWNLOAD_PHOTO,
                    "Downloaded original photo"
            );

            String downloadName = (photo.getOriginalFilename() != null && !photo.getOriginalFilename().isBlank())
                    ? photo.getOriginalFilename()
                    : "photo";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        }

        DownloadOptions options = DownloadOptions.builder()
                .format(format)
                .resizeOption(resizeOption)
                .sepia(sepia)
                .blur(blur)
                .blurStrength(blurStrength)
                .build();

        Path originalPath = resolveOriginalPath(photo);

        ProcessedImageResult result = imageProcessingService.process(
                originalPath,
                photo.getOriginalFilename(),
                options
        );



        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.getOutputFilename() + "\"")
                .contentType(MediaType.parseMediaType(result.getContentType()))
                .body(result.getBytes());
    }


    private Path resolveOriginalPath(Photo photo) {
        Path path = Paths.get(photo.getOriginalFilePath());
        if (!path.isAbsolute() && path.getParent() == null) {
            path = Paths.get("uploads").resolve(path);
        }
        if (!path.toFile().exists()) {
            throw new IllegalStateException(
                    "Original file not found on disk: " + path.toAbsolutePath()
            );
        }
        return path;
    }

    @PostMapping("/{id}/delete")
    public String deletePhoto(@PathVariable Long id, RedirectAttributes ra) {
        User currentUser = getCurrentUser();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        photoService.deletePhoto(id, currentUser, isAdmin);
        ra.addFlashAttribute("success", "Photo deleted.");
        return "redirect:/photos/all";
    }

}
