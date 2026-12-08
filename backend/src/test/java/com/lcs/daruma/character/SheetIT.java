package com.lcs.daruma.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Ficha: the attributes with tier and progress, and what it shows while the rulers lack a profile. */
class SheetIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-sheet";

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode call(String tool, Map<String, Object> arguments) throws Exception {
        return mcpClient(PLAYER, READ_WRITE).callJson(tool, arguments);
    }

    private JsonNode sheet() throws Exception {
        return objectMapper.readTree(mockMvc.perform(get(CharacterRoutes.SHEET).with(asPlayer(PLAYER)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    /** A bench session three days ago: a 20 kg bar plus 60 kg, 5 reps, so an estimate of 80 x (1 + 5/30). */
    private void benchSession(LocalDate day) throws Exception {
        benchSession(day, 60, 5);
    }

    private void benchSession(LocalDate day, double addedKg, int reps) throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Supino reto com barra", "peso_base_kg", 20))));
        call(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        60,
                        "esforco",
                        8,
                        "dia",
                        day.toString(),
                        "series",
                        List.of(Map.of(
                                "exercicio",
                                "Supino reto com barra",
                                "carga_kg",
                                addedKg,
                                "series",
                                3,
                                "repeticoes",
                                reps))));
    }

    @Test
    void missingProfileShowsTheSetWithoutTier() throws Exception {
        benchSession(gameToday().minusDays(3));

        JsonNode sheet = sheet();

        assertThat(sheet.path("rulesVersion").asInt()).isEqualTo(5);
        assertThat(sheet.path("profileMissing").asBoolean()).isTrue();
        JsonNode lift = sheet.path("forca").path("lifts").path(0);
        assertThat(lift.path("name").asString()).isEqualTo("Supino reto com barra");
        assertThat(lift.path("setKg").asDouble()).isEqualTo(80.0);
        assertThat(lift.path("setReps").asInt()).isEqualTo(5);
        assertThat(lift.path("tier").isNull()).isTrue();
        assertThat(lift.path("ratio").isNull()).isTrue();
        assertThat(sheet.path("forca").path("overall").isNull()).isTrue();
        assertThat(sheet.path("forca").path("tier").isNull()).isTrue();
    }

    @Test
    void liftShowsRatioTierAndTheSetItCameFrom() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        benchSession(day, 5, 10);
        call(
                "configurar_perfil",
                Map.of("nascimento", gameToday().minusYears(28).toString(), "sexo", "M"));
        call("registrar_peso", Map.of("kg", 62, "dia", day.toString()));

        JsonNode lift = sheet().path("forca").path("lifts").path(0);

        // 25 x (1 + 10/30) / 62 = 0.54: Iniciante (0.50) for a man of 28.
        assertThat(lift.path("name").asString()).isEqualTo("Supino reto com barra");
        assertThat(lift.path("ratio").asDouble()).isCloseTo(0.5376, within(0.0001));
        assertThat(lift.path("tier").asString()).isEqualTo("Iniciante");
        assertThat(lift.path("setKg").asDouble()).isEqualTo(25.0);
        assertThat(lift.path("setReps").asInt()).isEqualTo(10);
        assertThat(lift.path("bodyweight").asBoolean()).isFalse();
        assertThat(lift.path("needsShortSet").asBoolean()).isFalse();
        assertThat(lift.has("e1rm")).isFalse();
    }

    @Test
    void sheetCarriesTierProgressRecordsAndTheSeries() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        benchSession(day);
        call(
                "configurar_perfil",
                Map.of("nascimento", gameToday().minusYears(30).toString(), "sexo", "M"));
        call("registrar_peso", Map.of("kg", 80, "dia", day.toString()));
        call("registrar_vo2max", Map.of("fonte", "laboratorio", "valor", 45.0, "dia", day.toString()));
        long book = call(
                        "cadastrar_livro",
                        Map.of(
                                "titulo",
                                "Meditações",
                                "autor",
                                "Marco Aurélio",
                                "paginas",
                                100,
                                "area",
                                "filosofia",
                                "genero",
                                "Estoicismo"))
                .path("result")
                .path("id")
                .asLong();
        call("registrar_leitura", Map.of("livro", book, "paginas", 30, "dia", day.toString()));

        JsonNode sheet = sheet();

        // The estimate 93.33 over 80 kg is 1.167 x bodyweight: Novato (0.75) on the way to Intermediário (1.25).
        assertThat(sheet.path("profileMissing").asBoolean()).isFalse();
        assertThat(sheet.path("profile").path("age").asInt()).isEqualTo(30);
        assertThat(sheet.path("profile").path("bodyweight").asDouble()).isEqualTo(80.0);
        JsonNode lift = sheet.path("forca").path("lifts").path(0);
        assertThat(lift.path("ratio").asDouble()).isCloseTo(1.1667, within(0.001));
        assertThat(lift.path("tier").asString()).isEqualTo("Novato");
        assertThat(lift.path("nextTier").asString()).isEqualTo("Intermediário");
        assertThat(lift.path("progressPercent").asDouble()).isCloseTo(83.3, within(0.1));
        assertThat(sheet.path("forca").path("tier").asString()).isEqualTo("Novato");
        // 45 ml/kg/min at 30 for a man: Bom (44.0), Excelente from 48.3.
        assertThat(sheet.path("resistencia").path("tier").asString()).isEqualTo("Bom");
        assertThat(sheet.path("resistencia").path("source").asString()).isEqualTo("lab");
        assertThat(sheet.path("vigor").path("value").isNull()).isTrue();
        assertThat(sheet.path("sabedoria").path("totalPages").asInt()).isEqualTo(30);
        assertThat(sheet.path("sabedoria").path("byArea").path(0).path("name").asString())
                .isEqualTo("Filosofia");
        assertThat(sheet.path("records").path(0).path("label").asString()).isEqualTo("Supino reto com barra");
        assertThat(sheet.path("series").path("months")).hasSize(12);
        assertThat(sheet.path("series").path("forca")).hasSize(12);
        assertThat(sheet.path("series").path("forca").path(11).asDouble()).isGreaterThan(0.0);
    }
}
