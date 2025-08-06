package com.example.atipera.exception.exceptions;

public class GitHubApiRateLimitExceededException extends RuntimeException{
    public GitHubApiRateLimitExceededException(String message) {
        super(message);
    }
}
