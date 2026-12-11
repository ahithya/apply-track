package com.applytrack.applytrack.controller;

import com.applytrack.applytrack.model.AppUser;
import com.applytrack.applytrack.service.ApplicationService;
import com.applytrack.applytrack.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InterviewController {
    private final ApplicationService applicationService;
    private final UserService userService;

    public InterviewController(ApplicationService applicationService, UserService userService) {
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping("/interviews")
    public String interviews(@AuthenticationPrincipal UserDetails principal, Model model) {
        AppUser user = userService.findByEmail(principal.getUsername());
        model.addAttribute("upcoming", applicationService.allUpcomingInterviews(user.getId()));
        model.addAttribute("overdue", applicationService.overdueInterviews(user.getId()));
        model.addAttribute("userName", user.getName());
        model.addAttribute("activePage", "interviews");
        return "interviews";
    }
}
