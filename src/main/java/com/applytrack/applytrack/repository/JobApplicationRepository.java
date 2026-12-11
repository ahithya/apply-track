package com.applytrack.applytrack.repository;

import com.applytrack.applytrack.model.ApplicationStatus;
import com.applytrack.applytrack.model.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    @Query("""
            select a from JobApplication a
            where a.user.id = :userId
              and (:search is null or lower(a.companyName) like lower(concat('%', :search, '%'))
                   or lower(a.jobTitle) like lower(concat('%', :search, '%')))
              and (:status is null or a.status = :status)
              and (:company is null or lower(a.companyName) = lower(:company))
            """)
    Page<JobApplication> searchForUser(@Param("userId") Long userId,
                                       @Param("search") String search,
                                       @Param("status") ApplicationStatus status,
                                       @Param("company") String company,
                                       Pageable pageable);

    List<JobApplication> findTop5ByUserIdOrderByCreatedAtDesc(Long userId);

    List<JobApplication> findTop5ByUserIdAndInterviewDateTimeAfterOrderByInterviewDateTimeAsc(
            Long userId, LocalDateTime now);

    List<JobApplication> findByUserIdAndInterviewDateTimeAfterOrderByInterviewDateTimeAsc(
            Long userId, LocalDateTime now);

    List<JobApplication> findByUserIdAndInterviewDateTimeBeforeOrderByInterviewDateTimeAsc(
            Long userId, LocalDateTime now);

    long countByUserId(Long userId);
    long countByUserIdAndStatus(Long userId, ApplicationStatus status);
    long countByUserIdAndInterviewDateTimeAfter(Long userId, LocalDateTime now);

    @Query("select a.status, count(a) from JobApplication a where a.user.id = :userId group by a.status")
    List<Object[]> countStatusesForUser(@Param("userId") Long userId);

    @Query("select distinct a.companyName from JobApplication a where a.user.id = :userId order by a.companyName")
    List<String> findDistinctCompaniesByUserId(@Param("userId") Long userId);
}
