package com.resumeiq.repository;

import com.resumeiq.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {

    Optional<ResumeAnalysis> findByResumeId(Long resumeId);

    boolean existsByResumeId(Long resumeId);

    void deleteByResumeId(Long resumeId);

    long countByResumeIdIsNotNull();
}
