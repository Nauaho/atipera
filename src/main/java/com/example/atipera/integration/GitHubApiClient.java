package com.example.atipera.integration;

import com.example.atipera.config.GitHubApiProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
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
