package com.lcs.daruma.score.model;

import static com.lcs.daruma.night.model.NightResult.FALHEI;
import static com.lcs.daruma.night.model.NightResult.FIZ;
import static com.lcs.daruma.night.model.NightResult.FOLGA;
import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.score.model.Score.OpenNight;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Fixed fact sets with the scores each rules version must give. Editing a rule without bumping {@link Rules#version}
 * makes the current version's expectations fail; bumping it finds no expectations and fails until they are written.
 */
class ScoreEngineGoldenTest {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    private record Golden(String now, List<NightFact> facts, Score expected) {}

    private static final ZonedDateTime FIRST_DEADLINE = ZonedDateTime.of(2026, 12, 14, 23, 59, 0, 0, SAO_PAULO);
    private static final ZonedDateTime SECOND_DEADLINE = ZonedDateTime.of(2026, 12, 21, 23, 59, 0, 0, SAO_PAULO);

    private static List<NightFact> facts(String firstNight, NightResult... results) {
        List<NightFact> facts = new ArrayList<>();
        for (int i = 0; i < results.length; i++) {
            LocalDate night = LocalDate.parse(firstNight).plusDays(i);
            facts.add(new NightFact(
                    i + 1L,
                    night,
                    results[i],
                    night.atTime(21, 0).atZone(SAO_PAULO).toInstant()));
        }
        return facts;
    }

    /** Facts on chosen nights, each recorded at 21:00 of its own night: {@code night, result} pairs. */
    private static List<NightFact> factsOn(Object... nightsAndResults) {
        List<NightFact> facts = new ArrayList<>();
        for (int i = 0; i < nightsAndResults.length; i += 2) {
            LocalDate night = LocalDate.parse((String) nightsAndResults[i]);
            facts.add(new NightFact(
                    i / 2 + 1L,
                    night,
                    (NightResult) nightsAndResults[i + 1],
                    night.atTime(21, 0).atZone(SAO_PAULO).toInstant()));
        }
        return facts;
    }

    private static Score.Week week(String start, int done, int goal, NightState... states) {
        LocalDate first = LocalDate.parse(start);
        List<Score.WeekNight> nights = new ArrayList<>();
        for (int i = 0; i < states.length; i++) {
            nights.add(new Score.WeekNight(first.plusDays(i), states[i]));
        }
        return new Score.Week(first, nights, done, goal);
    }

    private static final NightState SEM = NightState.SEM_REGISTRO;

    /** Version 2 (the pause removed, D16; nothing else changed): a closed first week with a falhei answered, then Monday of the next; an open week; a missed one. */
    private static final Map<Integer, List<Golden>> GOLDEN = Map.of(
            2,
            List.of(
                    new Golden(
                            "2026-12-15T10:00",
                            concat(
                                    facts("2026-12-07", FIZ, FIZ, FALHEI, FIZ, FIZ, FOLGA, FIZ),
                                    List.of(new NightFact(
                                            8,
                                            LocalDate.parse("2026-12-14"),
                                            FIZ,
                                            LocalDateTime.parse("2026-12-14T22:00")
                                                    .atZone(SAO_PAULO)
                                                    .toInstant()))),
                            // week one: 5 fiz (50) + return bonus (10) + weekly bonus (30), plus Monday's fiz (10)
                            new Score(
                                    100,
                                    2,
                                    50,
                                    100,
                                    85,
                                    week("2026-12-14", 1, 5, NightState.FIZ, SEM, SEM, SEM, SEM, SEM, SEM),
                                    List.of())),
                    new Golden(
                            "2026-12-14T21:00",
                            facts("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ),
                            new Score(
                                    80,
                                    2,
                                    30,
                                    100,
                                    100,
                                    week("2026-12-14", 0, 5, SEM, SEM, SEM, SEM, SEM, SEM, SEM),
                                    List.of(
                                            new OpenNight(LocalDate.parse("2026-12-12"), FIRST_DEADLINE),
                                            new OpenNight(LocalDate.parse("2026-12-13"), FIRST_DEADLINE),
                                            new OpenNight(LocalDate.parse("2026-12-14"), SECOND_DEADLINE)))),
                    new Golden(
                            "2026-12-15T09:00",
                            facts("2026-12-07", FIZ, FIZ, FIZ, FIZ, FIZ),
                            new Score(
                                    50,
                                    2,
                                    0,
                                    100,
                                    100,
                                    week("2026-12-14", 0, 5, SEM, SEM, SEM, SEM, SEM, SEM, SEM),
                                    List.of(new OpenNight(LocalDate.parse("2026-12-14"), SECOND_DEADLINE)))),
                    // The return bonus window is two nights: a fiz two nights after a falhei earns it (10 + 10)...
                    new Golden(
                            "2026-12-15T10:00",
                            factsOn("2026-12-07", FALHEI, "2026-12-09", FIZ),
                            new Score(
                                    20,
                                    1,
                                    20,
                                    50,
                                    100,
                                    week("2026-12-14", 0, 5, SEM, SEM, SEM, SEM, SEM, SEM, SEM),
                                    List.of(new OpenNight(LocalDate.parse("2026-12-14"), SECOND_DEADLINE)))),
                    // ...three nights after it does not (10 only)...
                    new Golden(
                            "2026-12-15T10:00",
                            factsOn("2026-12-07", FALHEI, "2026-12-10", FIZ),
                            new Score(
                                    10,
                                    1,
                                    10,
                                    50,
                                    100,
                                    week("2026-12-14", 0, 5, SEM, SEM, SEM, SEM, SEM, SEM, SEM),
                                    List.of(new OpenNight(LocalDate.parse("2026-12-14"), SECOND_DEADLINE)))),
                    // ...and a second return in the same week earns nothing: 10 + 10 (first return), then 10.
                    new Golden(
                            "2026-12-15T10:00",
                            factsOn("2026-12-07", FALHEI, "2026-12-08", FIZ, "2026-12-09", FALHEI, "2026-12-10", FIZ),
                            new Score(
                                    30,
                                    1,
                                    30,
                                    50,
                                    85,
                                    week("2026-12-14", 0, 5, SEM, SEM, SEM, SEM, SEM, SEM, SEM),
                                    List.of(new OpenNight(LocalDate.parse("2026-12-14"), SECOND_DEADLINE))))));

    private static List<NightFact> concat(List<NightFact> first, List<NightFact> second) {
        List<NightFact> all = new ArrayList<>(first);
        all.addAll(second);
        return all;
    }

    private static Score score(Golden golden, Rules rules) {
        ZonedDateTime at = LocalDateTime.parse(golden.now()).atZone(SAO_PAULO);
        NightClock clock = new NightClock(at.toInstant(), SAO_PAULO);
        return ScoreEngine.score(new ScoreInput(golden.facts(), clock.currentNight(), clock.gameToday(), at, 1), rules);
    }

    @Test
    void newRulesVersionRecomputesFromFacts() {
        List<Golden> expectations = GOLDEN.get(Rules.CURRENT.version());
        assertThat(expectations)
                .as("a new rules version needs its own golden expectations")
                .isNotNull();
        for (Golden golden : expectations) {
            assertThat(score(golden, Rules.CURRENT))
                    .as("rules version %d at %s", Rules.CURRENT.version(), golden.now())
                    .isEqualTo(golden.expected());
        }

        Rules richer = new Rules(
                Rules.CURRENT.version() + 1,
                20,
                Rules.CURRENT.returnBonus(),
                Rules.CURRENT.returnWindowNights(),
                Rules.CURRENT.weeklyBonus(),
                Rules.CURRENT.weeklyGoal(),
                Rules.CURRENT.hpPerFailure(),
                Rules.CURRENT.hpWindowNights(),
                Rules.CURRENT.levelCostStep());
        Golden first = expectations.getFirst();
        assertThat(score(first, richer).xp())
                .as("the same facts under another version and 20 XP per fiz")
                .isEqualTo(6 * 20 + 10 + 30)
                .isNotEqualTo(first.expected().xp());
    }
}
