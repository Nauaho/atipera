package com.example.atipera.models.dto.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Console;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RepoInfoGitHubDto(
        @JsonProperty("name") String name,
        @JsonProperty("owner") OwnerGitHubDto owner,
        @JsonProperty("branches_url") String branchesUrl,
        @JsonProperty("fork") boolean isFork
){
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OwnerGitHubDto(
            @JsonProperty("login") String ownerLogin
    ){}
    public String ownerLogin() {
        return owner.ownerLogin();
    }

    public String branchesUrl(String replacement){
        branchesUrl.replaceAll("\\{.*}", replacement);
        return branchesUrl.replaceAll("\\{.*}", replacement);
    }

    public String branchesUrl(){
      return branchesUrl.replaceAll("\\{.*}", "");
    }
}
