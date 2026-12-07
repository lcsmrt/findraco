package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.Exercise;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** The tools Claude reads and writes with: what they list, what they answer and what the narration says. */
class DarumaMcpToolsIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-tools";

    @Test
    void catalogListsExercisesGroupsRulerLiftsAndAreas() throws Exception {
        JsonNode reply = mcpClient(PLAYER, READ_WRITE).callJson("ver_catalogo", Map.of());

        JsonNode result = reply.path("result");
        assertThat(result.path("exercises")).hasSize(Exercise.values().length);
        JsonNode bench = result.path("exercises")
                .valueStream()
                .filter(e -> "Supino reto com barra".equals(e.path("name").asString()))
                .findFirst()
                .orElseThrow();
        assertThat(bench.path("muscleGroupLabel").asString()).isEqualTo("Peito");
        assertThat(bench.path("equipmentLabel").asString()).isEqualTo("Barra livre");
        assertThat(bench.path("rulerLift").asBoolean()).isTrue();
        assertThat(result.path("rulerLifts").valueStream().map(JsonNode::asString))
                .containsExactlyInAnyOrder(
                        "Agachamento livre",
                        "Supino reto com barra",
                        "Levantamento terra",
                        "Desenvolvimento com barra");
        assertThat(result.path("areas")).hasSize(12);
        assertThat(result.path("areas").valueStream().map(a -> a.path("name").asString()))
                .contains("Filosofia", "Economia e negócios");
        assertThat(reply.path("narracao").asString())
                .contains("Peito: Supino reto com barra (Barra livre)")
                .contains("Régua de Força: Agachamento livre, Supino reto com barra");
        assertThat(count("players")).isZero();
    }
}
