package com.lcs.findraco.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.shared.web.ApiRoutes;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.support.McpClient;
import com.lcs.findraco.user.model.User;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import tools.jackson.databind.JsonNode;

/** The MCP chain: who may reach {@code /mcp}, what it tells the rest, and how many calls it takes. */
@TestPropertySource(properties = {"app.rate-limit.mcp-user.capacity=2", "app.rate-limit.mcp-user.period=PT1H"})
class McpSecurityIT extends AbstractIntegrationTest {

    private static final String DARUMA_MCP_AUDIENCE = "http://daruma.localhost/mcp";

    private static final String CHALLENGE =
            "Bearer resource_metadata=\"http://localhost/.well-known/oauth-protected-resource\"";

    @Test
    void anonymousGetsResourceMetadataChallenge() throws Exception {
        String initialize = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}";

        mockMvc.perform(post("/mcp").contentType("application/json").content(initialize))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, CHALLENGE));
        mockMvc.perform(post("/mcp")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-token")
                        .contentType("application/json")
                        .content(initialize))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, CHALLENGE));
    }

    @Test
    void protectedResourceMetadata() throws Exception {
        for (String path :
                List.of("/.well-known/oauth-protected-resource", "/.well-known/oauth-protected-resource/mcp")) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.resource").value("http://localhost/mcp"))
                    .andExpect(jsonPath("$.authorization_servers", contains(ACCOUNT.issuer())))
                    .andExpect(jsonPath("$.scopes_supported", contains("findraco.mcp")));
        }
    }

    @Test
    void tokensDoNotCrossChains() throws Exception {
        User user = fixtures.aUser();
        String mcpToken = McpClient.token(ACCOUNT, user);

        mockMvc.perform(get(ApiRoutes.PLAN).header(HttpHeaders.AUTHORIZATION, "Bearer " + mcpToken))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/mcp")
                        .with(testSessions.asUser(user))
                        .contentType("application/json")
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                .andExpect(status().isUnauthorized());
        assertThat(new McpClient(mockMvc, mcpToken)
                        .initialize()
                        .path("result")
                        .path("serverInfo")
                        .path("name")
                        .asString())
                .isEqualTo("findraco");
    }

    @Test
    void wrongAudienceOrScopeRefused() throws Exception {
        User user = fixtures.aUser();

        for (String token : List.of(
                McpClient.token(ACCOUNT, user, "http://localhost/other", List.of(McpClient.SCOPE)),
                McpClient.token(ACCOUNT, user, McpClient.RESOURCE, List.of("other.scope")))) {
            assertInitializeRefused(token);
        }
    }

    /** A token the account issues for Daruma's connector (its `daruma` resource) does not open findraco's MCP. */
    @Test
    void tokenForDarumasAudienceIsRejected() throws Exception {
        User user = fixtures.aUser();

        assertInitializeRefused(McpClient.token(ACCOUNT, user, DARUMA_MCP_AUDIENCE, List.of(McpClient.SCOPE)));
    }

    private void assertInitializeRefused(String token) throws Exception {
        String initialize = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}";
        mockMvc.perform(post("/mcp")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content(initialize))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rateLimitIsToolError() throws Exception {
        User user = fixtures.aUser();
        fixtures.aPlan(user);
        McpClient client = new McpClient(mockMvc, McpClient.token(ACCOUNT, user));

        assertThat(client.callTool("list_plans", Map.of()).path("isError").asBoolean())
                .isFalse();
        assertThat(client.callTool("list_plans", Map.of()).path("isError").asBoolean())
                .isFalse();
        JsonNode refused = client.callTool("list_plans", Map.of());

        assertThat(refused.path("isError").asBoolean()).isTrue();
        assertThat(refused.path("content").path(0).path("text").asString()).contains("Retry in a moment");
    }
}
