package com.resumeiq.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "interview_preps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewPrep extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false)
    private Difficulty difficulty;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hr_questions", columnDefinition = "jsonb")
    private List<Map<String, Object>> hrQuestions;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "technical_questions", columnDefinition = "jsonb")
    private List<Map<String, Object>> technicalQuestions;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "project_questions", columnDefinition = "jsonb")
    private List<Map<String, Object>> projectQuestions;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tips", columnDefinition = "jsonb")
    private List<String> tips;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;
}
