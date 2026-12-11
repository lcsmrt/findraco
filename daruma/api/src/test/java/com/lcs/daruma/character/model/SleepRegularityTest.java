package com.lcs.daruma.character.model;

import static com.lcs.daruma.character.model.NightFixtures.instant;
import static com.lcs.daruma.character.model.NightFixtures.night;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SleepRegularityTest {

    private static final Rules.Sleep RULES = Rules.CURRENT.sleep();

    private static Map<LocalDate, SleepNight> byDate(SleepNight... nights) {
        Map<LocalDate, SleepNight> map = new LinkedHashMap<>();
        for (SleepNight night : nights) {
            map.put(night.night(), night);
        }
        return map;
    }

    /** Six identical nights of 23:00-07:00, the third moved later by {@code shiftMinutes}. */
    private static Map<LocalDate, SleepNight> sixNightsWithOneShifted(int shiftMinutes) {
        SleepNight[] nights = new SleepNight[6];
        for (int i = 0; i < 6; i++) {
            String date = LocalDate.parse("2026-12-01").plusDays(i).toString();
            nights[i] = night(date, "23:00", "07:00");
        }
        SleepNight base = nights[2];
        nights[2] = new SleepNight(
                base.night(),
                base.sleptAt().plusSeconds(shiftMinutes * 60L),
                base.wokeAt().plusSeconds(shiftMinutes * 60L),
                3,
                base.zone(),
                base.firstRecorded());
        return byDate(nights);
    }

    @Test
    void identicalNightsGiveOneHundred() {
        Map<LocalDate, SleepNight> nights = byDate(
                night("2026-12-01", "23:00", "07:00"),
                night("2026-12-02", "23:00", "07:00"),
                night("2026-12-03", "23:00", "07:00"),
                night("2026-12-04", "23:00", "07:00"));

        Regularity regularity =
                SleepRegularity.of(nights, LocalDate.parse("2026-12-04"), RULES).orElseThrow();

        assertThat(regularity.pairs()).isEqualTo(3);
        assertThat(regularity.sri()).isEqualTo(100.0);
        assertThat(regularity.reaches(86)).isTrue();
    }

    @Test
    void sriMatchesTheFormulaOnAKnownFixture() {
        // Two pairs of 2 x 126 min mismatch each side: same = 7200 - 4 * 126 = 6696 of 7200 -> -100 + 200 * 0.93
        Regularity regularity = SleepRegularity.of(sixNightsWithOneShifted(126), LocalDate.parse("2026-12-06"), RULES)
                .orElseThrow();

        assertThat(regularity.pairs()).isEqualTo(5);
        assertThat(regularity.sameMinutes()).isEqualTo(6696);
        assertThat(regularity.sri()).isCloseTo(86.0, within(1e-9));
    }

    @Test
    void pointAtEightySixAndNotAtEightyFiveNine() {
        Regularity atBar = SleepRegularity.of(sixNightsWithOneShifted(126), LocalDate.parse("2026-12-06"), RULES)
                .orElseThrow();
        Regularity below = SleepRegularity.of(sixNightsWithOneShifted(127), LocalDate.parse("2026-12-06"), RULES)
                .orElseThrow();

        assertThat(atBar.reaches(86)).isTrue();
        assertThat(below.sri()).isCloseTo(85.9, within(0.05));
        assertThat(below.reaches(86)).isFalse();
    }

    /** Seven nights alternating 04:00-15:00 and 04:00-12:00 of the next morning, from the night of 2026-12-01. */
    private static Map<LocalDate, SleepNight> alternatingPastNoon() {
        SleepNight[] nights = new SleepNight[7];
        for (int i = 0; i < 7; i++) {
            LocalDate date = LocalDate.parse("2026-12-01").plusDays(i);
            nights[i] = night(date.toString(), "04:00", i % 2 == 0 ? "15:00" : "12:00");
        }
        return byDate(nights);
    }

    @Test
    void aSleepRunningPastNoonCountsInTheNextDay() {
        // Each night starts at 04:00 the next morning. Even nights run on to 15:00, so for every pair the three hours
        // after noon are asleep in one day and awake in the other: 180 of 1440 minutes differ, 1260 are alike.
        // 6 pairs x 1260 = 7560 of 8640 -> -100 + 200 * 0.875 = 75: no point (the clipped reading gave 100).
        Regularity regularity = SleepRegularity.of(alternatingPastNoon(), LocalDate.parse("2026-12-07"), RULES)
                .orElseThrow();

        assertThat(regularity.pairs()).isEqualTo(6);
        assertThat(regularity.sameMinutes()).isEqualTo(7560);
        assertThat(regularity.sri()).isCloseTo(75.0, within(1e-9));
        assertThat(regularity.reaches(86)).isFalse();
        assertThat(SleepRegularity.ofMinuteGrid(alternatingPastNoon(), LocalDate.parse("2026-12-07"), RULES))
                .contains(regularity);
    }

    @Test
    void twoPairsGiveNoIndexAndNoPoint() {
        Map<LocalDate, SleepNight> nights = byDate(
                night("2026-12-01", "23:00", "07:00"),
                night("2026-12-02", "23:00", "07:00"),
                night("2026-12-03", "23:00", "07:00"));

        assertThat(SleepRegularity.of(nights, LocalDate.parse("2026-12-03"), RULES))
                .isEmpty();
        NightScore score = NightScoring.scoreAll(nights.values(), Rules.CURRENT).get(LocalDate.parse("2026-12-03"));
        assertThat(score.regularity()).isEmpty();
        assertThat(score.regularityPoint()).isFalse();
    }

    @Test
    void nightsWithGapsFormNoPairsAcrossTheGap() {
        Map<LocalDate, SleepNight> nights = byDate(
                night("2026-12-01", "23:00", "07:00"),
                night("2026-12-02", "23:00", "07:00"),
                night("2026-12-04", "23:00", "07:00"),
                night("2026-12-05", "23:00", "07:00"));

        assertThat(SleepRegularity.of(nights, LocalDate.parse("2026-12-05"), RULES))
                .isEmpty();
    }

    @Test
    void intervalOverlapEqualsTheMinuteGridOnEveryFixture() {
        Map<LocalDate, SleepNight> clipped = byDate(
                night("2026-12-01", "20:00", "12:00"), // 16 h, ends exactly at the day's noon
                night("2026-12-02", "13:00", "21:00"), // a daytime sleep
                night("2026-12-03", "23:17", "06:41"),
                night("2026-12-04", "02:00", "09:30"), // before noon: the night of the 4th, slept on the 5th
                night("2026-12-05", "22:05", "06:55"),
                night("2026-12-06", "23:59", "00:30"));
        for (Map<LocalDate, SleepNight> fixture : java.util.List.of(
                clipped,
                alternatingPastNoon(),
                sixNightsWithOneShifted(126),
                sixNightsWithOneShifted(127),
                sixNightsWithOneShifted(300))) {
            for (LocalDate night : fixture.keySet()) {
                assertThat(SleepRegularity.of(fixture, night, RULES))
                        .isEqualTo(SleepRegularity.ofMinuteGrid(fixture, night, RULES));
            }
        }
    }

    @Test
    void aShiftedNightWithEarlierSleepKeepsTheGridEqual() {
        SleepNight a = night("2026-12-01", "23:00", "07:00");
        SleepNight b = new SleepNight(
                LocalDate.parse("2026-12-02"),
                instant(LocalDateTime.parse("2026-12-02T21:30"), NightFixtures.ZONE),
                instant(LocalDateTime.parse("2026-12-03T05:30"), NightFixtures.ZONE),
                3,
                NightFixtures.ZONE,
                LocalDateTime.parse("2026-12-03T12:00"));
        Optional<Regularity> overlap = SleepRegularity.of(
                byDate(a, b, night("2026-12-03", "23:00", "07:00"), night("2026-12-04", "23:00", "07:00")),
                LocalDate.parse("2026-12-04"),
                RULES);
        Optional<Regularity> grid = SleepRegularity.ofMinuteGrid(
                byDate(a, b, night("2026-12-03", "23:00", "07:00"), night("2026-12-04", "23:00", "07:00")),
                LocalDate.parse("2026-12-04"),
                RULES);

        assertThat(overlap).isEqualTo(grid);
        assertThat(overlap.orElseThrow().sri()).isLessThan(100.0);
    }
}
