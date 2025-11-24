package com.redcare.gitscore.client;

import com.redcare.gitscore.model.GithubSearchResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "github", url = "${github.api.url}")
public interface GithubClient {

    @GetMapping("/search/repositories")
    GithubSearchResponse searchRepositories(
            @RequestParam("q") String query,
            @RequestParam("sort") String sort,
            @RequestParam("order") String order,
            @RequestParam("per_page") int perPage,
            @RequestHeader("X-GitHub-Api-Version") String apiVersion
    );
}
