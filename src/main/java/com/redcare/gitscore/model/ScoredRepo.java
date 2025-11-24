package com.redcare.gitscore.model;

public record ScoredRepo(
        String fullName,
        long stars,
        long forks,
        String language,
        double score
) {}
