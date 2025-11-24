package com.redcare.gitscore.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public record RepositoryDetails(
        String name,
        @JsonProperty("full_name") String fullName,
        @JsonProperty("stargazers_count") long stars,
        @JsonProperty("forks_count") long forks,
        @JsonProperty("updated_at") LocalDateTime updatedAt,
        String language,
        @JsonProperty("html_url") String url
) {}
