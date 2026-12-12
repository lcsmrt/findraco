package com.lcs.daruma.night.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

class NightClockTest {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    /** The clock at a local wall time in Sao Paulo, read through a fixed {@link Clock} as the services do. */
    private static NightClock at(String localDateTime) {
        return at(localDateTime, SAO_PAULO);
    }

    private static NightClock at(String localDateTime, ZoneId zone) {
        Instant instant = LocalDateTime.parse(localDateTime).atZone(zone).toInstant();
        return new NightClock(Clock.fixed(instant, ZoneId.of("UTC")).instant(), zone);
    }

    private static LocalDate day(String date) {
        return LocalDate.parse(date);
    }

    @Test
    void nightWithoutDateIsTheLatestStarted() {
        assertThat(at("2026-12-02T19:59").currentNight()).isEqualTo(day("2026-12-01"));
        assertThat(at("2026-12-02T20:00").currentNight()).isEqualTo(day("2026-12-02"));
        assertThat(at("2026-12-02T23:59").currentNight()).isEqualTo(day("2026-12-02"));
        assertThat(at("2026-12-03T02:00").currentNight()).isEqualTo(day("2026-12-02"));
        assertThat(at("2026-12-03T03:59").currentNight()).isEqualTo(day("2026-12-02"));
        assertThat(at("2026-12-03T04:00").currentNight()).isEqualTo(day("2026-12-02"));
        assertThat(at("2026-12-03T12:00").currentNight()).isEqualTo(day("2026-12-02"));
    }

    @Test
    void aNightHasStartedFromTwentyHoursOfItsOwnDay() {
        assertThat(at("2026-12-02T19:59").hasStarted(day("2026-12-02"))).isFalse();
        assertThat(at("2026-12-02T20:00").hasStarted(day("2026-12-02"))).isTrue();
        assertThat(at("2026-12-03T02:00").hasStarted(day("2026-12-02"))).isTrue();
        assertThat(at("2026-12-02T23:00").hasStarted(day("2026-12-03"))).isFalse();
        assertThat(at("2026-12-02T23:00").hasStarted(day("2026-12-09"))).isFalse();
    }

    @Test
    void folgaIsOpenUntilTwentyThreeThirtyOfItsNightAndAheadOfTime() {
        assertThat(at("2026-12-02T23:30").folgaOpen(day("2026-12-02"))).isTrue();
        assertThat(at("2026-12-02T23:31").folgaOpen(day("2026-12-02"))).isFalse();
        assertThat(at("2026-12-03T02:00").folgaOpen(day("2026-12-02"))).isFalse();
        assertThat(at("2026-12-02T19:59").folgaOpen(day("2026-12-02"))).isTrue();
        assertThat(at("2026-12-02T10:00").folgaOpen(day("2026-12-09"))).isTrue();
    }

    @Test
    void aNightCanBeRecordedUntilItsWeekClosesOnTheFollowingSunday() {
        LocalDate fridayNight = day("2026-12-11");
        LocalDate saturdayNight = day("2026-12-12");

        assertThat(at("2026-12-11T19:59").recordOpen(fridayNight)).isFalse();
        assertThat(at("2026-12-11T20:00").recordOpen(fridayNight)).isTrue();
        assertThat(at("2026-12-13T23:59").recordOpen(fridayNight)).isTrue();
        assertThat(at("2026-12-13T23:59").recordOpen(saturdayNight)).isTrue();
        assertThat(at("2026-12-14T00:00").recordOpen(fridayNight)).isFalse();
        assertThat(at("2026-12-14T00:00").recordOpen(saturdayNight)).isFalse();
    }

    @Test
    void theDeadlineIsTwentyThreeFiftyNineOfTheSundayAfterTheWeekSaturday() {
        ZonedDateTime deadline = at("2026-12-11T21:00").recordDeadline(day("2026-12-11"));

        assertThat(deadline).isEqualTo(ZonedDateTime.of(2026, 12, 13, 23, 59, 0, 0, SAO_PAULO));
        assertThat(at("2026-12-11T21:00").recordDeadline(day("2026-12-12"))).isEqualTo(deadline);
        assertThat(at("2026-12-11T21:00").recordDeadline(day("2026-12-13")))
                .isEqualTo(ZonedDateTime.of(2026, 12, 20, 23, 59, 0, 0, SAO_PAULO));
    }

    @Test
    void aWeekIsClosedOnceItsDeadlineHasPassed() {
        assertThat(at("2026-12-13T23:59").weekClosed(day("2026-12-11"))).isFalse();
        assertThat(at("2026-12-14T00:00").weekClosed(day("2026-12-11"))).isTrue();
        assertThat(at("2026-12-14T00:00").weekClosed(day("2026-12-13"))).isFalse();
    }

    @Test
    void theLastMinuteOfTheDeadlineStillCountsAndMondayBeginsClosed() {
        LocalDate fridayNight = day("2026-12-11");
        Instant sundayAt2359And30 =
                ZonedDateTime.of(2026, 12, 13, 23, 59, 30, 0, SAO_PAULO).toInstant();
        Instant sundayAt2359And59 = ZonedDateTime.of(2026, 12, 13, 23, 59, 59, 999_000_000, SAO_PAULO)
                .toInstant();
        Instant mondayAtMidnight =
                ZonedDateTime.of(2026, 12, 14, 0, 0, 0, 0, SAO_PAULO).toInstant();

        assertThat(new NightClock(sundayAt2359And30, SAO_PAULO).weekClosed(fridayNight))
                .isFalse();
        assertThat(new NightClock(sundayAt2359And30, SAO_PAULO).recordOpen(fridayNight))
                .isTrue();
        assertThat(new NightClock(sundayAt2359And59, SAO_PAULO).recordOpen(fridayNight))
                .isTrue();
        assertThat(new NightClock(mondayAtMidnight, SAO_PAULO).weekClosed(fridayNight))
                .isTrue();
        assertThat(new NightClock(mondayAtMidnight, SAO_PAULO).recordOpen(fridayNight))
                .isFalse();
    }

    @Test
    void weekRunsSundayThroughSaturdayByNightDate() {
        assertThat(NightClock.weekOf(day("2026-12-06"))).isEqualTo(day("2026-12-06"));
        assertThat(NightClock.weekOf(day("2026-12-12"))).isEqualTo(day("2026-12-06"));
        assertThat(NightClock.weekOf(day("2026-12-13"))).isEqualTo(day("2026-12-13"));
    }

    @Test
    void gameTodayRollsOverAtFourInTheMorning() {
        assertThat(at("2026-12-13T03:59").gameToday()).isEqualTo(day("2026-12-12"));
        assertThat(at("2026-12-13T04:00").gameToday()).isEqualTo(day("2026-12-13"));
        assertThat(NightClock.weekOf(at("2026-12-13T03:59").gameToday())).isEqualTo(day("2026-12-06"));
        assertThat(NightClock.weekOf(at("2026-12-13T04:00").gameToday())).isEqualTo(day("2026-12-13"));
    }

    @Test
    void theZoneDecidesWhichNightItIs() {
        Instant instant =
                LocalDateTime.parse("2026-12-02T19:00").atZone(SAO_PAULO).toInstant();
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");

        assertThat(new NightClock(instant, SAO_PAULO).hasStarted(day("2026-12-02")))
                .isFalse();
        assertThat(new NightClock(instant, tokyo).hasStarted(day("2026-12-02"))).isTrue();
        assertThat(new NightClock(instant, tokyo).currentNight()).isEqualTo(day("2026-12-02"));
    }
}
