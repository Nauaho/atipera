package com.example.atipera.services;

import com.example.atipera.integration.GitHubApiClient;
import com.example.atipera.models.dto.BranchInfoDto;
import com.example.atipera.models.dto.RepoInfoDto;
import com.example.atipera.models.dto.github.BranchInfoGitHubDto;
import com.example.atipera.models.dto.github.RepoInfoGitHubDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class GitHubService {

    private final GitHubApiClient githubApiClient;

    public GitHubService(GitHubApiClient client) {
        this.githubApiClient = client;
    }

    public List<RepoInfoDto> getUsersRepositories(String userName) {
        var requests = githubApiClient.getList(
                new ParameterizedTypeReference<List<RepoInfoGitHubDto>>() {},
                uriBuilder -> uriBuilder
                        .path("users/{userName}/repos")
                        .queryParam("type", "all")
                        .build(userName)
                )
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
                .getList(new ParameterizedTypeReference<List<BranchInfoGitHubDto>>(){}, branchesUrl)
                .stream()
                .map(b -> new BranchInfoDto(b.name(), b.lastCommitSha()))
                .toList();
    }

}

