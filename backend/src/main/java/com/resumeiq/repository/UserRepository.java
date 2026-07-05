package com.resumeiq.repository;

import com.resumeiq.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Search users (soft-delete filtered by @SQLRestriction)
    @Query("SELECT u FROM User u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<User> searchUsers(@Param("search") String search, Pageable pageable);

    // Admin queries (include soft-deleted via native query)
    @Query(value = "SELECT * FROM users", nativeQuery = true,
            countQuery = "SELECT COUNT(*) FROM users")
    Page<User> findAllIncludingDeleted(Pageable pageable);

    @Query(value = "SELECT * FROM users WHERE LOWER(full_name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(email) LIKE LOWER(CONCAT('%', :search, '%'))",
            nativeQuery = true,
            countQuery = "SELECT COUNT(*) FROM users WHERE LOWER(full_name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                    "OR LOWER(email) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<User> searchAllIncludingDeleted(@Param("search") String search, Pageable pageable);

    @Query(value = "SELECT COUNT(*) FROM users", nativeQuery = true)
    long countAllIncludingDeleted();

    @Query(value = "SELECT * FROM users WHERE id = :id", nativeQuery = true)
    Optional<User> findByIdIncludingDeleted(@Param("id") Long id);
}

