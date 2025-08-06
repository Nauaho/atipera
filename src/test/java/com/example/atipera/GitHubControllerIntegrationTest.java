package com.example.atipera;


import com.example.atipera.models.dto.BranchInfoDto;
import com.example.atipera.models.dto.RepoInfoDto;
import com.example.atipera.models.dto.github.BranchInfoGitHubDto;
import com.example.atipera.models.dto.github.RepoInfoGitHubDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "github.token=just_a_simple_token"
})
class GitHubControllerIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    private static WireMockServer wireMockServer;
    private static int wireMockPort;
    private static String wireMockUrl;

    @BeforeAll
    static void startWireMock(){
        wireMockServer = new WireMockServer(options().dynamicPort());
        wireMockServer.start();
        wireMockPort = wireMockServer.port();
        WireMock.configureFor("localhost", wireMockPort);
    }

    @AfterAll
    static void stopWireMock(){
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        wireMockUrl = "http://localhost:" + wireMockPort;
        registry.add("github.base-url", () -> wireMockUrl);
    }

    private final String userLogin = "testUser";
    private final List<RepoInfoGitHubDto> userRepos = List.of(
            new RepoInfoGitHubDto(
                    "repo1",
                    new RepoInfoGitHubDto.OwnerGitHubDto(userLogin),
                    "/repos/testUser/repo1/branches{/branch}",
                    true
            ),
            new RepoInfoGitHubDto(
                    "repo2",
                    new RepoInfoGitHubDto.OwnerGitHubDto(userLogin),
                    "/repos/testUser/repo2/branches{/branch}",
                    false
            ),
            new RepoInfoGitHubDto(
                    "repo3",
                    new RepoInfoGitHubDto.OwnerGitHubDto("testUserFriend"),
                    "/repos/testUser/repo3/branches{/branch}",
                    true
            ),
            new RepoInfoGitHubDto(
                    "repo4",
                    new RepoInfoGitHubDto.OwnerGitHubDto("testUserCollaboration"),
                    "/repos/testUser/repo4/branches{/branch}",
                    false
            )
    );
    private final Map<RepoInfoGitHubDto, List<BranchInfoGitHubDto>> reposBranches = Map.of(
            userRepos.get(0), List.of(
                    new BranchInfoGitHubDto("main", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha121ahs")),
                    new BranchInfoGitHubDto("dev", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha121ahs")),
                    new BranchInfoGitHubDto("feature-1", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha121ahs")),
                    new BranchInfoGitHubDto("release", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha121ahs"))
            ),
            userRepos.get(1), List.of(
                    new BranchInfoGitHubDto("main", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha343ahs")),
                    new BranchInfoGitHubDto("dev", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha343shs")),
                    new BranchInfoGitHubDto("feature-2", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha343ahs")),
                    new BranchInfoGitHubDto("release", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha343ahs"))
            ),
            userRepos.get(2), List.of(
                    new BranchInfoGitHubDto("main", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha212ahs")),
                    new BranchInfoGitHubDto("dev", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha212ahs")),
                    new BranchInfoGitHubDto("feature-3", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha212ahs")),
                    new BranchInfoGitHubDto("release", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha212ahs"))
            ),
            userRepos.get(3), List.of(
                    new BranchInfoGitHubDto("main", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha414ahs")),
                    new BranchInfoGitHubDto("dev", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha414ahs")),
                    new BranchInfoGitHubDto("feature-4", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha414ahs")),
                    new BranchInfoGitHubDto("release", new BranchInfoGitHubDto.CommitInfoGitHubDto("sha414ahs"))
            )
    );

    @Test
    void givenExistingUser_whenGetRepos_thenReturnRepoList() throws JsonProcessingException {
        //Given
        String desiredUser = userLogin;
        List<RepoInfoDto> expectedRepos = userRepos
                .stream().filter(r -> !r.isFork())
                .map(r -> new RepoInfoDto(r.name(), r.ownerLogin(),
                        reposBranches.get(r)
                                .stream().map(b -> new BranchInfoDto(b.name(), b.lastCommitSha())).toList()))
                .toList();
        if(wireMockServer != null)
            wireMockServer.resetAll();
        WireMock.stubFor(WireMock.get("/users/" + desiredUser + "/repos?type=all")
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(objectMapper.writeValueAsString(userRepos))));

        for (var repo: userRepos)
            WireMock.stubFor(WireMock.get(repo.branchesUrl())
                    .willReturn(WireMock.aResponse()
                            .withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withBody(objectMapper.writeValueAsString(reposBranches.get(repo)))));

        //When
        ResponseEntity<List<RepoInfoDto>> response = restTemplate.exchange(
                "/repositories/"+desiredUser,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>(){}
        );

        var actualRepos = response.getBody().stream().sorted(Comparator.comparing(r -> r.name));
        //Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(actualRepos)
                .usingRecursiveComparison()
                .isEqualTo(expectedRepos);
    }
}
