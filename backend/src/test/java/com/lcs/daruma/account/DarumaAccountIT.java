package com.lcs.daruma.account;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.account.controller.DarumaAccountRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.user.model.User;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Taking every Daruma record out and erasing it: the player's own data, nothing of anyone else's or findraco's. */
class DarumaAccountIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-account";
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate findracoJdbc;

    private void factWithVersion(long playerId, LocalDate night, String result, int rulesVersion, String zone) {
        darumaJdbc
                .sql("INSERT INTO night_facts (player_id, habit, night, result, recorded_at, time_zone, "
                        + "schema_version, rules_version, source) "
                        + "VALUES (:player, 'sleep', :night, :result, :at, :zone, 1, :rules, 'mcp')")
                .param("player", playerId)
                .param("night", night)
                .param("result", result)
                .param("at", Instant.parse("2026-11-24T10:00:00Z").atOffset(ZoneOffset.UTC))
                .param("zone", zone)
                .param("rules", rulesVersion)
                .update();
    }

    private ResultActions erase(String player, Map<String, Object> body) throws Exception {
        return mockMvc.perform(delete(DarumaAccountRoutes.DATA)
                .with(asPlayer(player))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    @Test
    void exportReturnsFactsAndPausesWithVersionAndZone() throws Exception {
        long id = player(PLAYER);
        factWithVersion(id, MONDAY, "fiz", 1, "America/Sao_Paulo");
        factWithVersion(id, MONDAY, "falhei", 2, "Asia/Tokyo");
        factWithVersion(id, MONDAY.plusDays(1), "folga", 2, "America/Sao_Paulo");
        pause(id, MONDAY.plusDays(20), MONDAY.plusDays(26));
        long other = player("player-other");
        factWithVersion(other, MONDAY, "fiz", 1, "America/Sao_Paulo");
        pause(other, MONDAY.plusDays(2), MONDAY.plusDays(3));

        JsonNode export = objectMapper.readTree(
                mockMvc.perform(get(DarumaAccountRoutes.EXPORT).with(asPlayer(PLAYER)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());

        // Every fact, a correction included, with the rules version and zone it was recorded under.
        JsonNode facts = export.path("facts");
        assertThat(facts).hasSize(3);
        List<String> rows = facts.valueStream()
                .map(fact -> fact.path("night").asString() + " "
                        + fact.path("result").asString() + " "
                        + fact.path("rulesVersion").asInt() + " "
                        + fact.path("timeZone").asString())
                .sorted()
                .toList();
        assertThat(rows)
                .containsExactly(
                        "2026-11-23 FALHEI 2 Asia/Tokyo",
                        "2026-11-23 FIZ 1 America/Sao_Paulo",
                        "2026-11-24 FOLGA 2 America/Sao_Paulo");
        assertThat(facts.get(0).path("schemaVersion").asInt()).isEqualTo(1);
        assertThat(facts.get(0).path("recordedAt").asString()).isEqualTo("2026-11-24T10:00:00Z");
        assertThat(facts.get(0).path("source").asString()).isEqualTo("MCP");
        // Every pause, and nothing of another player.
        assertThat(export.path("pauses")).hasSize(1);
        assertThat(export.path("pauses").get(0).path("firstNight").asString()).isEqualTo("2026-12-13");
        assertThat(export.path("pauses").get(0).path("lastNight").asString()).isEqualTo("2026-12-19");
    }

    @Test
    void exportOfAPlayerWithNoDataIsEmptyAndWritesNothing() throws Exception {
        mockMvc.perform(get(DarumaAccountRoutes.EXPORT).with(asPlayer("player-nobody")))
                .andExpect(status().isOk());

        assertThat(count("players")).isZero();
    }

    @Test
    void deleteErasesDarumaRowsOnly() throws Exception {
        User user = fixtures.aUser();
        Plan plan = fixtures.aPlan(user);
        Map<String, Long> publicBefore = publicRowCounts();
        long id = player(PLAYER);
        fact(id, MONDAY, "fiz", Instant.now(), "America/Sao_Paulo");
        fact(id, MONDAY.plusDays(1), "falhei", Instant.now(), "America/Sao_Paulo");
        pause(id, MONDAY.plusDays(20), MONDAY.plusDays(26));
        long other = player("player-other");
        fact(other, MONDAY, "fiz", Instant.now(), "America/Sao_Paulo");

        erase(PLAYER, Map.of("confirmation", "APAGAR")).andExpect(status().isNoContent());

        assertThat(count("night_facts WHERE player_id = " + id)).isZero();
        assertThat(count("pauses WHERE player_id = " + id)).isZero();
        assertThat(count("players WHERE id = " + id)).isZero();
        // Another player keeps everything, and so does findraco: its account, its plan, every public row.
        assertThat(count("players WHERE id = " + other)).isOne();
        assertThat(count("night_facts WHERE player_id = " + other)).isOne();
        assertThat(publicRowCounts()).isEqualTo(publicBefore);
        assertThat(findracoJdbc.queryForObject("SELECT count(*) FROM users WHERE id = ?", Long.class, user.getId()))
                .isOne();
        assertThat(findracoJdbc.queryForObject("SELECT count(*) FROM plans WHERE id = ?", Long.class, plan.getId()))
                .isOne();
    }

    @Test
    void aWrongConfirmationIs422AndDeletesNothing() throws Exception {
        long id = player(PLAYER);
        fact(id, MONDAY, "fiz", Instant.now(), "America/Sao_Paulo");
        pause(id, MONDAY.plusDays(20), MONDAY.plusDays(26));

        for (String confirmation : List.of("apagar", "APAGAR ", "SIM", "")) {
            erase(PLAYER, Map.of("confirmation", confirmation))
                    .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "delete-not-confirmed"));
        }
        erase(PLAYER, new LinkedHashMap<>()).andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));

        assertThat(count("players")).isOne();
        assertThat(count("night_facts")).isOne();
        assertThat(count("pauses")).isOne();
    }

    @Test
    void exportAfterDeleteIsEmpty() throws Exception {
        long id = player(PLAYER);
        fact(id, MONDAY, "fiz", Instant.now(), "America/Sao_Paulo");
        erase(PLAYER, Map.of("confirmation", "APAGAR")).andExpect(status().isNoContent());

        JsonNode export = objectMapper.readTree(
                mockMvc.perform(get(DarumaAccountRoutes.EXPORT).with(asPlayer(PLAYER)))
                        .andReturn()
                        .getResponse()
                        .getContentAsString());

        assertThat(export.path("facts")).isEmpty();
        assertThat(export.path("pauses")).isEmpty();
    }

    private Map<String, Long> publicRowCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String table : findracoJdbc.queryForList(
                "SELECT table_name FROM information_schema.tables "
                        + "WHERE table_schema = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name",
                String.class)) {
            counts.put(table, findracoJdbc.queryForObject("SELECT count(*) FROM \"" + table + "\"", Long.class));
        }
        return counts;
    }
}
