package com.lcs.daruma.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Ten years of records: the screens that read everything still answer within the budget, on every read. */
class CharacterPerformanceIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-ten-years";
    private static final int NIGHTS = 3_650;
    private static final int SESSIONS = 1_500;
    private static final int SETS_PER_SESSION = 8;
    private static final int READINGS = 2_500;
    private static final int CALLS = 50;
    private static final long BUDGET_MS = 300;

    private static final String FACT_COLUMNS =
            "player_id, entry_key, recorded_at, time_zone, schema_version, rules_version, source";

    private void seed(long player) {
        darumaJdbc
                .sql("INSERT INTO player_profile (player_id, birth_date, sex, companion, updated_at) "
                        + "VALUES (:player, date '1990-05-03', 'M', 'cat', now())")
                .param("player", player)
                .update();
        darumaJdbc
                .sql("INSERT INTO sleep_facts (" + FACT_COLUMNS + ", night, slept_at, woke_at, wake_feeling) "
                        + "SELECT :player, d::text, now(), 'America/Sao_Paulo', 1, 3, 'mcp', d, "
                        + "(d + time '23:00') AT TIME ZONE 'America/Sao_Paulo', "
                        + "(d + 1 + time '06:30') AT TIME ZONE 'America/Sao_Paulo', 3 "
                        + "FROM (SELECT (current_date - g)::date AS d FROM generate_series(3, :nights + 2) g) days")
                .param("player", player)
                .param("nights", NIGHTS)
                .update();
        darumaJdbc
                .sql("INSERT INTO checkin_facts (" + FACT_COLUMNS + ", day, sleep_quality, stress, fatigue, soreness) "
                        + "SELECT :player, d::text, now(), 'America/Sao_Paulo', 1, 3, 'mcp', d, "
                        + "1 + g % 7, 1 + (g * 3) % 7, 1 + (g * 5) % 7, 1 + (g * 2) % 7 "
                        + "FROM (SELECT g, (current_date - g)::date AS d FROM generate_series(3, :nights + 2) g) days")
                .param("player", player)
                .param("nights", NIGHTS)
                .update();
        long gym = darumaJdbc
                .sql("INSERT INTO gyms (player_id, name, created_at) VALUES (:player, 'Bulk', now()) RETURNING id")
                .param("player", player)
                .query(Long.class)
                .single();
        darumaJdbc
                .sql("INSERT INTO workout_sessions (" + FACT_COLUMNS + ", day, gym_id, minutes, effort) "
                        + "SELECT :player, 's-' || g, now(), 'America/Sao_Paulo', 1, 3, 'mcp', "
                        + "(current_date - 3 - g * 2)::date, :gym, 30 + g % 60, 4 + g % 6 "
                        + "FROM generate_series(1, :sessions) g")
                .param("player", player)
                .param("gym", gym)
                .param("sessions", SESSIONS)
                .update();
        darumaJdbc
                .sql("INSERT INTO machines (gym_id, exercise, name, base_kg, created_at) "
                        + "SELECT :gym, e, e, 20, now() FROM unnest(ARRAY['AGACHAMENTO_LIVRE', 'SUPINO_RETO_BARRA', "
                        + "'LEVANTAMENTO_TERRA', 'DESENVOLVIMENTO_BARRA', 'REMADA_BAIXA', 'LEG_PRESS', "
                        + "'PUXADA_FRONTAL', 'ROSCA_DIRETA']) AS e")
                .param("gym", gym)
                .update();
        darumaJdbc
                .sql("INSERT INTO workout_sets (session_id, position, exercise, machine_id, base_kg, added_kg, sets, "
                        + "reps) SELECT s.id, p.position, p.exercise, m.id, 20, 20 + s.id % 60, 3, 5 + s.id % 8 "
                        + "FROM workout_sessions s CROSS JOIN (VALUES "
                        + "(0, 'AGACHAMENTO_LIVRE'), (1, 'SUPINO_RETO_BARRA'), (2, 'LEVANTAMENTO_TERRA'), "
                        + "(3, 'DESENVOLVIMENTO_BARRA'), (4, 'REMADA_BAIXA'), (5, 'LEG_PRESS'), "
                        + "(6, 'PUXADA_FRONTAL'), (7, 'ROSCA_DIRETA')) AS p(position, exercise) "
                        + "JOIN machines m ON m.gym_id = s.gym_id AND m.exercise = p.exercise "
                        + "WHERE s.player_id = :player")
                .param("player", player)
                .update();
        long book = darumaJdbc
                .sql("INSERT INTO books (player_id, title, author, total_pages, area, genre, created_at) "
                        + "VALUES (:player, 'Livro', 'Autor', 5000, 'FILOSOFIA', 'Ensaio', now()) RETURNING id")
                .param("player", player)
                .query(Long.class)
                .single();
        darumaJdbc
                .sql("INSERT INTO reading_facts (" + FACT_COLUMNS + ", day, book_id, pages) "
                        + "SELECT :player, 'r-' || g, now(), 'America/Sao_Paulo', 1, 3, 'mcp', "
                        + "(current_date - 3 - g)::date, :book, 1 + g % 40 FROM generate_series(1, :readings) g")
                .param("player", player)
                .param("book", book)
                .param("readings", READINGS)
                .update();
        darumaJdbc
                .sql("INSERT INTO bodyweight_facts (" + FACT_COLUMNS + ", day, kg) "
                        + "SELECT :player, d::text, now(), 'America/Sao_Paulo', 1, 3, 'mcp', d, 80 "
                        + "FROM (SELECT (current_date - g * 30)::date AS d FROM generate_series(3, 120) g) days")
                .param("player", player)
                .update();
        darumaJdbc
                .sql("INSERT INTO vo2max_facts (" + FACT_COLUMNS + ", day, value, source_kind) "
                        + "SELECT :player, d::text, now(), 'America/Sao_Paulo', 1, 3, 'mcp', d, 44, 'lab' "
                        + "FROM (SELECT (current_date - g * 90)::date AS d FROM generate_series(1, 40) g) days")
                .param("player", player)
                .update();
    }

    @Test
    void tenYearsAnswerUnder300msAtP95() throws Exception {
        seed(player(PLAYER));
        // A database that holds ten years has had its statistics gathered; do not time the planner's cold start.
        darumaJdbc.sql("ANALYZE").update();
        assertThat(count("sleep_facts")).isEqualTo(NIGHTS);
        assertThat(count("checkin_facts")).isEqualTo(NIGHTS);
        assertThat(count("workout_sessions")).isEqualTo(SESSIONS);
        assertThat(count("workout_sets")).isEqualTo((long) SESSIONS * SETS_PER_SESSION);
        assertThat(count("reading_facts")).isEqualTo(READINGS);

        for (String route : List.of(CharacterRoutes.HOME, CharacterRoutes.SHEET)) {
            // The first calls warm the JVM and the pool; the guard is about the steady state.
            for (int warmUp = 0; warmUp < 5; warmUp++) {
                call(route);
            }
            List<Long> durations = new ArrayList<>();
            for (int call = 0; call < CALLS; call++) {
                durations.add(call(route));
            }
            Collections.sort(durations);
            long p95 = durations.get((int) Math.ceil(CALLS * 0.95) - 1);

            assertThat(p95).as("p95 of %d calls to %s, in ms", CALLS, route).isLessThan(BUDGET_MS);
        }
    }

    private long call(String route) throws Exception {
        long start = System.nanoTime();
        mockMvc.perform(get(route).with(asPlayer(PLAYER))).andExpect(status().isOk());
        return (System.nanoTime() - start) / 1_000_000;
    }
}
