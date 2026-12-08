package com.lcs.account.oauth;

import static com.lcs.account.support.ConnectorFlow.CLIENT_ID;
import static com.lcs.account.support.ConnectorFlow.REDIRECT_URI;
import static com.lcs.account.support.ConnectorFlow.authorizeParams;
import static com.lcs.account.support.ConnectorFlow.authorizeRequest;
import static com.lcs.account.support.ConnectorFlow.claims;
import static com.lcs.account.support.ConnectorFlow.json;
import static com.lcs.account.support.ConnectorFlow.queryParam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.ConnectorFlow;
import com.lcs.account.user.model.User;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;

/** Per-resource audiences and scopes for the connectors (RFC 8707), kept across refreshes. */
class ResourceAudienceIT extends AbstractIntegrationTest {

    private static final String FINDRACO_RESOURCE = ConnectorFlow.RESOURCE;
    private static final String DARUMA_RESOURCE = "http://daruma.localhost/mcp";
    private static final String DARUMA_SCOPES = "daruma.read daruma.write";

    private ConnectorFlow findraco;
    private ConnectorFlow daruma;

    @BeforeEach
    void flows() {
        findraco = new ConnectorFlow(mockMvc, accounts);
        daruma = new ConnectorFlow(mockMvc, accounts, DARUMA_RESOURCE, DARUMA_SCOPES);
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
        User user = accounts.aUser();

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
        ConnectorFlow unnamed = new ConnectorFlow(mockMvc, accounts, null, ConnectorFlow.SCOPE);

        JsonNode tokens = unnamed.connect(accounts.aUser());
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
        User user = accounts.aUser();
        String darumaCode = daruma.code(user);

        daruma.exchange(darumaCode, FINDRACO_RESOURCE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_target"));

        String refreshToken =
                daruma.connect(accounts.aUser()).path("refresh_token").asString();
        daruma.refresh(refreshToken, CLIENT_ID, FINDRACO_RESOURCE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_target"));
    }
}
