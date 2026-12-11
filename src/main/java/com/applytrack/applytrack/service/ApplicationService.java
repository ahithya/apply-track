package com.applytrack.applytrack.service;

import com.applytrack.applytrack.dto.ApplicationForm;
import com.applytrack.applytrack.model.AppUser;
import com.applytrack.applytrack.model.ApplicationStatus;
import com.applytrack.applytrack.model.JobApplication;
import com.applytrack.applytrack.repository.JobApplicationRepository;
import com.applytrack.applytrack.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {
    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public ApplicationService(JobApplicationRepository applicationRepository, UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<JobApplication> search(Long userId, String search, ApplicationStatus status,
                                       String company, String sort, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 10, sortFor(sort));
        return applicationRepository.searchForUser(
                userId, blankToNull(search), status, blankToNull(company), pageable);
    }

    @Transactional(readOnly = true)
    public List<String> companies(Long userId) {
        return applicationRepository.findDistinctCompaniesByUserId(userId);
    }

    @Transactional(readOnly = true)
    public JobApplication get(Long userId, Long applicationId) {
        return applicationRepository.findByIdAndUserId(applicationId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public JobApplication create(String email, ApplicationForm form) {
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        JobApplication application = new JobApplication();
        application.setUser(user);
        copyForm(form, application);
        return applicationRepository.save(application);
    }

    @Transactional
    public JobApplication update(Long userId, Long applicationId, ApplicationForm form) {
        JobApplication application = get(userId, applicationId);
        copyForm(form, application);
        return applicationRepository.save(application);
    }

    @Transactional
    public void delete(Long userId, Long applicationId) {
        JobApplication application = get(userId, applicationId);
        applicationRepository.delete(application);
    }

    @Transactional(readOnly = true)
    public List<JobApplication> recent(Long userId) {
        return applicationRepository.findTop5ByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<JobApplication> upcomingInterviews(Long userId) {
        return applicationRepository.findTop5ByUserIdAndInterviewDateTimeAfterOrderByInterviewDateTimeAsc(
                userId, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<JobApplication> allUpcomingInterviews(Long userId) {
        return applicationRepository.findByUserIdAndInterviewDateTimeAfterOrderByInterviewDateTimeAsc(
                userId, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<JobApplication> overdueInterviews(Long userId) {
        return applicationRepository.findByUserIdAndInterviewDateTimeBeforeOrderByInterviewDateTimeAsc(
                userId, LocalDateTime.now());
    }

    public ApplicationForm toForm(JobApplication application) {
        ApplicationForm form = new ApplicationForm();
        form.setCompanyName(application.getCompanyName());
        form.setJobTitle(application.getJobTitle());
        form.setLocation(application.getLocation());
        form.setSalary(application.getSalary());
        form.setAppliedDate(application.getAppliedDate());
        form.setStatus(application.getStatus());
        form.setJobUrl(application.getJobUrl());
        form.setRecruiterName(application.getRecruiterName());
        form.setRecruiterEmail(application.getRecruiterEmail());
        form.setInterviewDateTime(application.getInterviewDateTime());
        form.setInterviewDetails(application.getInterviewDetails());
        form.setNotes(application.getNotes());
        return form;
    }

    private void copyForm(ApplicationForm form, JobApplication application) {
        application.setCompanyName(form.getCompanyName().trim());
        application.setJobTitle(form.getJobTitle().trim());
        application.setLocation(blankToNull(form.getLocation()));
        application.setSalary(blankToNull(form.getSalary()));
        application.setAppliedDate(form.getAppliedDate());
        application.setStatus(form.getStatus());
        application.setJobUrl(blankToNull(form.getJobUrl()));
        application.setRecruiterName(blankToNull(form.getRecruiterName()));
        application.setRecruiterEmail(blankToNull(form.getRecruiterEmail()));
        application.setInterviewDateTime(form.getInterviewDateTime());
        application.setInterviewDetails(blankToNull(form.getInterviewDetails()));
        application.setNotes(blankToNull(form.getNotes()));
    }

    private Sort sortFor(String sort) {
        return switch (sort == null ? "applied" : sort) {
            case "company" -> Sort.by(Sort.Direction.ASC, "companyName");
            case "interview" -> Sort.by(Sort.Order.asc("interviewDateTime").nullsLast());
            default -> Sort.by(Sort.Direction.DESC, "appliedDate");
        };
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
