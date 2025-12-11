package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.Photo;
import org.example.photos_app.service.PhotoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
    public String allPhotos(@RequestParam(name = "showAll", defaultValue = "false") boolean showAll,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "24") int size,
                            Model model) {

        Page<Photo> photoPage;

        if (showAll) {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "uploadDateTime"));
            photoPage = photoService.getLatestPhotos(pageable);
        } else {
            Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "uploadDateTime"));
            photoPage = photoService.getLatestPhotos(pageable);
        }

        model.addAttribute("photos", photoPage.getContent());
        model.addAttribute("page", photoPage);
        model.addAttribute("showAll", showAll);
        model.addAttribute("isSearch", false); // not in search mode

        return "photos/latest";
    }
}