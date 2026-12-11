package com.applytrack.applytrack.dto;

import com.applytrack.applytrack.model.ApplicationStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ApplicationForm {
    @NotBlank
    @Size(max = 120)
    private String companyName;

    @NotBlank
    @Size(max = 120)
    private String jobTitle;

    @Size(max = 120)
    private String location;

    @Size(max = 80)
    private String salary;

    @NotNull
    @PastOrPresent
    private LocalDate appliedDate = LocalDate.now();

    @NotNull
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    @URL
    @Pattern(regexp = "(?i)^$|^https?://.+$", message = "Use a valid HTTP or HTTPS URL.")
    @Size(max = 2048)
    private String jobUrl;

    @Size(max = 120)
    private String recruiterName;

    @Email
    @Size(max = 160)
    private String recruiterEmail;

    private LocalDateTime interviewDateTime;

    @Size(max = 2000)
    private String interviewDetails;

    @Size(max = 4000)
    private String notes;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getSalary() { return salary; }
    public void setSalary(String salary) { this.salary = salary; }
    public LocalDate getAppliedDate() { return appliedDate; }
    public void setAppliedDate(LocalDate appliedDate) { this.appliedDate = appliedDate; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    public String getJobUrl() { return jobUrl; }
    public void setJobUrl(String jobUrl) { this.jobUrl = jobUrl; }
    public String getRecruiterName() { return recruiterName; }
    public void setRecruiterName(String recruiterName) { this.recruiterName = recruiterName; }
    public String getRecruiterEmail() { return recruiterEmail; }
    public void setRecruiterEmail(String recruiterEmail) { this.recruiterEmail = recruiterEmail; }
    public LocalDateTime getInterviewDateTime() { return interviewDateTime; }
    public void setInterviewDateTime(LocalDateTime interviewDateTime) { this.interviewDateTime = interviewDateTime; }
    public String getInterviewDetails() { return interviewDetails; }
    public void setInterviewDetails(String interviewDetails) { this.interviewDetails = interviewDetails; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
