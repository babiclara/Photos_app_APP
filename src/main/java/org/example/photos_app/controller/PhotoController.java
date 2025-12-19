package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.example.photos_app.model.enums.UserActionType;
import org.example.photos_app.service.*;
import org.example.photos_app.util.PhotoSearchHelper;
import org.example.photos_app.web.dto.DownloadOptions;
import org.example.photos_app.web.dto.ProcessedImageResult;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/photos")
public class PhotoController {

    private final PhotoService photoService;
    private final ImageProcessingService imageProcessingService;
    private final UserActionLogService userActionLogService;
    private final CurrentUserService currentUserService;
    private final UserService userService;

    private User requireCurrentUser() {
        return currentUserService.getRequiredCurrentUser();
    }

    private boolean isAdmin() {
        return currentUserService.isCurrentUserAdmin();
    }

    @GetMapping("/upload")
    public String showUploadForm(Model model) {
        User user = requireCurrentUser();
        userService.normalizeDailyUsage(user);

        model.addAttribute("user", user);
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
            User owner = requireCurrentUser();
            photoService.uploadPhoto(owner, file, description, rawHashtags, format, resizeOption);
            redirectAttributes.addFlashAttribute("success", "Photo uploaded successfully.");
        } catch (IllegalStateException | IllegalArgumentException | IOException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/photos/my";
    }

    @GetMapping("/my")
    public String myPhotos(@PageableDefault(size = 12) Pageable pageable, Model model) {
        User owner = requireCurrentUser();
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
                               Model model) {

        LocalDateTime fromDt = parseDateTime(from);
        LocalDateTime toDt = parseDateTime(to);

        if (!PhotoSearchHelper.hasAnyFilter(hashtag, author, minSize, maxSize, fromDt, toDt)) {
            return "redirect:/photos/all";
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

        model.addAttribute("hashtag", hashtag);
        model.addAttribute("author", author);
        model.addAttribute("minSize", minSize);
        model.addAttribute("maxSize", maxSize);
        model.addAttribute("from", from);
        model.addAttribute("to", to);

        return "photos/latest";
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) return null;
        return LocalDateTime.parse(value);
    }

    @PostMapping("/{id}/edit")
    public String editPhoto(@PathVariable Long id,
                            @RequestParam String description,
                            @RequestParam(required = false) String hashtags,
                            @RequestHeader(value = "Referer", required = false) String referer,
                            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = requireCurrentUser();
            photoService.updatePhotoDetails(id, currentUser, description, hashtags, isAdmin());
            redirectAttributes.addFlashAttribute("success", "Photo updated successfully.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:" + (referer != null ? referer : "/photos/my");
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadPhoto(@PathVariable Long id,
                                           @RequestParam(defaultValue = "ORIGINAL") String mode,
                                           @RequestParam(defaultValue = "ORIGINAL") String format,
                                           @RequestParam(defaultValue = "ORIGINAL") String resizeOption,
                                           @RequestParam(defaultValue = "false") boolean sepia,
                                           @RequestParam(defaultValue = "false") boolean blur,
                                           @RequestParam(defaultValue = "MEDIUM") String blurStrength) {

        User currentUser = requireCurrentUser();

        Photo photo;
        try {
            photo = photoService.getById(id);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no photo to download.");
        }

        boolean owner = photo.getOwner() != null && photo.getOwner().getId().equals(currentUser.getId());
        boolean admin = isAdmin();
        if (!owner && !admin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to download this photo.");
        }

        if ("ORIGINAL".equalsIgnoreCase(mode)) {
            Path originalPath = resolveOriginalPath(photo);
            Resource resource = new FileSystemResource(originalPath);

            userActionLogService.log(currentUser, UserActionType.DOWNLOAD_PHOTO, "Downloaded original photo");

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

        userActionLogService.log(
                currentUser,
                UserActionType.DOWNLOAD_PHOTO,
                "Downloaded processed photo (format=" + format + ", resize=" + resizeOption
                        + ", sepia=" + sepia + ", blur=" + blur + ", strength=" + blurStrength + ")"
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.getOutputFilename() + "\"")
                .contentType(MediaType.parseMediaType(result.getContentType()))
                .body(result.getBytes());
    }

    private Path resolveOriginalPath(Photo photo) {
        if (photo.getOriginalFilePath() == null || photo.getOriginalFilePath().isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no photo to download.");
        }

        Path path = Paths.get(photo.getOriginalFilePath());

        if (!path.isAbsolute()) {
            path = Paths.get("uploads").resolve(path);
        }

        if (!path.toFile().exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no photo to download.");
        }
        return path;
    }

    @PostMapping("/{id}/delete")
    public String deletePhoto(@PathVariable Long id, RedirectAttributes ra) {
        User currentUser = requireCurrentUser();
        photoService.deletePhoto(id, currentUser, isAdmin());
        ra.addFlashAttribute("success", "Photo deleted.");
        return "redirect:/photos/all";
    }

    @GetMapping("/latest")
    public String latestPhotos(Model model) {
        Page<Photo> latest = photoService.getLatestPhotos(PageRequest.of(0, 24));

        model.addAttribute("photos", latest.getContent());
        model.addAttribute("page", latest);
        model.addAttribute("isSearch", false);

        return "photos/latest";
    }


    @GetMapping("/all")
    public String allPhotos(@PageableDefault(size = 8, sort = "uploadDateTime", direction = Sort.Direction.DESC)
                            Pageable pageable,
                            Model model) {

        Page<Photo> photoPage = photoService.getLatestPhotos(pageable);

        model.addAttribute("photos", photoPage.getContent());
        model.addAttribute("page", photoPage);
        model.addAttribute("isSearch", false);

        return "photos/latest";
    }


}
