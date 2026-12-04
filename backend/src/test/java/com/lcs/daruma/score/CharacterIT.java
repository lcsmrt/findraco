package com.lcs.daruma.score;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.night.controller.NightRoutes;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.score.controller.ScoreRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** The character endpoint: what the screen shows is read from the facts, and a read never writes. */
class CharacterIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-character";

    @Autowired
    private Clock clock;

    @Autowired
    private ObjectMapper objectMapper;

    private NightClock nightClock() {
        return new NightClock(clock.instant(), PlayerZones.DEFAULT);
    }

    private LocalDate weekStart() {
        return NightClock.weekOf(nightClock().gameToday());
    }

    private ResultActions character(String player) throws Exception {
        return mockMvc.perform(get(ScoreRoutes.CHARACTER).with(asPlayer(player)));
    }

    private JsonNode characterJson(String player) throws Exception {
        return objectMapper.readTree(character(player)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    @Test
    void nightWithoutFactIsSemRegistro() throws Exception {
        long id = player(PLAYER);
        fact(id, weekStart(), "fiz", Instant.now(), "America/Sao_Paulo");

        JsonNode week = characterJson(PLAYER).path("week");

        assertThat(week.path("nights").get(0).path("state").asString()).isEqualTo("FIZ");
        for (int night = 1; night < 7; night++) {
            assertThat(week.path("nights").get(night).path("state").asString()).isEqualTo("SEM_REGISTRO");
        }
        assertThat(characterJson(PLAYER).path("hp").asInt()).isEqualTo(100);
    }

    @Test
    void scoreResponsesCarryRulesVersion() throws Exception {
        character(PLAYER).andExpect(jsonPath("$.rulesVersion").value(1));

        mockMvc.perform(post(NightRoutes.NIGHT)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"result\":\"FIZ\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.character.rulesVersion").value(1));
    }

    @Test
    void emptyPlayerIsLevelOneWithFullHp() throws Exception {
        JsonNode character = characterJson("player-nobody");

        assertThat(character.path("level").asInt()).isEqualTo(1);
        assertThat(character.path("xp").asInt()).isZero();
        assertThat(character.path("hp").asInt()).isEqualTo(100);
        assertThat(character.path("week").path("nights")).hasSize(7);
        character
                .path("week")
                .path("nights")
                .forEach(night -> assertThat(night.path("state").asString()).isEqualTo("SEM_REGISTRO"));
        assertThat(count("players")).isZero();
        assertThat(count("night_facts")).isZero();
    }

    @Test
    void weekShowsItsStatesTheNightsDoneAndTheGoal() throws Exception {
        long id = player(PLAYER);
        LocalDate monday = weekStart();
        Instant at = Instant.now();
        fact(id, monday, "fiz", at, "America/Sao_Paulo");
        fact(id, monday.plusDays(1), "falhei", at, "America/Sao_Paulo");
        fact(id, monday.plusDays(2), "folga", at, "America/Sao_Paulo");
        fact(id, monday.plusDays(4), "fiz", at, "America/Sao_Paulo");
        pause(id, monday.plusDays(3), monday.plusDays(3));

        JsonNode character = characterJson(PLAYER);

        List<String> states = character
                .path("week")
                .path("nights")
                .valueStream()
                .map(night -> night.path("state").asString())
                .toList();
        assertThat(states).containsExactly("FIZ", "FALHEI", "FOLGA", "PAUSA", "FIZ", "SEM_REGISTRO", "SEM_REGISTRO");
        assertThat(character.path("week").path("done").asInt()).isEqualTo(2);
        // One paused night scales the goal of 5 to round(5 * 6 / 7) = 4.
        assertThat(character.path("week").path("goal").asInt()).isEqualTo(4);
        assertThat(character.path("week").path("start").asString()).isEqualTo(monday.toString());
        assertThat(character.path("xp").asInt()).isEqualTo(20);
        assertThat(character.path("level").asInt()).isEqualTo(1);
        assertThat(character.path("xpForNextLevel").asInt()).isEqualTo(50);
    }

    @Test
    void financasShowsWithNoScoreAndTheFocusIsSleep() throws Exception {
        JsonNode character = characterJson(PLAYER);

        JsonNode corpo = character.path("areas").get(0);
        JsonNode financas = character.path("areas").get(1);
        assertThat(corpo.path("label").asString()).isEqualTo("Corpo");
        assertThat(corpo.path("scored").asBoolean()).isTrue();
        assertThat(financas.path("label").asString()).isEqualTo("Finanças");
        assertThat(financas.path("scored").asBoolean()).isFalse();
        assertThat(character.path("focus").path("habit").asString()).isEqualTo("sono");
        assertThat(character.path("focus").path("area").asString()).isEqualTo("corpo");
    }

    @Test
    void openNightsListStartedNightsWithTheDeadlineOfTheirWeek() throws Exception {
        JsonNode open = characterJson(PLAYER).path("openNights");

        assertThat(open).isNotEmpty();
        LocalDate current =
                LocalDate.parse(characterJson(PLAYER).path("defaultNight").asString());
        assertThat(open.valueStream().map(night -> night.path("night").asString()))
                .contains(current.toString())
                .allSatisfy(night -> assertThat(LocalDate.parse(night)).isBeforeOrEqualTo(current));
        for (JsonNode night : open) {
            LocalDate date = LocalDate.parse(night.path("night").asString());
            OffsetDateTime deadline =
                    OffsetDateTime.parse(night.path("deadline").asString());
            // 23:59 of the Monday after the Sunday that ends the night's week.
            assertThat(deadline.toLocalDate()).isEqualTo(date.with(TemporalAdjusters.next(DayOfWeek.MONDAY)));
            assertThat(deadline.toLocalTime().toString()).isEqualTo("23:59");
        }
    }

    @Test
    void aNightWithAFactIsNotOpenAndIsTheDefaultNightResult() throws Exception {
        long id = player(PLAYER);
        LocalDate current =
                LocalDate.parse(characterJson(PLAYER).path("defaultNight").asString());
        fact(id, current, "falhei", Instant.now(), "America/Sao_Paulo");

        JsonNode character = characterJson(PLAYER);

        assertThat(character.path("defaultNightResult").asString()).isEqualTo("FALHEI");
        assertThat(character
                        .path("openNights")
                        .valueStream()
                        .map(night -> night.path("night").asString()))
                .doesNotContain(current.toString());
    }

    @Test
    void timeZoneHeaderThenStoredZoneThenDefaultDecideTheDefaultNight() throws Exception {
        LocalDate ahead = defaultNightIn("Pacific/Kiritimati");
        LocalDate behind = defaultNightIn("Etc/GMT+12");
        // 26 hours apart: the calendar dates of the two zones differ whatever the instant.
        assertThat(ahead).isAfter(behind);

        long id = player(PLAYER);
        darumaJdbc
                .sql("UPDATE players SET time_zone = 'Pacific/Kiritimati' WHERE id = :id")
                .param("id", id)
                .update();
        assertThat(LocalDate.parse(characterJson(PLAYER).path("defaultNight").asString()))
                .isEqualTo(ahead);

        LocalDate saoPaulo = defaultNightIn("America/Sao_Paulo");
        darumaJdbc.sql("DELETE FROM players").update();
        assertThat(LocalDate.parse(characterJson(PLAYER).path("defaultNight").asString()))
                .isEqualTo(saoPaulo);
        // A header that is no zone is ignored.
        assertThat(defaultNightIn("not-a-zone")).isEqualTo(saoPaulo);
    }

    private LocalDate defaultNightIn(String zone) throws Exception {
        return LocalDate.parse(objectMapper
                .readTree(mockMvc.perform(get(ScoreRoutes.CHARACTER)
                                .with(asPlayer(PLAYER))
                                .header(PlayerZones.HEADER, zone))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString())
                .path("defaultNight")
                .asString());
    }

    @Test
    void withoutATokenTheAnswerIsAnUnauthenticatedDarumaProblem() throws Exception {
        mockMvc.perform(get(ScoreRoutes.CHARACTER)).andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
        mockMvc.perform(get(ScoreRoutes.CHARACTER).header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }

    @Test
    void aTokenForAnotherAudienceIsUnauthenticated() throws Exception {
        String mcpToken = token(PLAYER, MCP_AUDIENCE, READ_WRITE);

        mockMvc.perform(get(ScoreRoutes.CHARACTER).header(HttpHeaders.AUTHORIZATION, "Bearer " + mcpToken))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }

    @Test
    void readingNeedsTheReadScope() throws Exception {
        String writeOnly = apiToken(PLAYER, List.of("daruma.write"));

        mockMvc.perform(get(ScoreRoutes.CHARACTER).header(HttpHeaders.AUTHORIZATION, "Bearer " + writeOnly))
                .andExpect(status().isForbidden());
    }
}
