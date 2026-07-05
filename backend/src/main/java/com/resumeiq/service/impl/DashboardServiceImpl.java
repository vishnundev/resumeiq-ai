package com.resumeiq.service.impl;

import com.resumeiq.dto.dashboard.DashboardResponse;
import com.resumeiq.dto.dashboard.InsightsResponse;
import com.resumeiq.entity.Resume;
import com.resumeiq.entity.ResumeAnalysis;
import com.resumeiq.entity.ResumeStatus;
import com.resumeiq.repository.ResumeAnalysisRepository;
import com.resumeiq.repository.ResumeRepository;
import com.resumeiq.service.DashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardServiceImpl.class);

    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;

    public DashboardServiceImpl(ResumeRepository resumeRepository,
                                 ResumeAnalysisRepository analysisRepository) {
        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        long resumeCount = resumeRepository.countByUserId(userId);

        // Get all resumes for this user to compute aggregates
        List<Resume> allResumes = resumeRepository.findAllByUserId(userId,
                PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).getContent();

        // Count analyses
        long analysisCount = allResumes.stream()
                .filter(r -> r.getStatus() == ResumeStatus.ANALYZED)
                .count();

        // Latest resume
        DashboardResponse.LatestResume latestResume = null;
        Optional<Resume> latestResumeOpt = resumeRepository.findLatestByUserId(userId);
        if (latestResumeOpt.isPresent()) {
            Resume lr = latestResumeOpt.get();
            latestResume = new DashboardResponse.LatestResume(
                    lr.getId(), lr.getResumeTitle(), lr.getStatus().name(), lr.getCreatedAt()
            );
        }

        // Latest ATS score and average
        Integer latestAtsScore = null;
        double averageAtsScore = 0.0;
        DashboardResponse.LastAnalysis lastAnalysis = null;
        List<Integer> atsScores = new ArrayList<>();

        for (Resume resume : allResumes) {
            Optional<ResumeAnalysis> analysisOpt = analysisRepository.findByResumeId(resume.getId());
            if (analysisOpt.isPresent()) {
                ResumeAnalysis analysis = analysisOpt.get();
                if (analysis.getAtsScore() != null) {
                    atsScores.add(analysis.getAtsScore());
                }
            }
        }

        if (!atsScores.isEmpty()) {
            latestAtsScore = atsScores.getFirst();
            averageAtsScore = atsScores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
            averageAtsScore = Math.round(averageAtsScore * 10.0) / 10.0;
        }

        // Last analysis
        for (Resume resume : allResumes) {
            if (resume.getStatus() == ResumeStatus.ANALYZED) {
                Optional<ResumeAnalysis> analysisOpt = analysisRepository.findByResumeId(resume.getId());
                if (analysisOpt.isPresent()) {
                    ResumeAnalysis analysis = analysisOpt.get();
                    lastAnalysis = new DashboardResponse.LastAnalysis(
                            resume.getId(), resume.getResumeTitle(),
                            analysis.getAtsScore(), analysis.getAnalyzedAt()
                    );
                    break;
                }
            }
        }

        // Resume status breakdown
        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        for (ResumeStatus status : ResumeStatus.values()) {
            long count = resumeRepository.countByUserIdAndStatus(userId, status);
            statusBreakdown.put(status.name(), count);
        }

        // Overall insights
        String overallInsights = buildOverallInsights(allResumes, atsScores);

        return new DashboardResponse(
                resumeCount, analysisCount, latestResume, latestAtsScore,
                averageAtsScore, lastAnalysis, statusBreakdown, overallInsights
        );
    }

    @Override
    @Transactional(readOnly = true)
    public InsightsResponse getInsights(Long userId) {
        List<Resume> allResumes = resumeRepository.findAllByUserId(userId,
                PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).getContent();

        // Score distribution
        List<Integer> scoreDistribution = new ArrayList<>();
        List<String> commonWeaknesses = new ArrayList<>();
        List<String> improvementTrend = new ArrayList<>();

        for (Resume resume : allResumes) {
            Optional<ResumeAnalysis> analysisOpt = analysisRepository.findByResumeId(resume.getId());
            if (analysisOpt.isPresent()) {
                ResumeAnalysis analysis = analysisOpt.get();
                if (analysis.getAtsScore() != null) {
                    scoreDistribution.add(analysis.getAtsScore());
                }
                if (analysis.getWeaknesses() != null) {
                    commonWeaknesses.addAll(analysis.getWeaknesses());
                }
            }
        }

        // Find most common weaknesses (top 5)
        Map<String, Long> weaknessFrequency = new HashMap<>();
        for (String weakness : commonWeaknesses) {
            weaknessFrequency.merge(weakness, 1L, Long::sum);
        }
        List<String> topWeaknesses = weaknessFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();

        // Improvement trend — compute deltas between consecutive scores
        if (scoreDistribution.size() >= 2) {
            for (int i = scoreDistribution.size() - 1; i > 0; i--) {
                int delta = scoreDistribution.get(i - 1) - scoreDistribution.get(i);
                String trend = delta > 0 ? "Improved by " + delta + " points"
                        : delta < 0 ? "Decreased by " + Math.abs(delta) + " points"
                        : "No change";
                improvementTrend.add(trend);
            }
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalAnalyses", scoreDistribution.size());
        summary.put("highestScore", scoreDistribution.stream().mapToInt(Integer::intValue).max().orElse(0));
        summary.put("lowestScore", scoreDistribution.stream().mapToInt(Integer::intValue).min().orElse(0));
        summary.put("averageScore", scoreDistribution.stream().mapToInt(Integer::intValue).average().orElse(0.0));

        return new InsightsResponse(scoreDistribution, topWeaknesses, improvementTrend, summary);
    }

    private String buildOverallInsights(List<Resume> resumes, List<Integer> atsScores) {
        if (resumes.isEmpty()) {
            return "Upload your first resume to get started with AI-powered analysis.";
        }

        StringBuilder insights = new StringBuilder();

        if (!atsScores.isEmpty()) {
            double avg = atsScores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
            if (avg >= 80) {
                insights.append("Your resumes score well on ATS compatibility. ");
            } else if (avg >= 60) {
                insights.append("Your resume scores are average. Consider enhancing key sections for better ATS compatibility. ");
            } else {
                insights.append("Your resume ATS scores need improvement. Use the enhancement feature to boost your scores. ");
            }

            int latest = atsScores.getFirst();
            if (atsScores.size() >= 2) {
                int previous = atsScores.get(1);
                if (latest > previous) {
                    insights.append("Your latest resume shows improvement over the previous one. ");
                } else if (latest < previous) {
                    insights.append("Your latest resume scored lower than the previous one. Review the analysis for areas to improve. ");
                }
            }
        }

        long analyzedCount = resumes.stream().filter(r -> r.getStatus() == ResumeStatus.ANALYZED).count();
        long totalCount = resumes.size();
        long unanalyzed = totalCount - analyzedCount;
        if (unanalyzed > 0) {
            insights.append("You have ").append(unanalyzed).append(" resume(s) pending analysis.");
        }

        return insights.toString().trim();
    }
}
