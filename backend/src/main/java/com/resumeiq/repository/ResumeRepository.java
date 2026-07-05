package com.resumeiq.repository;

import com.resumeiq.entity.Resume;
import com.resumeiq.entity.ResumeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Page<Resume> findAllByUserId(Long userId, Pageable pageable);

    Optional<Resume> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, ResumeStatus status);

    @Query("SELECT r FROM Resume r WHERE r.user.id = :userId " +
            "AND (LOWER(r.resumeTitle) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(r.originalFilename) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Resume> searchByUserIdAndQuery(@Param("userId") Long userId,
                                        @Param("search") String search,
                                        Pageable pageable);

    @Query("SELECT r FROM Resume r WHERE r.user.id = :userId ORDER BY r.createdAt DESC LIMIT 1")
    Optional<Resume> findLatestByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Resume r WHERE r.user.id = :userId AND r.status = :status")
    Page<Resume> findAllByUserIdAndStatus(@Param("userId") Long userId,
                                           @Param("status") ResumeStatus status,
                                           Pageable pageable);

    // Admin queries (include soft-deleted via native query)
    @Query(value = "SELECT * FROM resumes", nativeQuery = true, countQuery = "SELECT COUNT(*) FROM resumes")
    Page<Resume> findAllIncludingDeleted(Pageable pageable);

    @Query(value = "SELECT * FROM resumes WHERE LOWER(resume_title) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(original_filename) LIKE LOWER(CONCAT('%', :search, '%'))",
            nativeQuery = true,
            countQuery = "SELECT COUNT(*) FROM resumes WHERE LOWER(resume_title) LIKE LOWER(CONCAT('%', :search, '%')) " +
                    "OR LOWER(original_filename) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Resume> searchAllIncludingDeleted(@Param("search") String search, Pageable pageable);

    @Query(value = "SELECT COUNT(*) FROM resumes", nativeQuery = true)
    long countAllIncludingDeleted();
}
