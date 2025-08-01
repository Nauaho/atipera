package com.example.atipera.services;

import com.example.atipera.config.GitHubApiProperties;
import com.example.atipera.models.dto.BranchInfoDto;
import com.example.atipera.models.dto.RepoInfoDto;
import com.example.atipera.models.dto.github.BranchInfoGitHubDto;
import com.example.atipera.models.dto.github.RepoInfoGitHubDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class GitHubService {

    private final RestClient githubApiClient;

    public GitHubService(GitHubApiProperties properties) {
        this.githubApiClient = RestClient
                .builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getToken())
                .build();
    }

    public List<RepoInfoDto> getUsersRepositories(String userName) {
        var requests = githubApiClient
                .get()
                .uri("users/" + userName + "/repos" + "?type=all")
                .retrieve()
                .body(new ParameterizedTypeReference<List<RepoInfoGitHubDto>>() {
                })
                .stream()
                .filter(r -> !r.isFork())
                .map(r -> CompletableFuture.supplyAsync(
                            () -> new RepoInfoDto(
                                    r.name(),
                                    r.ownerLogin(),
                                    getReposBranchesList(r.branchesUrl())
                            )
                        )
                )
                .toList();
        CompletableFuture.allOf(requests.toArray(CompletableFuture[]::new)).join();
        return requests.stream().map(CompletableFuture::join).toList();
    }

    public List<BranchInfoDto> getReposBranchesList(String branchesUrl){
        return githubApiClient
                .get()
                .uri(branchesUrl)
                .retrieve()
                .body(new ParameterizedTypeReference<List<BranchInfoGitHubDto>>() {
                })
                .stream()
                .map(b -> new BranchInfoDto(b.name(), b.lastCommitSha()))
                .toList();
    }

}

