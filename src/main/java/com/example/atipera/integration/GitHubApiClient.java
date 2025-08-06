package com.example.atipera.integration;

import com.example.atipera.config.GitHubApiProperties;
import com.example.atipera.exception.exceptions.GitHubApiRateLimitExceededException;
import com.example.atipera.exception.exceptions.GitHubUserNotFoundException;
import com.example.atipera.exception.exceptions.UnexpectedResponseTypeException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.List;
import java.util.function.Function;

@Component
public class GitHubApiClient {
    private final RestClient client;

    public GitHubApiClient(GitHubApiProperties properties){
        this.client = RestClient
                .builder()
                .baseUrl(properties.getBaseUrl())
                .defaultStatusHandler(HttpStatusCode::is4xxClientError, (request, response) -> {
                    switch (response.getStatusCode().value()){
                        case 403 -> throw new GitHubApiRateLimitExceededException("GitHub API rate limit is exceeded, please wait an hour");
                        case 404 -> throw new GitHubUserNotFoundException("User doesn't exist");
                        default -> throw new UnexpectedResponseTypeException("Unexpected response type. Please contact tech support and wait");
                    }
                })
                .defaultStatusHandler(HttpStatusCode::is5xxServerError, (request, response) -> {
                    throw new UnexpectedResponseTypeException("GitHub internal issues. Please contact tech support and wait");
                })
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getToken())
                .defaultHeader("Accept", "application/vnd.github+json")
                .build();
    }

    public <T> List<T> getList(ParameterizedTypeReference<List<T>> bodyType, String uri, Object... uriVariables){
        return client
                .get()
                .uri(uri, uriVariables)
                .retrieve()
                .body(bodyType);
    }

    public <T> List<T> getList(ParameterizedTypeReference<List<T>> bodyType, Function<UriBuilder, URI> uriFunction){
        return client
                .get()
                .uri(uriFunction)
                .retrieve()
                .body(bodyType);
    }
}
