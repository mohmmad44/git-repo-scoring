package com.redcare.gitscore.service;

import com.redcare.gitscore.client.GithubClient;
import com.redcare.gitscore.model.GithubSearchResponse;
import com.redcare.gitscore.model.RepositoryDetails;
import com.redcare.gitscore.model.ScoredRepo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoringServiceTest {

    @Mock
    private GithubClient githubClient;

    @InjectMocks
    private ScoringService scoringService;

    // Helper to create a dummy repo
    private RepositoryDetails createRepo(String name, long stars, long forks, int daysAgo) {
        return new RepositoryDetails(
                name, "user/" + name, stars, forks,
                LocalDateTime.now().minusDays(daysAgo), "java", "http://url"
        );
    }

    @Test
    @DisplayName("Should rank High Stars + Recent Update above others")
    void shouldCalculateAndSortCorrectly() {
        // Arrange
        RepositoryDetails popularRecent = createRepo("pop-recent", 100_000, 5000, 1); // High score
        RepositoryDetails popularOld = createRepo("pop-old", 100_000, 5000, 365);    // Lower score (decay)
        RepositoryDetails unpopular = createRepo("unpop", 5, 0, 1);                  // Lowest score

        when(githubClient.searchRepositories(any(), any(), any(), anyInt(), any()))
                .thenReturn(new GithubSearchResponse(List.of(popularOld, unpopular, popularRecent)));

        // Act
        List<ScoredRepo> results = scoringService.calculatePopularity("java", "2020-01-01");

        // Assert
        assertThat(results).hasSize(3);

        // 1. Verify Sort Order (Desc)
        assertThat(results.get(0).fullName()).isEqualTo("user/pop-recent");
        assertThat(results.get(1).fullName()).isEqualTo("user/pop-old");
        assertThat(results.get(2).fullName()).isEqualTo("user/unpop");

        // 2. Verify Score Logic (Recent should be strictly higher than Old for same stats)
        assertThat(results.get(0).score()).isGreaterThan(results.get(1).score());
    }

    @Test
    @DisplayName("Should handle empty list from GitHub gracefully")
    void shouldHandleEmptyResponse() {
        when(githubClient.searchRepositories(any(), any(), any(), anyInt(), any()))
                .thenReturn(new GithubSearchResponse(Collections.emptyList()));

        List<ScoredRepo> results = scoringService.calculatePopularity("java", "2023-01-01");

        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should handle Null response from GitHub (Resilience)")
    void shouldHandleNullResponse() {
        when(githubClient.searchRepositories(any(), any(), any(), anyInt(), any()))
                .thenReturn(null);

        List<ScoredRepo> results = scoringService.calculatePopularity("java", "2023-01-01");

        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should ensure score never exceeds 100")
    void shouldCapScoreAt100() {
        // Arrange: A repo with impossibly high stats
        RepositoryDetails superRepo = createRepo("god-repo", 100_000_000, 100_000_000, 0);

        when(githubClient.searchRepositories(any(), any(), any(), anyInt(), any()))
                .thenReturn(new GithubSearchResponse(List.of(superRepo)));

        // Act
        List<ScoredRepo> results = scoringService.calculatePopularity("java", "2020-01-01");

        // Assert
        assertThat(results.get(0).score()).isEqualTo(100.0);
    }

    @Test
    @DisplayName("Should strictly filter out repositories with wrong languages")
    void shouldFilterOutWrongLanguages() {
        // Arrange
        // User asks for "Java", but GitHub returns "JavaScript" (fuzzy match scenario)
        RepositoryDetails javaRepo = new RepositoryDetails("java-lib", "u/java", 100, 10, LocalDateTime.now(), "Java", "url");
        RepositoryDetails jsRepo = new RepositoryDetails("js-lib", "u/js", 100, 10, LocalDateTime.now(), "JavaScript", "url"); // WRONG LANG

        when(githubClient.searchRepositories(any(), any(), any(), anyInt(), any()))
                .thenReturn(new GithubSearchResponse(List.of(javaRepo, jsRepo)));

        // Act
        List<ScoredRepo> results = scoringService.calculatePopularity("Java", "2023-01-01");

        // Assert
        assertThat(results).hasSize(1); // Should only have 1, not 2
        assertThat(results.get(0).language()).isEqualTo("Java");
        assertThat(results.get(0).fullName()).isEqualTo("u/java");
    }
}
