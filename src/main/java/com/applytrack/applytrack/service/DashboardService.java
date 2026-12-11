package com.applytrack.applytrack.service;

import com.applytrack.applytrack.model.ApplicationStatus;
import com.applytrack.applytrack.model.JobApplication;
import com.applytrack.applytrack.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    private final JobApplicationRepository applicationRepository;

    public DashboardService(JobApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public DashboardData getDashboard(Long userId) {
        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (Object[] row : applicationRepository.countStatusesForUser(userId)) {
            counts.put((ApplicationStatus) row[0], (Long) row[1]);
        }

        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            labels.add(status.getLabel());
            values.add(counts.getOrDefault(status, 0L));
        }

        return new DashboardData(
                applicationRepository.countByUserId(userId),
                counts.getOrDefault(ApplicationStatus.APPLIED, 0L),
                applicationRepository.countByUserIdAndInterviewDateTimeAfter(userId, java.time.LocalDateTime.now()),
                counts.getOrDefault(ApplicationStatus.OFFER, 0L),
                counts.getOrDefault(ApplicationStatus.REJECTED, 0L),
                applicationRepository.findTop5ByUserIdOrderByCreatedAtDesc(userId),
                applicationRepository.findTop5ByUserIdAndInterviewDateTimeAfterOrderByInterviewDateTimeAsc(
                        userId, java.time.LocalDateTime.now()),
                labels,
                values);
    }

    public static class DashboardData {
        private final long total;
        private final long submitted;
        private final long interviews;
        private final long offers;
        private final long rejected;
        private final List<JobApplication> recent;
        private final List<JobApplication> upcoming;
        private final List<String> chartLabels;
        private final List<Long> chartValues;

        DashboardData(long total, long submitted, long interviews, long offers, long rejected,
                      List<JobApplication> recent, List<JobApplication> upcoming,
                      List<String> chartLabels, List<Long> chartValues) {
            this.total = total;
            this.submitted = submitted;
            this.interviews = interviews;
            this.offers = offers;
            this.rejected = rejected;
            this.recent = recent;
            this.upcoming = upcoming;
            this.chartLabels = chartLabels;
            this.chartValues = chartValues;
        }

        public long getTotal() { return total; }
        public long getSubmitted() { return submitted; }
        public long getInterviews() { return interviews; }
        public long getOffers() { return offers; }
        public long getRejected() { return rejected; }
        public List<JobApplication> getRecent() { return recent; }
        public List<JobApplication> getUpcoming() { return upcoming; }
        public List<String> getChartLabels() { return chartLabels; }
        public List<Long> getChartValues() { return chartValues; }
    }
}
