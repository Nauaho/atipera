# Simple integration with GitHub Rest API
## Before you run
`/src/main/java/resources/application.yml` config has `github.token` parameter. Please insert there your own token generated in GitHub or you will be able  to use this program once in hour due to GitHub API rate limiting.

Also you can just create environment variable called `GITHUB_TOKEN`

## How to use this API
Just hit `repositories/{$userName}` endpoint.

## Integration Test
Test check happy path using given-when convention. There's only one mock used: GitHub API mock created using `WireMock`
