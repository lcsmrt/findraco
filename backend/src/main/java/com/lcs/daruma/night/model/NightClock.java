package com.lcs.daruma.night.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;

/**
 * Time rules of the nightly ritual, over an instant and the zone the night is judged in (the request's zone, or the
 * one stored on a fact). A night is named by the calendar date it starts: the night of the 2nd begins at 20:00 on
 * the 2nd and is still that night at 02:00 on the 3rd. Pure: the caller reads the instant from its injected clock.
 */
public record NightClock(Instant now, ZoneId zone) {

    private static final LocalTime NIGHT_STARTS = LocalTime.of(20, 0);
    private static final LocalTime FOLGA_CUTOFF = LocalTime.of(23, 30);
    private static final LocalTime DEADLINE_TIME = LocalTime.of(23, 59);
    private static final Duration DAY_ROLLOVER = Duration.ofHours(4);

    /** The most recent night that already started. */
    public LocalDate currentNight() {
        ZonedDateTime local = now.atZone(zone);
        return local.toLocalTime().isBefore(NIGHT_STARTS) ? local.toLocalDate().minusDays(1) : local.toLocalDate();
    }

    /** The game's "today": the local date four hours ago, so a night's small hours still belong to its own day. */
    public LocalDate gameToday() {
        return now.minus(DAY_ROLLOVER).atZone(zone).toLocalDate();
    }

    public boolean hasStarted(LocalDate night) {
        return !now.isBefore(at(night, NIGHT_STARTS).toInstant());
    }

    /** A folga is marked until 23:30 of its night, and for a future night any time before that. */
    public boolean folgaOpen(LocalDate night) {
        return !now.isAfter(at(night, FOLGA_CUTOFF).toInstant());
    }

    /** The first day of the ISO week (Monday to Sunday) the night belongs to; it identifies the week. */
    public static LocalDate weekOf(LocalDate night) {
        return night.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** When the night's week closes: 23:59 of the Monday after that week's Sunday. */
    public ZonedDateTime recordDeadline(LocalDate night) {
        LocalDate mondayAfter = weekOf(night).plusWeeks(1);
        return at(mondayAfter, DEADLINE_TIME);
    }

    /** A fiz or falhei is accepted from the night's start until its week closes; a correction follows the same window. */
    public boolean recordOpen(LocalDate night) {
        return hasStarted(night) && !weekClosed(night);
    }

    /** The week stays open through the whole minute 23:59 of that Monday and closes when Tuesday begins. */
    public boolean weekClosed(LocalDate night) {
        Instant closesAt = recordDeadline(night)
                .toLocalDate()
                .plusDays(1)
                .atStartOfDay(zone)
                .toInstant();
        return !now.isBefore(closesAt);
    }

    private ZonedDateTime at(LocalDate date, LocalTime time) {
        return ZonedDateTime.of(date, time, zone);
    }
}
