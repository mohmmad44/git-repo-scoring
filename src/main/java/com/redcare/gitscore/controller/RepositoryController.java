package com.redcare.gitscore.controller;

import com.redcare.gitscore.model.ScoredRepo;
import com.redcare.gitscore.service.ScoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/repositories")
@RequiredArgsConstructor
@Validated
@Tag(name = "Repositories", description = "Scoring and ranking operations")
public class RepositoryController {

    private final ScoringService scoringService;

    @Operation(summary = "Get Popular Repositories", description = "Returns repositories ranked by a custom popularity algorithm.")
    @ApiResponse(responseCode = "200", description = "Successful retrieval")
    @ApiResponse(responseCode = "400", description = "Invalid date format or parameters", content = @Content)
    @GetMapping("/popular")
    public List<ScoredRepo> getPopularRepos(
            @RequestParam(defaultValue = "java") String language,

            @RequestParam(defaultValue = "2023-01-01")
            @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date must be YYYY-MM-DD")
            String createdAfter
    ) {
        return scoringService.calculatePopularity(language, createdAfter);
    }
}
