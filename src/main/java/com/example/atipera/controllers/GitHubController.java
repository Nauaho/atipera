package com.example.atipera.controllers;

import com.example.atipera.models.dto.RepoInfoDto;
import com.example.atipera.services.GitHubService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GitHubController {

    private final GitHubService gitHubService;
    public GitHubController(GitHubService gitHubService){
        this.gitHubService = gitHubService;
    }

    @GetMapping("/")
    public String index(){
        return "Welcome!";
    }

    @GetMapping("/repositories/{userName}")
    public List<RepoInfoDto> getRepositoriesForUser(@PathVariable String userName){
        return gitHubService.getUsersRepositories(userName);
    }
}
