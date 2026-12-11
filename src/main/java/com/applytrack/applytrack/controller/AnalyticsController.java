package com.applytrack.applytrack.controller;

import com.applytrack.applytrack.model.AppUser;
import com.applytrack.applytrack.service.DashboardService;
import com.applytrack.applytrack.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AnalyticsController {
    private final DashboardService dashboardService;
    private final UserService userService;

    public AnalyticsController(DashboardService dashboardService, UserService userService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
    }

    @GetMapping("/analytics")
    public String analytics(@AuthenticationPrincipal UserDetails principal, Model model) {
        AppUser user = userService.findByEmail(principal.getUsername());
        model.addAttribute("stats", dashboardService.getDashboard(user.getId()));
        model.addAttribute("userName", user.getName());
        model.addAttribute("activePage", "analytics");
        return "analytics";
    }
}
