package com.lcs.daruma.character.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/** Night fixtures at wall-clock times in Sao Paulo. */
final class NightFixtures {

    static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    private NightFixtures() {}

    /** The night of {@code night} that falls asleep at {@code slept} that evening (or after midnight) and wakes at {@code woke}. */
    static SleepNight night(String night, String slept, String woke) {
        return night(night, slept, woke, ZONE);
    }

    static SleepNight night(String night, String slept, String woke, ZoneId zone) {
        LocalDate date = LocalDate.parse(night);
        LocalTime sleptTime = LocalTime.parse(slept);
        LocalDateTime sleptAt =
                sleptTime.isBefore(LocalTime.NOON) ? date.plusDays(1).atTime(sleptTime) : date.atTime(sleptTime);
        LocalDateTime wokeAt = sleptAt.toLocalDate().atTime(LocalTime.parse(woke));
        if (!wokeAt.isAfter(sleptAt)) {
            wokeAt = wokeAt.plusDays(1);
        }
        return new SleepNight(
                date,
                instant(sleptAt, zone),
                instant(wokeAt, zone),
                3,
                zone,
                date.plusDays(1).atTime(12, 0));
    }

    /** A night of {@code minutes} that is centred on {@code midpoint} of {@code night + 1}. */
    static SleepNight nightAround(String night, String midpoint, int minutes) {
        LocalDateTime mid = LocalDate.parse(night).plusDays(1).atTime(LocalTime.parse(midpoint));
        LocalDateTime start = mid.minusMinutes(minutes / 2L).minusSeconds(minutes % 2 * 30L);
        LocalDateTime end = start.plusMinutes(minutes);
        return new SleepNight(
                LocalDate.parse(night),
                instant(start, ZONE),
                instant(end, ZONE),
                3,
                ZONE,
                LocalDate.parse(night).plusDays(1).atTime(12, 0));
    }

    static Instant instant(LocalDateTime local, ZoneId zone) {
        return local.atZone(zone).toInstant();
    }
}
