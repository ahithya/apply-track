package com.applytrack.applytrack;

import com.applytrack.applytrack.dto.ApplicationForm;
import com.applytrack.applytrack.dto.RegistrationForm;
import com.applytrack.applytrack.model.AppUser;
import com.applytrack.applytrack.model.ApplicationStatus;
import com.applytrack.applytrack.model.JobApplication;
import com.applytrack.applytrack.repository.UserRepository;
import com.applytrack.applytrack.service.ApplicationService;
import com.applytrack.applytrack.service.DashboardService;
import com.applytrack.applytrack.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class ApplyTrackIntegrationTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private UserService userService;
    @Autowired private ApplicationService applicationService;
    @Autowired private DashboardService dashboardService;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void applicationStartsAndPublicPagesRender() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("home"));
        mockMvc.perform(get("/register")).andExpect(status().isOk()).andExpect(view().name("auth/register"));
        mockMvc.perform(get("/dashboard")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/h2-console")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/h2-console/")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void registrationHashesPasswordAndLoginAuthenticates() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Taylor Student")
                        .param("email", "Taylor@example.com")
                        .param("password", "StrongPass123")
                        .param("passwordConfirmation", "StrongPass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        AppUser registered = userRepository.findByEmailIgnoreCase("taylor@example.com").orElseThrow();
        assertThat(registered.getPassword()).isNotEqualTo("StrongPass123");
        assertThat(passwordEncoder.matches("StrongPass123", registered.getPassword())).isTrue();

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "taylor@example.com")
                        .param("password", "StrongPass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(authenticated());
    }

    @Test
    void registrationRejectsMismatchedPasswordsAndDuplicateEmail() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("name", "Taylor Student")
                        .param("email", "taylor@example.com")
                        .param("password", "StrongPass123")
                        .param("passwordConfirmation", "NotTheSame"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
        assertThat(userRepository.count()).isZero();

        createUser("taylor@example.com", "Taylor Student");
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("name", "Another Student")
                        .param("email", "TAYLOR@example.com")
                        .param("password", "StrongPass123")
                        .param("passwordConfirmation", "StrongPass123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void applicationCrudIsScopedToItsOwner() throws Exception {
        AppUser owner = createUser("owner@example.com", "Owner");
        AppUser other = createUser("other@example.com", "Other");
        JobApplication application = applicationService.create(owner.getEmail(), applicationForm("Northstar", "Engineer"));

        mockMvc.perform(get("/applications/{id}", application.getId())
                        .with(user(owner.getEmail()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("applications/detail"));
        mockMvc.perform(get("/applications/{id}", application.getId())
                        .with(user(other.getEmail()).roles("USER")))
                .andExpect(status().isNotFound());

        ApplicationForm update = applicationForm("Northstar", "Senior Engineer");
        update.setStatus(ApplicationStatus.INTERVIEW);
        update.setInterviewDateTime(LocalDateTime.now().plusDays(2));
        JobApplication updated = applicationService.update(owner.getId(), application.getId(), update);
        assertThat(updated.getJobTitle()).isEqualTo("Senior Engineer");
        assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.INTERVIEW);

        assertThatThrownBy(() -> applicationService.update(other.getId(), application.getId(), update))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> applicationService.delete(other.getId(), application.getId()))
                .isInstanceOf(ResponseStatusException.class);

        applicationService.delete(owner.getId(), application.getId());
        assertThatThrownBy(() -> applicationService.get(owner.getId(), application.getId()))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void applicationRejectsNonHttpJobPostingUrls() throws Exception {
        AppUser owner = createUser("owner@example.com", "Owner");
        mockMvc.perform(post("/applications")
                        .with(user(owner.getEmail()).roles("USER"))
                        .with(csrf())
                        .param("companyName", "Northstar")
                        .param("jobTitle", "Engineer")
                        .param("appliedDate", LocalDate.now().toString())
                        .param("status", "APPLIED")
                        .param("jobUrl", "javascript:alert(1)"))
                .andExpect(status().isOk())
                .andExpect(view().name("applications/form"));
        assertThat(applicationService.search(owner.getId(), null, null, null, "applied", 0).getTotalElements())
                .isZero();
    }

    @Test
    void dashboardStatisticsOnlyIncludeCurrentUsersData() {
        AppUser owner = createUser("owner@example.com", "Owner");
        AppUser other = createUser("other@example.com", "Other");

        ApplicationForm applied = applicationForm("Northstar", "Engineer");
        applied.setStatus(ApplicationStatus.APPLIED);
        applicationService.create(owner.getEmail(), applied);

        ApplicationForm interview = applicationForm("Brightside", "Designer");
        interview.setStatus(ApplicationStatus.INTERVIEW);
        interview.setInterviewDateTime(LocalDateTime.now().plusDays(1));
        applicationService.create(owner.getEmail(), interview);

        ApplicationForm offer = applicationForm("Other Corp", "Analyst");
        offer.setStatus(ApplicationStatus.OFFER);
        applicationService.create(other.getEmail(), offer);

        DashboardService.DashboardData data = dashboardService.getDashboard(owner.getId());
        assertThat(data.getTotal()).isEqualTo(2);
        assertThat(data.getSubmitted()).isEqualTo(1);
        assertThat(data.getInterviews()).isEqualTo(1);
        assertThat(data.getOffers()).isZero();
        assertThat(data.getChartLabels()).containsExactly(
                "Applied", "Assessment", "Interview", "Offer", "Rejected", "Withdrawn");
        assertThat(data.getChartValues()).containsExactly(1L, 0L, 1L, 0L, 0L, 0L);
    }

    private AppUser createUser(String email, String name) {
        RegistrationForm form = new RegistrationForm();
        form.setName(name);
        form.setEmail(email);
        form.setPassword("StrongPass123");
        form.setPasswordConfirmation("StrongPass123");
        return userService.register(form);
    }

    private ApplicationForm applicationForm(String company, String title) {
        ApplicationForm form = new ApplicationForm();
        form.setCompanyName(company);
        form.setJobTitle(title);
        form.setAppliedDate(LocalDate.now());
        form.setStatus(ApplicationStatus.APPLIED);
        return form;
    }
}
