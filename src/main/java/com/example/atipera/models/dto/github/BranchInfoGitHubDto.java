package com.example.atipera.models.dto.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BranchInfoGitHubDto(
        @JsonProperty("name") String name,
        @JsonProperty("commit") CommitInfoGitHubDto lastCommit
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CommitInfoGitHubDto(
      @JsonProperty("sha") String sha
    ){}

    public String lastCommitSha(){
        return lastCommit.sha;
    }
}
