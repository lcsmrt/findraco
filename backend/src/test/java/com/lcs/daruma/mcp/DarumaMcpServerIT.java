package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.findraco.support.McpClient;
import com.lcs.findraco.user.model.User;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;

/**
 * Daruma's MCP server runs beside findraco's in one application and the two never meet: each lists only its own tools
 * and answers only its own.
 */
class DarumaMcpServerIT extends AbstractDarumaIT {

    static final List<String> DARUMA_TOOLS = List.of(
            "ver_personagem",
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
            "registrar_vo2max");

    @Autowired
    private JWKSource<SecurityContext> jwkSource;

    private static List<String> names(JsonNode tools) {
        return tools.valueStream().map(tool -> tool.path("name").asString()).toList();
    }

    @Test
    void darumaListsOnlyItsToolsAndFindracoOnlyItsOwn() throws Exception {
        User user = fixtures.aUser();

        List<String> daruma = names(mcpClient("player-tools", READ_WRITE).listTools());
        List<String> findraco = names(new McpClient(mockMvc, McpClient.token(jwkSource, user)).listTools());

        assertThat(daruma).containsExactlyInAnyOrderElementsOf(DARUMA_TOOLS);
        assertThat(findraco).isNotEmpty().doesNotContainAnyElementsOf(DARUMA_TOOLS);
        assertThat(daruma).doesNotContainAnyElementsOf(findraco);
    }

    @Test
    void aFindracoToolIsUnknownToDaruma() throws Exception {
        User user = fixtures.aUser();
        String findracoTool = names(new McpClient(mockMvc, McpClient.token(jwkSource, user)).listTools())
                .getFirst();

        JsonNode result = mcpClient("player-tools", READ_WRITE).callToolRaw(findracoTool, Map.of());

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
    void verPersonagemReturnsTheCharacterAndATemplateNarration() throws Exception {
        JsonNode reply = mcpClient("player-empty", READ_WRITE).callJson("ver_personagem", Map.of());

        assertThat(reply.path("character").path("level").asInt()).isEqualTo(1);
        assertThat(reply.path("character").path("hp").asInt()).isEqualTo(100);
        assertThat(reply.path("character").path("week").path("goal").asInt()).isEqualTo(5);
        assertThat(reply.path("narracao").asString())
                .startsWith("Nível 1 · 0 XP (0/50 para o próximo nível) · HP 100 · 0/5 nesta semana.");
        assertThat(count("players")).isZero();
    }
}
