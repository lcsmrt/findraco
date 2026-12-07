package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The Sleep Regularity Index of a night over the 7 nights ending at it. Each night owns the noon-to-noon day it sleeps
 * in; a pair is two consecutive recorded nights, compared minute by minute at the same offset into their days, with
 * the asleep state read off the continuous timeline (a sleep running past noon is asleep in the next day's first
 * minutes too). Only pairs count, so an unrecorded night adds nothing (neutral), and fewer than three pairs give no
 * index.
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
            LocalDate first = night.minusDays(back);
            LocalDate second = night.minusDays(back - 1L);
            if (!nights.containsKey(first) || !nights.containsKey(second)) {
                continue;
            }
            pairs++;
            same += grid ? sameOnGrid(nights, first, second) : sameByOverlap(nights, first, second);
        }
        if (pairs < rules.sriMinPairs()) {
            return Optional.empty();
        }
        return Optional.of(new Regularity(pairs, same, (long) pairs * DAY_MINUTES));
    }

    /**
     * The minutes asleep inside the noon-to-noon day of {@code night}, as sorted, disjoint [from, to) offsets from the
     * day's start. Sleep is read off the continuous timeline: the neighbouring nights are consulted too, so a sleep
     * that runs past noon counts in the day it ends in, not only in the day it began.
     */
    private static List<int[]> asleepIn(Map<LocalDate, SleepNight> nights, LocalDate night) {
        SleepNight owner = nights.get(night);
        long dayStart = dayStartMinute(owner);
        List<int[]> spans = new ArrayList<>();
        for (int offset = -1; offset <= 1; offset++) {
            SleepNight other = nights.get(night.plusDays(offset));
            if (other == null) {
                continue;
            }
            int from = Math.clamp(epochMinute(other.sleptAt()) - dayStart, 0, DAY_MINUTES);
            int to = Math.clamp(epochMinute(other.wokeAt()) - dayStart, 0, DAY_MINUTES);
            if (to > from) {
                spans.add(new int[] {from, to});
            }
        }
        spans.sort(Comparator.comparingInt(span -> span[0]));
        List<int[]> merged = new ArrayList<>();
        for (int[] span : spans) {
            int[] last = merged.isEmpty() ? null : merged.getLast();
            if (last != null && span[0] <= last[1]) {
                last[1] = Math.max(last[1], span[1]);
            } else {
                merged.add(span);
            }
        }
        return merged;
    }

    private static int total(List<int[]> spans) {
        return spans.stream().mapToInt(span -> span[1] - span[0]).sum();
    }

    private static long dayStartMinute(SleepNight night) {
        ZonedDateTime noon = night.night().atTime(LocalTime.NOON).atZone(night.zone());
        return epochMinute(noon.toInstant());
    }

    private static long epochMinute(java.time.Instant instant) {
        return Math.floorDiv(instant.getEpochSecond(), 60);
    }

    private static long sameByOverlap(Map<LocalDate, SleepNight> nights, LocalDate first, LocalDate second) {
        List<int[]> a = asleepIn(nights, first);
        List<int[]> b = asleepIn(nights, second);
        long overlap = 0;
        for (int[] x : a) {
            for (int[] y : b) {
                overlap += Math.max(0, Math.min(x[1], y[1]) - Math.max(x[0], y[0]));
            }
        }
        return DAY_MINUTES - total(a) - total(b) + 2 * overlap;
    }

    private static long sameOnGrid(Map<LocalDate, SleepNight> nights, LocalDate first, LocalDate second) {
        List<int[]> a = asleepIn(nights, first);
        List<int[]> b = asleepIn(nights, second);
        long same = 0;
        for (int minute = 0; minute < DAY_MINUTES; minute++) {
            if (contains(a, minute) == contains(b, minute)) {
                same++;
            }
        }
        return same;
    }

    private static boolean contains(List<int[]> spans, int minute) {
        return spans.stream().anyMatch(span -> minute >= span[0] && minute < span[1]);
    }
}
