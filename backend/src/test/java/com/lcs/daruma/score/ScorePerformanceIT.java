package com.lcs.daruma.score;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.score.controller.ScoreRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Ten years of nights (3,650 facts) score in time: a regression guard for the score computed from facts on every read.
 * The production number is measured on the phone (UAT); this one runs on whatever machine runs the build.
 */
class ScorePerformanceIT extends AbstractDarumaIT {

    private static final int FACTS = 3_650;
    private static final int CALLS = 50;
    private static final long BUDGET_MS = 200;

    @Test
    void tenYearsOfFactsAnswerUnder200msAtP95() throws Exception {
        long id = player("player-ten-years");
        darumaJdbc
                .sql("INSERT INTO night_facts (player_id, habit, night, result, recorded_at, time_zone, "
                        + "schema_version, rules_version, source) "
                        + "SELECT :player, 'sleep', current_date - g, "
                        + "CASE g % 3 WHEN 0 THEN 'fiz' WHEN 1 THEN 'falhei' ELSE 'folga' END, "
                        + "now(), 'America/Sao_Paulo', 1, 1, 'pwa' FROM generate_series(1, :facts) g")
                .param("player", id)
                .param("facts", FACTS)
                .update();
        assertThat(count("night_facts")).isEqualTo(FACTS);

        // The first calls warm the JVM and the pool; the guard is about the steady state.
        for (int warmUp = 0; warmUp < 5; warmUp++) {
            call();
        }
        List<Long> durations = new ArrayList<>();
        for (int call = 0; call < CALLS; call++) {
            durations.add(call());
        }
        Collections.sort(durations);
        long p95 = durations.get((int) Math.ceil(CALLS * 0.95) - 1);

        assertThat(p95).as("p95 of %d calls, in ms", CALLS).isLessThan(BUDGET_MS);
    }

    private long call() throws Exception {
        long start = System.nanoTime();
        mockMvc.perform(get(ScoreRoutes.CHARACTER).with(asPlayer("player-ten-years")))
                .andExpect(status().isOk());
        return (System.nanoTime() - start) / 1_000_000;
    }
}
