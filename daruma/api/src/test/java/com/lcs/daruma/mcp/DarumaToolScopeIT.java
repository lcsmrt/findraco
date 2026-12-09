package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.support.McpClient;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;

/**
 * The account's connector token reaches the tools with today's scopes ({@code daruma.read}, {@code daruma.write}).
 * Each tool needs its scope, checked before the server runs it: a token without it gets the MCP step-up answer and the
 * tool never runs.
 */
class DarumaToolScopeIT extends AbstractDarumaIT {

    private static final String STEP_UP = "Bearer error=\"insufficient_scope\", scope=\"daruma.read daruma.write\", "
            + "resource_metadata=\"http://daruma.localhost/.well-known/oauth-protected-resource/mcp\"";

    private static String call(String tool) {
        return "{\"jsonrpc\":\"2.0\",\"id\":7,\"method\":\"tools/call\",\"params\":{\"name\":\"" + tool
                + "\",\"arguments\":{}}}";
    }

    @Test
    void aReadToolWithoutReadScopeIs403WithTheStepUpChallenge() throws Exception {
        McpClient writeOnly = mcpClient("player-scope", List.of("daruma.write"));

        MvcResult refused =
                mockMvc.perform(writeOnly.request(call("ver_personagem"))).andReturn();

        assertThat(refused.getResponse().getStatus()).isEqualTo(403);
        assertThat(refused.getResponse().getHeader(HttpHeaders.WWW_AUTHENTICATE))
                .isEqualTo(STEP_UP);
    }

    @Test
    void writeToolWithoutWriteScopeIs403AndStoresNothing() throws Exception {
        McpClient readOnly = mcpClient("player-scope", List.of("daruma.read"));
        String record = "{\"jsonrpc\":\"2.0\",\"id\":8,\"method\":\"tools/call\",\"params\":{\"name\":"
                + "\"registrar_noite\",\"arguments\":{\"dormiu\":\"23:00\",\"acordou\":\"07:00\","
                + "\"como_acordou\":4}}}";

        MvcResult refused = mockMvc.perform(readOnly.request(record)).andReturn();
        MvcResult weight =
                mockMvc.perform(readOnly.request(call("registrar_peso"))).andReturn();

        assertThat(refused.getResponse().getStatus()).isEqualTo(403);
        assertThat(refused.getResponse().getHeader(HttpHeaders.WWW_AUTHENTICATE))
                .isEqualTo(STEP_UP);
        assertThat(weight.getResponse().getStatus()).isEqualTo(403);
        assertThat(count("sleep_facts")).isZero();
        assertThat(count("bodyweight_facts")).isZero();
        assertThat(count("players")).isZero();
    }

    @Test
    void accountTokenReachesToolsWithTodaysScopes() throws Exception {
        McpClient claude = mcpClient("player-scope", READ_WRITE);

        JsonNode read = claude.callJson("ver_personagem", Map.of());
        JsonNode write = claude.callTool("registrar_peso", Map.of("kg", 80));

        assertThat(read.path("result").path("rulesVersion").asInt()).isEqualTo(5);
        assertThat(write.path("isError").asBoolean(false)).isFalse();
        assertThat(count("bodyweight_facts")).isEqualTo(1);
    }

    @Test
    void aTokenWithTheScopeReachesTheToolThroughTheReadableBody() throws Exception {
        JsonNode reply = mcpClient("player-scope", List.of("daruma.read")).callJson("ver_personagem", Map.of());

        assertThat(reply.path("result").path("rulesVersion").asInt()).isEqualTo(5);
    }

    @Test
    void listingToolsNeedsNoToolScopeOnlyAToken() throws Exception {
        JsonNode tools = mcpClient("player-scope", List.of()).listTools();

        assertThat(tools).isNotEmpty();
    }

    @Test
    void aBodyOverTheBoundIsRefusedBeforeItIsRead() throws Exception {
        McpClient client = mcpClient("player-scope", List.of("daruma.read"));
        String oversized =
                "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/call\",\"params\":{\"name\":\"ver_personagem\","
                        + "\"arguments\":{\"padding\":\"" + "x".repeat(70 * 1024) + "\"}}}";

        mockMvc.perform(client.request(oversized)).andExpect(status().is(413));
    }
}
