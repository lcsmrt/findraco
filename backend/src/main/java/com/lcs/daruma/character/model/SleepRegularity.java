package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Optional;

/**
 * The Sleep Regularity Index of a night over the 7 nights ending at it. Each night owns the noon-to-noon day it sleeps
 * in; a pair is two consecutive recorded nights, compared minute by minute at the same offset into their days. Only
 * pairs count, so an unrecorded night adds nothing (neutral), and fewer than three pairs give no index.
 *
 * <p>{@link #of} computes the pair by interval overlap; {@link #ofMinuteGrid} is the definition itself, minute by
 * minute, kept to prove the two equal.
 */
public final class SleepRegularity {

    private static final int DAY_MINUTES = 1440;

    private SleepRegularity() {}

    public static Optional<Regularity> of(Map<LocalDate, SleepNight> nights, LocalDate night, Rules.Sleep rules) {
        return compute(nights, night, rules, false);
    }

    public static Optional<Regularity> ofMinuteGrid(
            Map<LocalDate, SleepNight> nights, LocalDate night, Rules.Sleep rules) {
        return compute(nights, night, rules, true);
    }

    private static Optional<Regularity> compute(
            Map<LocalDate, SleepNight> nights, LocalDate night, Rules.Sleep rules, boolean grid) {
        int pairs = 0;
        long same = 0;
        for (int back = rules.sriWindowNights() - 1; back >= 1; back--) {
            SleepNight first = nights.get(night.minusDays(back));
            SleepNight second = nights.get(night.minusDays(back - 1L));
            if (first == null || second == null) {
                continue;
            }
            pairs++;
            same += grid ? sameOnGrid(first, second) : sameByOverlap(first, second);
        }
        if (pairs < rules.sriMinPairs()) {
            return Optional.empty();
        }
        return Optional.of(new Regularity(pairs, same, (long) pairs * DAY_MINUTES));
    }

    /** The asleep span of a night inside its day, in minutes from the day's start: [from, to). */
    private static int[] span(SleepNight night) {
        long dayStart = dayStartMinute(night);
        int from = Math.clamp(epochMinute(night.sleptAt()) - dayStart, 0, DAY_MINUTES);
        int to = Math.clamp(epochMinute(night.wokeAt()) - dayStart, 0, DAY_MINUTES);
        return new int[] {from, Math.max(from, to)};
    }

    private static long dayStartMinute(SleepNight night) {
        ZonedDateTime noon = night.night().atTime(LocalTime.NOON).atZone(night.zone());
        return epochMinute(noon.toInstant());
    }

    private static long epochMinute(java.time.Instant instant) {
        return Math.floorDiv(instant.getEpochSecond(), 60);
    }

    private static long sameByOverlap(SleepNight first, SleepNight second) {
        int[] a = span(first);
        int[] b = span(second);
        int overlap = Math.max(0, Math.min(a[1], b[1]) - Math.max(a[0], b[0]));
        return DAY_MINUTES - (a[1] - a[0]) - (b[1] - b[0]) + 2L * overlap;
    }

    private static long sameOnGrid(SleepNight first, SleepNight second) {
        int[] a = span(first);
        int[] b = span(second);
        long same = 0;
        for (int minute = 0; minute < DAY_MINUTES; minute++) {
            boolean asleepFirst = minute >= a[0] && minute < a[1];
            boolean asleepSecond = minute >= b[0] && minute < b[1];
            if (asleepFirst == asleepSecond) {
                same++;
            }
        }
        return same;
    }
}
