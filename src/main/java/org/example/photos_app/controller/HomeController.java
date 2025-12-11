package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.Photo;
import org.example.photos_app.service.PhotoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PhotoService photoService;

    @GetMapping("/")
    public String index(@PageableDefault(size = 12) Pageable pageable,
                        Model model) {

        Page<Photo> page = photoService.getLatestPhotos(pageable);
        model.addAttribute("page", page);
        return "index";
    }

    @GetMapping("/photos/latest")
    public String latestPhotos(Model model) {
        Page<Photo> latest = photoService.getLatestPhotos(PageRequest.of(0, 24));
        model.addAttribute("photos", latest.getContent());
        return "photos/latest";
    }

    @GetMapping("/photos/all")
    public String allPhotos(@PageableDefault(size = 24) Pageable pageable,
                            Model model) {

        Page<Photo> page = photoService.getLatestPhotos(pageable);

        model.addAttribute("photos", page.getContent());
        model.addAttribute("page", page);
        model.addAttribute("isSearch", false);

        return "photos/latest";
    }
}
