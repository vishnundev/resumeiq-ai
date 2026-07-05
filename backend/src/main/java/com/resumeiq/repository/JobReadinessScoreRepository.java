package com.resumeiq.repository;

import com.resumeiq.entity.JobReadinessScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobReadinessScoreRepository extends JpaRepository<JobReadinessScore, Long> {

    Optional<JobReadinessScore> findByResumeId(Long resumeId);

    boolean existsByResumeId(Long resumeId);

    void deleteByResumeId(Long resumeId);
}
