package com.lcs.findraco.auth;

import static com.lcs.findraco.support.OAuthClientFlow.CLIENT_ID;
import static com.lcs.findraco.support.OAuthClientFlow.REDIRECT_URI;
import static com.lcs.findraco.support.OAuthClientFlow.authorizeParams;
import static com.lcs.findraco.support.OAuthClientFlow.authorizeRequest;
import static com.lcs.findraco.support.OAuthClientFlow.claims;
import static com.lcs.findraco.support.OAuthClientFlow.json;
import static com.lcs.findraco.support.OAuthClientFlow.queryParam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.DarumaTokens;
import com.lcs.findraco.shared.web.ApiRoutes;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.support.McpClient;
import com.lcs.findraco.support.OAuthClientFlow;
import com.lcs.findraco.user.model.User;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;

/**
 * The authorization server issues a token for the resource its grant asked for: findraco's MCP endpoint by default,
 * Daruma's when named. Each carries its own audience and only its own scopes, through a refresh too, and neither opens
 * the other's routes.
 */
class ResourceAudienceIT extends AbstractIntegrationTest {

    private static final String FINDRACO_RESOURCE = OAuthClientFlow.RESOURCE;
    private static final String DARUMA_RESOURCE = "http://daruma.localhost/mcp";
    private static final String DARUMA_SCOPES = "daruma.read daruma.write";

    @Autowired
    private JWKSource<SecurityContext> jwkSource;

    private OAuthClientFlow findraco;
    private OAuthClientFlow daruma;

    @BeforeEach
    void flows() {
        findraco = new OAuthClientFlow(mockMvc);
        daruma = new OAuthClientFlow(mockMvc, DARUMA_RESOURCE, DARUMA_SCOPES);
    }

    private static String audience(String jwt) {
        JsonNode aud = claims(jwt).path("aud");
        return aud.isArray() ? aud.get(0).asString() : aud.asString();
    }

    private static List<String> scopes(String jwt) {
        return claims(jwt).path("scope").valueStream().map(JsonNode::asString).toList();
    }

    @Test
    void tokenAudienceAndScopesFollowTheResource() throws Exception {
        User user = fixtures.aUser();

        JsonNode findracoTokens = findraco.connect(user);
        JsonNode darumaTokens = daruma.connect(user);

        String findracoAccess = findracoTokens.path("access_token").asString();
        String darumaAccess = darumaTokens.path("access_token").asString();
        assertThat(audience(findracoAccess)).isEqualTo(FINDRACO_RESOURCE);
        assertThat(scopes(findracoAccess)).containsExactly("findraco.mcp");
        assertThat(audience(darumaAccess)).isEqualTo(DARUMA_RESOURCE);
        assertThat(scopes(darumaAccess)).containsExactlyInAnyOrder("daruma.read", "daruma.write");

        // Both keep their audience and scopes after a refresh, and after a second one.
        JsonNode findracoRefreshed =
                json(findraco.refresh(findracoTokens.path("refresh_token").asString(), CLIENT_ID));
        JsonNode darumaRefreshed =
                json(daruma.refresh(darumaTokens.path("refresh_token").asString(), CLIENT_ID));
        JsonNode darumaRefreshedAgain =
                json(daruma.refresh(darumaRefreshed.path("refresh_token").asString(), CLIENT_ID));

        assertThat(audience(findracoRefreshed.path("access_token").asString())).isEqualTo(FINDRACO_RESOURCE);
        assertThat(scopes(findracoRefreshed.path("access_token").asString())).containsExactly("findraco.mcp");
        assertThat(audience(darumaRefreshed.path("access_token").asString())).isEqualTo(DARUMA_RESOURCE);
        assertThat(scopes(darumaRefreshed.path("access_token").asString()))
                .containsExactlyInAnyOrder("daruma.read", "daruma.write");
        assertThat(audience(darumaRefreshedAgain.path("access_token").asString()))
                .isEqualTo(DARUMA_RESOURCE);
    }

    @Test
    void aRequestNamingNoResourceIsForFindraco() throws Exception {
        OAuthClientFlow unnamed = new OAuthClientFlow(mockMvc, null, OAuthClientFlow.SCOPE);

        JsonNode tokens = unnamed.connect(fixtures.aUser());
        JsonNode refreshed = json(unnamed.refresh(tokens.path("refresh_token").asString(), CLIENT_ID));

        assertThat(audience(tokens.path("access_token").asString())).isEqualTo(FINDRACO_RESOURCE);
        assertThat(audience(refreshed.path("access_token").asString())).isEqualTo(FINDRACO_RESOURCE);
    }

    @Test
    void unknownResourceAndForeignScopeAreRefused() throws Exception {
        assertAuthorizationError(authorizeParams("http://evil.example/mcp", "findraco.mcp"), "invalid_target");
        assertAuthorizationError(authorizeParams(DARUMA_RESOURCE, "findraco.mcp"), "invalid_scope");
        assertAuthorizationError(authorizeParams(DARUMA_RESOURCE, "daruma.read findraco.mcp"), "invalid_scope");
        assertAuthorizationError(authorizeParams(FINDRACO_RESOURCE, "daruma.read"), "invalid_scope");
        assertAuthorizationError(authorizeParams(null, "daruma.read"), "invalid_scope");
    }

    private void assertAuthorizationError(MultiValueMap<String, String> params, String error) throws Exception {
        String callback = mockMvc.perform(authorizeRequest(params))
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        assertThat(callback).startsWith(REDIRECT_URI + "?");
        assertThat(queryParam(callback, "error")).isEqualTo(error);
    }

    @Test
    void aTokenRequestNamingAnotherResourceGetsNoToken() throws Exception {
        User user = fixtures.aUser();
        String darumaCode = daruma.code(user);

        daruma.exchange(darumaCode, FINDRACO_RESOURCE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_target"));

        String refreshToken =
                daruma.connect(fixtures.aUser()).path("refresh_token").asString();
        daruma.refresh(refreshToken, CLIENT_ID, FINDRACO_RESOURCE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_target"));
    }

    @Test
    void darumaTokensAreRefusedByFindraco() throws Exception {
        String darumaToken =
                daruma.connect(fixtures.aUser()).path("access_token").asString();
        String bearer = "Bearer " + darumaToken;

        mockMvc.perform(post("/mcp")
                        .header(HttpHeaders.AUTHORIZATION, bearer)
                        .contentType("application/json")
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get(ApiRoutes.PLAN).header(HttpHeaders.AUTHORIZATION, bearer))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void findracoTokensAreRefusedByDaruma() throws Exception {
        User user = fixtures.aUser();
        String sessionToken = testAuthHelper.bearerFor(user);
        String mcpToken = "Bearer " + McpClient.token(jwkSource, user);

        for (String bearer : List.of(sessionToken, mcpToken)) {
            mockMvc.perform(get(CharacterRoutes.HOME).header(HttpHeaders.AUTHORIZATION, bearer))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(post("/daruma/mcp")
                            .header(HttpHeaders.AUTHORIZATION, bearer)
                            .contentType("application/json")
                            .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void darumaMcpAndApiTokensAreNotInterchangeable() throws Exception {
        String apiToken = DarumaTokens.token(jwkSource, "player-x", DarumaTokens.API_AUDIENCE, DarumaTokens.READ_WRITE);
        String mcpToken = DarumaTokens.token(jwkSource, "player-x", DarumaTokens.MCP_AUDIENCE, DarumaTokens.READ_WRITE);

        mockMvc.perform(post("/daruma/mcp")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken)
                        .contentType("application/json")
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get(CharacterRoutes.HOME).header(HttpHeaders.AUTHORIZATION, "Bearer " + mcpToken))
                .andExpect(status().isUnauthorized());
    }
}
