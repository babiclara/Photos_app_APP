package org.example.photos_app.controller;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.UserActionLog;
import org.example.photos_app.service.UserActionLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminLogController {

    private final UserActionLogService userActionLogService;

    @GetMapping("/logs")
    public String viewAllLogs(
            @PageableDefault(size = 20) Pageable pageable,
            Model model
    ) {
        Page<UserActionLog> logs = userActionLogService.getAllLogs(pageable);
        model.addAttribute("logs", logs);
        return "admin/logs";
    }
}
