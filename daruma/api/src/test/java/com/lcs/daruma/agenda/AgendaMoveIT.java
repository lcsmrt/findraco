package com.lcs.daruma.agenda;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.agenda.controller.AgendaRoutes;
import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.DayPlanEntry;
import com.lcs.daruma.training.service.TrainingConfigService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Moving a planned habit within the week. The clock is pinned to Friday 2026-12-11 at noon in the default zone, so the
 * week runs from Sunday the 6th to Saturday the 12th and the days that can still be reached are the 11th and the 12th.
 */
@Import(AgendaMoveIT.FixedClockConfig.class)
class AgendaMoveIT extends AbstractDarumaIT {

    private static final Instant NOW = Instant.parse("2026-12-11T15:00:00Z");
    private static final String THURSDAY = "2026-12-10";
    private static final String FRIDAY = "2026-12-11";
    private static final String SATURDAY = "2026-12-12";
    private static final String NEXT_SUNDAY = "2026-12-13";
    private static final String WEEK_START = "2026-12-06";

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfig {

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TrainingConfigService training;

    private static PlayerRef ref(String player) {
        return new PlayerRef(ISSUER, player);
    }

    private void plan(String player, String day, String routine) {
        training.planWeek(ref(player), List.of(new DayPlanEntry(LocalDate.parse(day), routine)));
    }

    /** A training series of the routine on Fridays, with its own time of 19:30. */
    private long fridaySeries(String player, String routine) {
        return darumaJdbc
                .sql("INSERT INTO agenda_series (player_id, kind, routine_code, weekdays, start_time, starts_on) "
                        + "VALUES (:player, 'treino', :code, 32, '19:30', '2026-12-01') RETURNING id")
                .param("player", player(player))
                .param("code", routine)
                .query(Long.class)
                .single();
    }

    private JsonNode week(String player) throws Exception {
        String body = mockMvc.perform(
                        get(CharacterRoutes.WEEK).param("start", WEEK_START).with(asPlayer(player)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(body);
    }

    /** The blocks of one day of the week, by title; the sleep every day has is left out. */
    private Map<String, JsonNode> blocks(JsonNode week, String day) {
        Map<String, JsonNode> blocks = new LinkedHashMap<>();
        for (JsonNode d : week.path("days")) {
            if (day.equals(d.path("date").asString())) {
                d.path("agenda").path("blocks").forEach(b -> {
                    if (!"Sono".equals(b.path("type").asString())) {
                        blocks.put(b.path("title").asString(), b);
                    }
                });
            }
        }
        return blocks;
    }

    private ResultActions move(String player, Map<String, Object> block, String toDay) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>(block);
        body.put("toDay", toDay);
        return mockMvc.perform(post(AgendaRoutes.MOVES)
                .with(asPlayer(player))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private static Map<String, Object> eventRef(JsonNode block) {
        return Map.of(
                "eventId",
                block.path("eventId").asLong(),
                "version",
                block.path("version").asLong());
    }

    /** A gym and a workout of the day, which marks the day's first planned workout as done. */
    private void workoutOn(String player, String day) throws Exception {
        var claude = mcpClient(player, READ_WRITE);
        claude.callJson(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Supino reto com barra", "peso_base_kg", 20))));
        claude.callJson(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        45,
                        "esforco",
                        7,
                        "dia",
                        day,
                        "series",
                        List.of(Map.of(
                                "exercicio", "Supino reto com barra", "carga_kg", 10, "series", 3, "repeticoes", 8))));
    }

    @Test
    void movesAnOccurrenceToTheDayAtTheSameTime() throws Exception {
        String player = "player-move-ok";
        long series = fridaySeries(player, "B");
        plan(player, FRIDAY, "A");
        darumaJdbc
                .sql("INSERT INTO agenda_habit_times (player_id, habit, start_time) VALUES (:player, 'training', "
                        + "'18:00')")
                .param("player", player(player))
                .update();
        JsonNode before = week(player);
        JsonNode single = blocks(before, FRIDAY).get("Treino A");
        assertThat(blocks(before, FRIDAY).get("Treino B").path("seriesId").asLong())
                .isEqualTo(series);

        move(player, Map.of("seriesId", series, "day", FRIDAY), SATURDAY).andExpect(status().isOk());
        move(player, eventRef(single), SATURDAY).andExpect(status().isOk());

        JsonNode after = week(player);
        assertThat(blocks(after, FRIDAY)).isEmpty();
        assertThat(blocks(after, SATURDAY).keySet()).containsExactlyInAnyOrder("Treino A", "Treino B");
        assertThat(blocks(after, SATURDAY).get("Treino B").path("start").asString())
                .isEqualTo("19:30");
        assertThat(blocks(after, SATURDAY).get("Treino A").path("start").asString())
                .isEqualTo("18:00");
    }

    @Test
    void movingOntoADayWithAWorkoutKeepsBoth() throws Exception {
        String player = "player-move-both";
        plan(player, FRIDAY, "A");
        plan(player, SATURDAY, "B");

        move(player, eventRef(blocks(week(player), FRIDAY).get("Treino A")), SATURDAY)
                .andExpect(status().isOk());

        JsonNode after = week(player);
        assertThat(blocks(after, SATURDAY).keySet()).containsExactlyInAnyOrder("Treino A", "Treino B");
        assertThat(count("agenda_events")).isEqualTo(2);
    }

    @Test
    void refusesPastOrDoneBlocks() throws Exception {
        String player = "player-move-refused";
        plan(player, THURSDAY, "A");
        plan(player, FRIDAY, "B");
        JsonNode before = week(player);
        Map<String, Object> past = eventRef(blocks(before, THURSDAY).get("Treino A"));
        Map<String, Object> planned = eventRef(blocks(before, FRIDAY).get("Treino B"));

        move(player, past, SATURDAY).andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));
        move(player, planned, NEXT_SUNDAY).andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));
        move(player, planned, THURSDAY).andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));
        move(player, planned, FRIDAY).andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));
        workoutOn(player, FRIDAY);
        move(player, planned, SATURDAY).andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));

        JsonNode after = week(player);
        assertThat(blocks(after, THURSDAY)).containsOnlyKeys("Treino A");
        assertThat(blocks(after, FRIDAY)).containsOnlyKeys("Treino B");
        assertThat(blocks(after, SATURDAY)).isEmpty();
    }

    @Test
    void aMoveKeepsGoalsAndFolgas() throws Exception {
        String player = "player-move-goals";
        workoutOn(player, THURSDAY);
        plan(player, FRIDAY, "A");
        JsonNode before = week(player);

        move(player, eventRef(blocks(before, FRIDAY).get("Treino A")), SATURDAY).andExpect(status().isOk());

        JsonNode after = week(player);
        assertThat(blocks(after, SATURDAY)).containsOnlyKeys("Treino A");
        List<JsonNode> training = new ArrayList<>();
        after.path("habits").forEach(h -> {
            if ("training".equals(h.path("habit").asString())) {
                training.add(h);
            }
        });
        assertThat(training.getFirst().path("done").asInt()).isEqualTo(1);
        assertThat(after.path("habits")).isEqualTo(before.path("habits"));
        assertThat(after.path("days").findValues("folgas"))
                .isEqualTo(before.path("days").findValues("folgas"));
    }

    @Test
    void concurrentMoveIsRefused() throws Exception {
        String player = "player-move-stale";
        plan(player, FRIDAY, "A");
        Map<String, Object> block = eventRef(blocks(week(player), FRIDAY).get("Treino A"));

        move(player, block, SATURDAY).andExpect(status().isOk());
        move(player, block, FRIDAY).andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));

        assertThat(blocks(week(player), SATURDAY)).containsOnlyKeys("Treino A");
        assertThat(blocks(week(player), FRIDAY)).isEmpty();

        long series = fridaySeries(player, "B");
        Map<String, Object> occurrence = Map.of("seriesId", series, "day", FRIDAY);
        move(player, occurrence, SATURDAY).andExpect(status().isOk());
        move(player, occurrence, SATURDAY).andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));

        assertThat(blocks(week(player), SATURDAY)).containsKey("Treino B");
        assertThat(blocks(week(player), FRIDAY)).doesNotContainKey("Treino B");
    }

    @Test
    void aSleepBlockIsNeverMovable() throws Exception {
        String player = "player-move-sleep";
        var claude = mcpClient(player, READ_WRITE);
        long series = claude.callJson(
                        "horario_sono",
                        Map.of(
                                "dormir",
                                "23:00",
                                "duracao_min",
                                420,
                                "dias_semana",
                                List.of("sex"),
                                "a_partir_de",
                                "2026-12-07"))
                .path("result")
                .path("seriesId")
                .asLong();
        claude.callJson("horario_sono", Map.of("dormir", "23:00", "duracao_min", 420, "dia", SATURDAY));

        JsonNode friday = sleepOn(week(player), FRIDAY, "seriesId");
        JsonNode saturday = sleepOn(week(player), SATURDAY, "eventId");

        assertThat(friday.path("seriesId").asLong()).isEqualTo(series);
        assertThat(friday.path("movable").asBoolean()).isFalse();
        assertThat(friday.path("movableDays")).isEmpty();
        assertThat(saturday.path("eventId").isNumber()).isTrue();
        assertThat(saturday.path("movable").asBoolean()).isFalse();
        assertThat(saturday.path("movableDays")).isEmpty();
        move(player, Map.of("seriesId", series, "day", FRIDAY), SATURDAY)
                .andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));
        move(player, eventRef(saturday), FRIDAY).andExpect(problem(HttpStatus.CONFLICT, "move-not-allowed"));
    }

    /** The part of a stored sleep (set by {@code idField}, "seriesId" or "eventId") that starts on {@code day}. */
    private JsonNode sleepOn(JsonNode week, String day, String idField) {
        List<JsonNode> found = new ArrayList<>();
        for (JsonNode d : week.path("days")) {
            if (day.equals(d.path("date").asString())) {
                d.path("agenda").path("blocks").forEach(b -> {
                    if ("Sono".equals(b.path("type").asString())
                            && b.path(idField).isNumber()
                            && !b.path("fromPrevious").asBoolean()) {
                        found.add(b);
                    }
                });
            }
        }
        assertThat(found).hasSize(1);
        return found.getFirst();
    }

    @Test
    void withoutASessionTheMoveIsUnauthenticated() throws Exception {
        mockMvc.perform(post(AgendaRoutes.MOVES)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":1,\"toDay\":\"" + SATURDAY + "\"}"))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }
}
