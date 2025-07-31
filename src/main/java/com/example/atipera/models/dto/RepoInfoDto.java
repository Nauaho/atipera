package com.example.atipera.models.dto;

import java.util.ArrayList;
import java.util.List;

public class RepoInfoDto {
    public String name;
    public String ownerLogin;
    public List<BranchInfoDto> branches = new ArrayList<BranchInfoDto>();

    public RepoInfoDto(String name, String ownerLogin, List<BranchInfoDto> branches)
    {
        this.name = name;
        this.ownerLogin = ownerLogin;
        this.branches = branches;
    }
}
