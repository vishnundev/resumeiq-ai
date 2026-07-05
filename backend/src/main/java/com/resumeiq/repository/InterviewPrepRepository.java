package com.resumeiq.repository;

import com.resumeiq.entity.Difficulty;
import com.resumeiq.entity.InterviewPrep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewPrepRepository extends JpaRepository<InterviewPrep, Long> {

    List<InterviewPrep> findByResumeId(Long resumeId);

    Optional<InterviewPrep> findByResumeIdAndDifficulty(Long resumeId, Difficulty difficulty);

    boolean existsByResumeId(Long resumeId);
}
