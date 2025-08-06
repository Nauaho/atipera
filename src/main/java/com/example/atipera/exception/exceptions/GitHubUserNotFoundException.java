package com.example.atipera.exception.exceptions;

public class GitHubUserNotFoundException extends RuntimeException{
    public GitHubUserNotFoundException(String message) {
        super(message);
    }
}
