package com.example.atipera.models.dto;

public class BranchInfoDto {
    public String name;
    public String lastCommitSha;

    public BranchInfoDto(String name, String lastCommitSha){
        this.name = name;
        this.lastCommitSha = lastCommitSha;
    }
}
