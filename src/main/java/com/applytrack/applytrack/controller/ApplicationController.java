package com.applytrack.applytrack.controller;

import com.applytrack.applytrack.dto.ApplicationForm;
import com.applytrack.applytrack.model.AppUser;
import com.applytrack.applytrack.model.ApplicationStatus;
import com.applytrack.applytrack.model.JobApplication;
import com.applytrack.applytrack.service.ApplicationService;
import com.applytrack.applytrack.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ApplicationController {
    private final ApplicationService applicationService;
    private final UserService userService;

    public ApplicationController(ApplicationService applicationService, UserService userService) {
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping("/applications")
    public String list(@AuthenticationPrincipal UserDetails principal,
                       @RequestParam(required = false) String search,
                       @RequestParam(required = false) ApplicationStatus status,
                       @RequestParam(required = false) String company,
                       @RequestParam(defaultValue = "applied") String sort,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        AppUser user = userService.findByEmail(principal.getUsername());
        Page<JobApplication> applications =
                applicationService.search(user.getId(), search, status, company, sort, page);
        model.addAttribute("applications", applications);
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("companies", applicationService.companies(user.getId()));
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCompany", company);
        model.addAttribute("sort", sort);
        model.addAttribute("userName", user.getName());
        model.addAttribute("activePage", "applications");
        return "applications/list";
    }

    @GetMapping("/applications/new")
    public String newForm(@AuthenticationPrincipal UserDetails principal, Model model) {
        AppUser user = userService.findByEmail(principal.getUsername());
        model.addAttribute("applicationForm", new ApplicationForm());
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("userName", user.getName());
        model.addAttribute("activePage", "applications");
        model.addAttribute("formTitle", "Add an application");
        model.addAttribute("formAction", "/applications");
        return "applications/form";
    }

    @PostMapping("/applications")
    public String create(@AuthenticationPrincipal UserDetails principal,
                         @Valid @ModelAttribute("applicationForm") ApplicationForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormModel(principal, model, "Add an application", "/applications");
            return "applications/form";
        }
        applicationService.create(principal.getUsername(), form);
        redirectAttributes.addFlashAttribute("successMessage", "Application added successfully.");
        return "redirect:/applications";
    }

    @GetMapping("/applications/{id}")
    public String detail(@AuthenticationPrincipal UserDetails principal,
                         @PathVariable Long id, Model model) {
        AppUser user = userService.findByEmail(principal.getUsername());
        model.addAttribute("jobApplication", applicationService.get(user.getId(), id));
        model.addAttribute("userName", user.getName());
        model.addAttribute("activePage", "applications");
        return "applications/detail";
    }

    @GetMapping("/applications/{id}/edit")
    public String editForm(@AuthenticationPrincipal UserDetails principal,
                           @PathVariable Long id, Model model) {
        AppUser user = userService.findByEmail(principal.getUsername());
        JobApplication application = applicationService.get(user.getId(), id);
        model.addAttribute("applicationForm", applicationService.toForm(application));
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("userName", user.getName());
        model.addAttribute("activePage", "applications");
        model.addAttribute("formTitle", "Edit application");
        model.addAttribute("formAction", "/applications/" + id);
        return "applications/form";
    }

    @PostMapping("/applications/{id}")
    public String update(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
                         @Valid @ModelAttribute("applicationForm") ApplicationForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        AppUser user = userService.findByEmail(principal.getUsername());
        if (bindingResult.hasErrors()) {
            populateFormModel(principal, model, "Edit application", "/applications/" + id);
            return "applications/form";
        }
        applicationService.update(user.getId(), id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Application updated successfully.");
        return "redirect:/applications/" + id;
    }

    @PostMapping("/applications/{id}/delete")
    public String delete(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
                         RedirectAttributes redirectAttributes) {
        AppUser user = userService.findByEmail(principal.getUsername());
        applicationService.delete(user.getId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Application deleted.");
        return "redirect:/applications";
    }

    private void populateFormModel(UserDetails principal, Model model, String title, String action) {
        AppUser user = userService.findByEmail(principal.getUsername());
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("userName", user.getName());
        model.addAttribute("activePage", "applications");
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
    }
}
