package com.redcare.gitscore.model;

import java.util.List;

public record GithubSearchResponse(List<RepositoryDetails> items) {}
