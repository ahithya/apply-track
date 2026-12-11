package com.applytrack.applytrack.controller;

import com.applytrack.applytrack.dto.ProfileForm;
import com.applytrack.applytrack.model.AppUser;
import com.applytrack.applytrack.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {
    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails principal, Model model) {
        AppUser user = userService.findByEmail(principal.getUsername());
        ProfileForm form = new ProfileForm();
        form.setName(user.getName());
        model.addAttribute("profileForm", form);
        model.addAttribute("email", user.getEmail());
        model.addAttribute("userName", user.getName());
        model.addAttribute("activePage", "profile");
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails principal,
                                @Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult bindingResult, Model model,
                                RedirectAttributes redirectAttributes) {
        AppUser user = userService.findByEmail(principal.getUsername());
        if (bindingResult.hasErrors()) {
            model.addAttribute("email", user.getEmail());
            model.addAttribute("userName", user.getName());
            model.addAttribute("activePage", "profile");
            return "profile";
        }
        userService.updateName(principal.getUsername(), form.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated.");
        return "redirect:/profile";
    }
}
