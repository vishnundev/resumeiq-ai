package com.resumeiq.repository;

import com.resumeiq.entity.EnhancementType;
import com.resumeiq.entity.ResumeEnhancement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeEnhancementRepository extends JpaRepository<ResumeEnhancement, Long> {

    Optional<ResumeEnhancement> findByResumeIdAndEnhancementType(Long resumeId, EnhancementType type);

    List<ResumeEnhancement> findAllByResumeId(Long resumeId);

    boolean existsByResumeId(Long resumeId);

    long countByResumeId(Long resumeId);
}
