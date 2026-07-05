package com.resumeiq.service;

import com.resumeiq.dto.interview.InterviewPrepResponse;

import java.util.List;

public interface InterviewPrepService {

    InterviewPrepResponse generateInterviewPrep(Long resumeId, String difficulty, Long userId);

    List<InterviewPrepResponse> getInterviewPrep(Long resumeId, Long userId);

    InterviewPrepResponse getInterviewPrepByDifficulty(Long resumeId, String difficulty, Long userId);
}
