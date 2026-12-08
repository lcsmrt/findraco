package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.support.AbstractDarumaIT;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/**
 * Daruma's MCP server lists only its own tools and answers only its own: a tool of findraco's server is unknown to it.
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
            "remover_registro");

    /** A tool of findraco's MCP server, which is another application. */
    private static final String FINDRACO_TOOL = "list_transactions";

    private static List<String> names(JsonNode tools) {
        return tools.valueStream().map(tool -> tool.path("name").asString()).toList();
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

        assertThat(reply.path("result").path("rulesVersion").asInt()).isEqualTo(5);
        assertThat(reply.path("result").path("saude").path("value").asInt()).isEqualTo(100);
        assertThat(reply.path("narracao").asString())
                .startsWith("Energia sem dados (Nenhuma noite registrada nos últimos 7 dias.), Saúde 100.")
                .contains("Sem condições ativas.")
                .endsWith("Semana: sono 0/5, treino 0/3, leitura 0/5.");
        assertThat(count("players")).isZero();
    }
}
