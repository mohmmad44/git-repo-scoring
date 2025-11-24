package com.redcare.gitscore.service;

import com.redcare.gitscore.client.GithubClient;
import com.redcare.gitscore.model.GithubSearchResponse;
import com.redcare.gitscore.model.RepositoryDetails;
import com.redcare.gitscore.model.ScoredRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScoringService {

    private final GithubClient githubClient;

    @Value("${github.api.version}")
    private String apiVersion;

    // Logic Constants for Normalization (0-100 Scale)
    private static final double MAX_STARS_LOG = Math.log1p(400_000); // Benchmark: Top repos
    private static final double MAX_FORKS_LOG = Math.log1p(100_000);
    private static final double DECAY_DAYS = 30.0;

    @Cacheable(value = "github-repos", key = "{#language, #createdAfter}")
    public List<ScoredRepo> calculatePopularity(String language, String createdAfter) {
        log.info("Fetching from GitHub (Cache Miss) -> Lang: {}, Date: {}", language, createdAfter);

        String query = String.format("language:%s created:>%s", language, createdAfter);

        var response = githubClient.searchRepositories(query, "stars", "desc", 50, apiVersion);

        if (response == null || response.items() == null) {
            return Collections.emptyList();
        }

        return Optional.of(response)
                .map(GithubSearchResponse::items)
                .orElse(Collections.emptyList())
                .stream()
                .filter(item -> isSameLanguage(item.language(), language))
                .map(this::scoreRepository)
                .sorted((a, b) -> Double.compare(b.score(), a.score()))
                .toList();
    }

    /**
     * Null-safe check to ensure the returned repo is actually the requested language.
     */
    private boolean isSameLanguage(String repoLanguage, String targetLanguage) {
        return repoLanguage != null && repoLanguage.equalsIgnoreCase(targetLanguage);
    }

    private ScoredRepo scoreRepository(RepositoryDetails item) {
        // Normalize Metrics (0.0 to 1.0) using Logarithmic Scale
        double starRatio = Math.log1p(item.stars()) / MAX_STARS_LOG;
        double forkRatio = Math.log1p(item.forks()) / MAX_FORKS_LOG;

        // Normalize Recency (Exponential Decay)
        long daysSinceUpdate = Duration.between(item.updatedAt(), LocalDateTime.now()).toDays();
        double recencyRatio = Math.exp(-daysSinceUpdate / DECAY_DAYS);

        // Weighted Average (Weights sum to 1.0)
        double totalScoreRatio = (starRatio * 0.5) + (forkRatio * 0.3) + (recencyRatio * 0.2);

        // Scale to 0-100
        double finalScore = Math.min(100.0, totalScoreRatio * 100.0);

        return new ScoredRepo(
                item.fullName(),
                item.stars(),
                item.forks(),
                item.language(),
                Math.round(finalScore * 100.0) / 100.0
        );
    }
}
