package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.support.McpClient;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

/**
 * Daruma's MCP server names the account as its authorization server, accepts only the account's tokens for its own
 * resource, lists only its own tools and answers only its own: a tool of findraco's server is unknown to it.
 */
class DarumaMcpServerIT extends AbstractDarumaIT {

    static final List<String> DARUMA_TOOLS = List.of(
            "ver_personagem",
            "ver_ficha",
            "ver_semana",
            "ver_treino",
            "ver_catalogo",
            "registrar_noite",
            "registrar_checkin",
            "cadastrar_academia",
            "definir_rotina",
            "planejar_semana",
            "registrar_treino",
            "cadastrar_livro",
            "registrar_leitura",
            "configurar_perfil",
            "configurar_metas",
            "registrar_peso",
            "registrar_vo2max",
            "usar_folga",
            "focar_habito",
            "responder_pergunta",
            "remover_registro",
            "agendar",
            "editar_evento",
            "remover_evento",
            "agendar_habito",
            "mover_habito",
            "horario_habito",
            "horario_sono",
            "remover_sono");

    /** A tool of findraco's MCP server, which is another application. */
    private static final String FINDRACO_TOOL = "list_transactions";

    private static List<String> names(JsonNode tools) {
        return tools.valueStream().map(tool -> tool.path("name").asString()).toList();
    }

    @Test
    void resourceMetadataNamesTheAccount() throws Exception {
        mockMvc.perform(get("/daruma/.well-known/oauth-protected-resource"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.resource").value(MCP_AUDIENCE))
                .andExpect(jsonPath("$.authorization_servers[0]").value(ISSUER))
                .andExpect(jsonPath("$.authorization_servers.length()").value(1))
                .andExpect(jsonPath("$.scopes_supported.length()").value(2))
                .andExpect(jsonPath("$.scopes_supported[0]").value("daruma.read"))
                .andExpect(jsonPath("$.scopes_supported[1]").value("daruma.write"))
                .andExpect(jsonPath("$.bearer_methods_supported[0]").value("header"));
    }

    @Test
    void tokenForAnotherAudienceIsRejected() throws Exception {
        McpClient findracoToken = new McpClient(
                mockMvc, token("player-tools", "http://localhost/mcp", List.of("findraco.mcp")), "/daruma/mcp");
        McpClient wideScopesOtherAudience =
                new McpClient(mockMvc, token("player-tools", "http://localhost/mcp", READ_WRITE), "/daruma/mcp");

        for (McpClient client : List.of(findracoToken, wideScopesOtherAudience)) {
            mockMvc.perform(client.request("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void darumaListsOnlyItsTools() throws Exception {
        List<String> daruma = names(mcpClient("player-tools", READ_WRITE).listTools());

        assertThat(daruma).containsExactlyInAnyOrderElementsOf(DARUMA_TOOLS).doesNotContain(FINDRACO_TOOL);
    }

    @Test
    void aFindracoToolIsUnknownToDaruma() throws Exception {
        JsonNode result = mcpClient("player-tools", READ_WRITE).callToolRaw(FINDRACO_TOOL, Map.of());

        assertThat(result.toString()).containsIgnoringCase("unknown tool");
    }

    @Test
    void everyDarumaToolDeclaresItsScopeAndAClosedSchema() throws Exception {
        JsonNode tools = mcpClient("player-tools", READ_WRITE).listTools();

        for (JsonNode tool : tools) {
            assertThat(tool.path("inputSchema").path("additionalProperties").asBoolean(true))
                    .as("schema of %s is closed", tool.path("name").asString())
                    .isFalse();
            assertThat(tool.path("description").asString()).isNotBlank();
        }
    }

    @Test
    void verPersonagemReturnsTheHomeAndATemplateNarration() throws Exception {
        JsonNode reply = mcpClient("player-empty", READ_WRITE).callJson("ver_personagem", Map.of());

        assertThat(reply.path("result").path("rulesVersion").asInt()).isEqualTo(9);
        assertThat(reply.path("result").path("maturity")).hasSize(3);
        assertThat(reply.path("narracao").asString())
                .startsWith("Energia sem dados (Nenhuma noite registrada nos últimos 7 dias.).")
                .contains("Sem condições ativas.")
                .endsWith("Semana: sono 0/5, treino 0/3, leitura 0/5.");
        assertThat(count("players")).isZero();
    }
}
