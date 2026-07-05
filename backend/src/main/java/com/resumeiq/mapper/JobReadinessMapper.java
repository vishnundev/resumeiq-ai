package com.resumeiq.mapper;

import com.resumeiq.dto.analysis.JobReadinessResponse;
import com.resumeiq.entity.JobReadinessScore;
import org.springframework.stereotype.Component;

@Component
public class JobReadinessMapper {

    public JobReadinessResponse toResponse(JobReadinessScore jobReadiness) {
        return new JobReadinessResponse(
                jobReadiness.getId(),
                jobReadiness.getResume().getId(),
                jobReadiness.getResume().getResumeTitle(),
                jobReadiness.getScore(),
                jobReadiness.getStrengths(),
                jobReadiness.getMissingAreas(),
                jobReadiness.getReason(),
                jobReadiness.getGeneratedAt()
        );
    }
}
