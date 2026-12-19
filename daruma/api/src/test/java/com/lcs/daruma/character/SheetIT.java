package com.lcs.daruma.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.controller.TrainingRoutes;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Ficha: the attributes with level and next step, and what it shows while the rulers lack a profile. */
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

        assertThat(sheet.path("rulesVersion").asInt()).isEqualTo(9);
        assertThat(sheet.path("forca").path("missing").asString()).isEqualTo("PROFILE");
        JsonNode lift = sheet.path("forca").path("lifts").path(0);
        assertThat(lift.path("name").asString()).isEqualTo("Supino reto com barra");
        assertThat(lift.path("setKg").asDouble()).isEqualTo(80.0);
        assertThat(lift.path("setReps").asInt()).isEqualTo(5);
        assertThat(lift.path("level").isNull()).isTrue();
        assertThat(lift.path("ratio").isNull()).isTrue();
        assertThat(sheet.path("forca").path("level").isNull()).isTrue();
    }

    @Test
    void liftShowsRatioLevelAndTheSetItCameFrom() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        benchSession(day, 5, 10);
        call(
                "configurar_perfil",
                Map.of("nascimento", gameToday().minusYears(28).toString(), "sexo", "M"));
        call("registrar_peso", Map.of("kg", 62, "dia", day.toString()));

        JsonNode lift = sheet().path("forca").path("lifts").path(0);

        // 25 x (1 + 10/30) / 62 = 0.54: position 7.3, Iniciante III for a man of 28.
        assertThat(lift.path("name").asString()).isEqualTo("Supino reto com barra");
        assertThat(lift.path("ratio").asDouble()).isCloseTo(0.5376, within(0.0001));
        assertThat(lift.path("level").path("name").asString()).isEqualTo("Iniciante III");
        assertThat(lift.path("setKg").asDouble()).isEqualTo(25.0);
        assertThat(lift.path("setReps").asInt()).isEqualTo(10);
        assertThat(lift.path("bodyweight").asBoolean()).isFalse();
        assertThat(lift.path("needsShortSet").asBoolean()).isFalse();
        assertThat(lift.has("e1rm")).isFalse();
    }

    /** A calf session: 60 kg x 12 on both legs and 40 kg x 8 on one, whose 12-rep estimate would read 84 kg. */
    private void calfSession(LocalDate day) throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bernal",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Panturrilha em pé", "peso_base_kg", 0))));
        call(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bernal",
                        "minutos",
                        45,
                        "esforco",
                        7,
                        "dia",
                        day.toString(),
                        "series",
                        List.of(
                                Map.of("exercicio", "Panturrilha em pé", "carga_kg", 60, "series", 2, "repeticoes", 12),
                                Map.of(
                                        "exercicio",
                                        "Panturrilha em pé",
                                        "carga_kg",
                                        40,
                                        "series",
                                        1,
                                        "repeticoes",
                                        8,
                                        "unilateral",
                                        true))));
    }

    private String body(String route) throws Exception {
        return mockMvc.perform(get(route).with(asPlayer(PLAYER)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    @Test
    void sheetRecordsLeaveTrainingOut() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        calfSession(day);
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

        assertThat(sheet.path("records").valueStream().map(r -> r.path("kind").asString()))
                .containsExactly("PAGES_IN_A_DAY");
        assertThat(sheet.toString()).doesNotContain("Panturrilha");
    }

    @Test
    void forcaListsUnmeasuredLiftsAndTheMeasuredCount() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        benchSession(day, 45, 5);
        call(
                "configurar_perfil",
                Map.of("nascimento", gameToday().minusYears(30).toString(), "sexo", "M"));
        call("registrar_peso", Map.of("kg", 80, "dia", day.toString()));

        JsonNode forca = sheet().path("forca");

        assertThat(forca.path("measuredCount").asInt()).isEqualTo(1);
        assertThat(forca.path("rulerLiftCount").asInt()).isEqualTo(6);
        assertThat(forca.path("lifts").valueStream().map(l -> l.path("name").asString()))
                .containsExactly("Supino reto com barra");
        assertThat(forca.path("unmeasured")
                        .valueStream()
                        .map(l -> l.path("name").asString()))
                .containsExactly(
                        "Agachamento livre",
                        "Levantamento terra",
                        "Desenvolvimento com barra",
                        "Remada curvada com barra",
                        "Barra fixa");
    }

    @Test
    void noResponseCarriesAnEstimatedOneRepMax() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        benchSession(day, 5, 10);
        calfSession(day);

        for (String route : List.of(CharacterRoutes.SHEET, CharacterRoutes.HOME, TrainingRoutes.TRAINING)) {
            assertThat(fieldNames(objectMapper.readTree(body(route))))
                    .as("fields of %s", route)
                    .isNotEmpty()
                    .noneMatch(name -> name.equalsIgnoreCase("e1rm"));
        }
        assertThat(Files.readString(Path.of("daruma-openapi.json"))).doesNotContainIgnoringCase("e1rm");
    }

    private static List<String> fieldNames(JsonNode node) {
        List<String> names = new ArrayList<>();
        if (node.isObject()) {
            node.properties().forEach(field -> {
                names.add(field.getKey());
                names.addAll(fieldNames(field.getValue()));
            });
        } else if (node.isArray()) {
            node.valueStream().forEach(item -> names.addAll(fieldNames(item)));
        }
        return names;
    }

    @Test
    void sheetCarriesEachAttributesLevelAndNextStep() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        benchSession(day, 45, 5);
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

        // Bench 65 x 5 at 80 kg: ratio 0.948, position 31.9, Praticante III; 70 kg x 5 reaches Praticante II.
        assertThat(sheet.path("rulesVersion").asInt()).isEqualTo(9);
        assertThat(sheet.path("forca").path("missing").isNull()).isTrue();
        assertThat(sheet.path("profile").path("age").asInt()).isEqualTo(30);
        assertThat(sheet.path("profile").path("bodyweight").asDouble()).isEqualTo(80.0);
        JsonNode lift = sheet.path("forca").path("lifts").path(0);
        assertThat(lift.path("ratio").asDouble()).isCloseTo(0.9479, within(0.001));
        assertThat(lift.path("level").path("name").asString()).isEqualTo("Praticante III");
        assertThat(lift.path("nextKg").asDouble()).isEqualTo(70.0);
        JsonNode forca = sheet.path("forca").path("level");
        assertThat(forca.path("name").asString()).isEqualTo("Praticante III");
        assertThat(forca.path("tier").asString()).isEqualTo("Praticante");
        assertThat(forca.path("division").asString()).isEqualTo("III");
        assertThat(forca.path("next").asString()).isEqualTo("Praticante II");
        assertThat(sheet.path("ladder").path("tiers")).hasSize(8);
        assertThat(sheet.path("ladder").path("starts").path(1).asDouble()).isEqualTo(20.0);
        // 45 ml/kg/min at 30 for a man: position 64.65, Intermediário I.
        assertThat(sheet.path("resistencia").path("level").path("name").asString())
                .isEqualTo("Intermediário I");
        assertThat(sheet.path("resistencia").path("source").asString()).isEqualTo("lab");
        assertThat(sheet.path("vigor").path("value").isNull()).isTrue();
        assertThat(sheet.path("sabedoria").path("totalPages").asInt()).isEqualTo(30);
        assertThat(sheet.path("sabedoria").path("level").path("name").asString())
                .isEqualTo("Iniciante IV");
        assertThat(sheet.path("sabedoria").path("nextPages").asInt()).isEqualTo(63);
        assertThat(sheet.path("sabedoria").path("byArea").path(0).path("name").asString())
                .isEqualTo("Filosofia");
        assertThat(sheet.path("records").path(0).path("label").asString()).isEqualTo("Páginas em um dia");
        assertThat(sheet.path("series").path("months")).hasSize(12);
        assertThat(sheet.path("series").path("forca")).hasSize(12);
        assertThat(sheet.path("series").path("forca").path(11).path("name").asString())
                .isEqualTo("Praticante III");
        assertThat(fieldNames(sheet)).doesNotContain("change30d", "profileMissing");
    }

    @Test
    void missingReasonsFollowTheProfileTheRulerSetsAndTheVo2max() throws Exception {
        JsonNode bare = sheet();

        assertThat(bare.path("forca").path("missing").asString()).isEqualTo("PROFILE");
        assertThat(bare.path("resistencia").path("missing").asString()).isEqualTo("PROFILE");
        assertThat(bare.path("vigor").path("nights").asInt()).isZero();
        assertThat(bare.path("vigor").path("minNights").asInt()).isEqualTo(7);
        assertThat(bare.path("vigor").path("level").isNull()).isTrue();
        assertThat(bare.path("sabedoria").path("level").path("name").asString()).isEqualTo("Iniciante IV");

        call(
                "configurar_perfil",
                Map.of("nascimento", gameToday().minusYears(30).toString(), "sexo", "M"));
        call("registrar_peso", Map.of("kg", 80));

        JsonNode withProfile = sheet();

        assertThat(withProfile.path("forca").path("missing").asString()).isEqualTo("RULER_SET");
        assertThat(withProfile.path("resistencia").path("missing").asString()).isEqualTo("VO2MAX");
    }

    @Test
    void resistenciaKeepsItsLevelWithoutBodyweightWhileForcaAsksForTheProfile() throws Exception {
        call(
                "configurar_perfil",
                Map.of("nascimento", gameToday().minusYears(30).toString(), "sexo", "M"));
        call("registrar_vo2max", Map.of("fonte", "laboratorio", "valor", 45.0));

        JsonNode noWeight = sheet();

        assertThat(noWeight.path("forca").path("missing").asString()).isEqualTo("PROFILE");
        assertThat(noWeight.path("resistencia").path("missing").isNull()).isTrue();
        call("registrar_peso", Map.of("kg", 80, "dia", gameToday().toString()));
        JsonNode withWeight = sheet();
        assertThat(withWeight.path("resistencia").path("level").path("name").asString())
                .isNotEmpty();
        assertThat(noWeight.path("resistencia").path("level").path("name").asString())
                .isEqualTo(withWeight
                        .path("resistencia")
                        .path("level")
                        .path("name")
                        .asString());
    }
}
