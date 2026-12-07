package com.lcs.daruma.sleep.model;

import com.lcs.daruma.sleep.exception.SleepExceptions;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.jspecify.annotations.Nullable;

/**
 * Turns the two times of day a player says into the night they belong to. A night is named by the date it starts: a
 * sleep time from 12:00 on belongs to that date's night, one before 12:00 to the previous date's. The wake time is the
 * first occurrence after the sleep time. Without a night, the latest pair whose wake time has passed is taken.
 */
public final class SleepTimes {

    private static final LocalTime NOON = LocalTime.NOON;
    private static final Duration MIN = Duration.ofMinutes(30);
    private static final Duration MAX = Duration.ofHours(16);

    private SleepTimes() {}

    /** The night, and when it began and ended, in the zone it is judged in. */
    public record Resolved(LocalDate night, ZonedDateTime sleptAt, ZonedDateTime wokeAt) {}

    public static Resolved resolve(
            @Nullable LocalDate night, LocalTime slept, LocalTime woke, Instant now, ZoneId zone) {
        ZonedDateTime sleptAt;
        ZonedDateTime wokeAt;
        LocalDate resolvedNight;
        if (night != null) {
            resolvedNight = night;
            sleptAt = ZonedDateTime.of(slept.isBefore(NOON) ? night.plusDays(1) : night, slept, zone);
            ZonedDateTime sameDay = ZonedDateTime.of(sleptAt.toLocalDate(), woke, zone);
            wokeAt = sameDay.toInstant().isAfter(sleptAt.toInstant()) ? sameDay : sameDay.plusDays(1);
        } else {
            ZonedDateTime today = ZonedDateTime.of(now.atZone(zone).toLocalDate(), woke, zone);
            wokeAt = today.toInstant().isAfter(now) ? today.minusDays(1) : today;
            ZonedDateTime sameDay = ZonedDateTime.of(wokeAt.toLocalDate(), slept, zone);
            sleptAt = sameDay.toInstant().isBefore(wokeAt.toInstant()) ? sameDay : sameDay.minusDays(1);
            resolvedNight = slept.isBefore(NOON) ? sleptAt.toLocalDate().minusDays(1) : sleptAt.toLocalDate();
        }
        if (wokeAt.toInstant().isAfter(now)) {
            throw new SleepExceptions.NightNotFinishedException();
        }
        Duration duration = Duration.between(sleptAt, wokeAt);
        if (duration.compareTo(MIN) < 0 || duration.compareTo(MAX) > 0) {
            throw new SleepExceptions.InvalidSleepTimesException();
        }
        return new Resolved(resolvedNight, sleptAt, wokeAt);
    }
}
