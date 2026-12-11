package com.lcs.daruma.character.model;

import static com.lcs.daruma.character.model.NightFixtures.night;
import static com.lcs.daruma.character.model.NightFixtures.nightAround;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class NightScoringTest {

    private static final Rules RULES = Rules.CURRENT;

    private static NightScore alone(SleepNight night) {
        return NightScoring.score(night, Optional.empty(), RULES);
    }

    @Test
    void durationPointFromSevenToNineHoursInclusive() {
        assertThat(alone(night("2026-12-01", "23:00", "05:59")).durationPoint()).isFalse();
        assertThat(alone(night("2026-12-01", "23:00", "06:00")).durationPoint()).isTrue();
        assertThat(alone(night("2026-12-01", "22:00", "07:00")).durationPoint()).isTrue();
        assertThat(alone(night("2026-12-01", "22:00", "07:01")).durationPoint()).isFalse();
    }

    @Test
    void sixFiftyNineAndNineOhOneMissTheDurationPoint() {
        assertThat(alone(nightAround("2026-12-01", "03:00", 419)).durationPoint())
                .isFalse();
        assertThat(alone(nightAround("2026-12-01", "03:00", 420)).durationPoint())
                .isTrue();
        assertThat(alone(nightAround("2026-12-01", "03:00", 540)).durationPoint())
                .isTrue();
        assertThat(alone(nightAround("2026-12-01", "03:00", 541)).durationPoint())
                .isFalse();
    }

    @Test
    void timingPointForAMidpointFromTwoToFourInclusive() {
        assertThat(alone(nightAround("2026-12-01", "01:59", 480)).timingPoint()).isFalse();
        assertThat(alone(nightAround("2026-12-01", "02:00", 480)).timingPoint()).isTrue();
        assertThat(alone(nightAround("2026-12-01", "04:00", 480)).timingPoint()).isTrue();
        assertThat(alone(nightAround("2026-12-01", "04:01", 480)).timingPoint()).isFalse();
    }

    @Test
    void midpointIsReadInTheZoneOfTheFact() {
        ZoneId lisbon = ZoneId.of("Europe/Lisbon");
        SleepNight night = night("2026-12-01", "23:40", "07:10", lisbon);

        assertThat(NightScoring.midpoint(night)).isEqualTo(LocalTime.of(3, 25));
        assertThat(NightScoring.duration(night).toMinutes()).isEqualTo(450);
        assertThat(alone(night).timingPoint()).isTrue();
    }

    @Test
    void goodWithTwoOrThreePointsAndNotWithOneOrZero() {
        NightScore none =
                alone(night("2026-12-01", "01:00", "04:00")); // 3 h, midpoint 02:30 after the date -> timing only
        assertThat(none.points()).isEqualTo(1);
        assertThat(none.good()).isFalse();

        NightScore zero = alone(nightAround("2026-12-01", "07:00", 240));
        assertThat(zero.points()).isZero();
        assertThat(zero.good()).isFalse();

        NightScore two = alone(night("2026-12-01", "23:00", "07:00")); // 8 h, midpoint 03:00
        assertThat(two.points()).isEqualTo(2);
        assertThat(two.good()).isTrue();
        assertThat(two.regularity()).isEmpty();
    }

    @Test
    void durationIsTheFloorOfAGoodNight() {
        // Seven constant 5 h nights centred on 03:00: timing from the first, regularity from the fourth, never
        // duration.
        List<SleepNight> nights = List.of(
                nightAround("2026-12-01", "03:00", 300),
                nightAround("2026-12-02", "03:00", 300),
                nightAround("2026-12-03", "03:00", 300),
                nightAround("2026-12-04", "03:00", 300),
                nightAround("2026-12-05", "03:00", 300),
                nightAround("2026-12-06", "03:00", 300),
                nightAround("2026-12-07", "03:00", 300));

        Map<LocalDate, NightScore> scores = NightScoring.scoreAll(nights, RULES);

        NightScore fourth = scores.get(LocalDate.parse("2026-12-04"));
        assertThat(fourth.durationPoint()).isFalse();
        assertThat(fourth.timingPoint()).isTrue();
        assertThat(fourth.regularityPoint()).isTrue();
        assertThat(fourth.points()).isEqualTo(2);
        assertThat(scores.values()).noneMatch(NightScore::good);
    }

    @Test
    void regularityAddsTheThirdPointWhenTheWindowHoldsEnoughPairs() {
        List<SleepNight> nights = List.of(
                night("2026-12-01", "23:00", "07:00"),
                night("2026-12-02", "23:00", "07:00"),
                night("2026-12-03", "23:00", "07:00"),
                night("2026-12-04", "23:00", "07:00"));

        Map<LocalDate, NightScore> scores = NightScoring.scoreAll(nights, RULES);

        assertThat(scores.get(LocalDate.parse("2026-12-04")).points()).isEqualTo(3);
        assertThat(scores.get(LocalDate.parse("2026-12-03")).points()).isEqualTo(2);
        assertThat(scores.get(LocalDate.parse("2026-12-03")).regularity()).isEmpty();
    }

    @Test
    void howYouWokeNeverChangesAPoint() {
        SleepNight fresh = night("2026-12-01", "23:00", "07:00");
        SleepNight tired =
                new SleepNight(fresh.night(), fresh.sleptAt(), fresh.wokeAt(), 1, fresh.zone(), fresh.firstRecorded());
        SleepNight great =
                new SleepNight(fresh.night(), fresh.sleptAt(), fresh.wokeAt(), 5, fresh.zone(), fresh.firstRecorded());

        assertThat(alone(tired))
                .usingRecursiveComparison()
                .ignoringFields("night")
                .isEqualTo(alone(great));
        assertThat(alone(tired).points()).isEqualTo(alone(great).points());
    }
}
