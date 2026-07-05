package com.resumeiq.repository;

import com.resumeiq.entity.AiFeature;
import com.resumeiq.entity.AiUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiUsageRepository extends JpaRepository<AiUsage, Long> {

    List<AiUsage> findAllByUserId(Long userId);

    long countByFeature(AiFeature feature);

    @Query("SELECT COALESCE(SUM(a.tokensUsed), 0) FROM AiUsage a WHERE a.user.id = :userId")
    long sumTokensByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(a.tokensUsed), 0) FROM AiUsage a")
    long sumAllTokens();

    @Query("SELECT a.feature, COUNT(a) FROM AiUsage a GROUP BY a.feature")
    List<Object[]> countByFeatureGrouped();

    @Query("SELECT COALESCE(AVG(a.processingTimeMs), 0) FROM AiUsage a")
    double averageProcessingTime();

    @Query("SELECT COALESCE(AVG(a.processingTimeMs), 0) FROM AiUsage a WHERE a.feature = :feature")
    double averageProcessingTimeByFeature(@Param("feature") AiFeature feature);

    long countByUserId(Long userId);
}
