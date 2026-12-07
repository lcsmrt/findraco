package com.lcs.daruma.character.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.TreeMap;

/**
 * Scores a night on three points: duration (7 h to 9 h inclusive), timing (midpoint of the sleep from 02:00 to 04:00
 * inclusive, in the zone the fact was recorded in) and regularity (SRI of the 7-night window at 86 or more, only with
 * enough data). A night is good with the duration point and at least two points in all: duration is the floor
 * (7 h is the AASM/SRS minimum for adults), so a regular, well-timed short night is never a good one. "Como acordou"
 * never enters: it is insight only.
 */
public final class NightScoring {

    private NightScoring() {}

    public static Duration duration(SleepNight night) {
        return Duration.between(night.sleptAt(), night.wokeAt());
    }

    /** The time of day, in the fact's zone, halfway between falling asleep and waking. */
    public static LocalTime midpoint(SleepNight night) {
        Duration half = duration(night).dividedBy(2);
        return night.sleptAt().plus(half).atZone(night.zone()).toLocalTime();
    }

    public static NightScore score(SleepNight night, Optional<Regularity> regularity, Rules rules) {
        Rules.Sleep sleep = rules.sleep();
        Duration duration = duration(night);
        LocalTime midpoint = midpoint(night);
        boolean durationPoint = duration.compareTo(Duration.ofMinutes(sleep.durationFromMinutes())) >= 0
                && duration.compareTo(Duration.ofMinutes(sleep.durationToMinutes())) <= 0;
        boolean timingPoint = !midpoint.isBefore(sleep.timingFrom()) && !midpoint.isAfter(sleep.timingTo());
        boolean regularityPoint =
                regularity.map(r -> r.reaches(sleep.sriThreshold())).orElse(false);
        int points = (durationPoint ? 1 : 0) + (timingPoint ? 1 : 0) + (regularityPoint ? 1 : 0);
        return new NightScore(
                night,
                duration.toMinutes(),
                midpoint,
                durationPoint,
                timingPoint,
                regularity,
                regularityPoint,
                points,
                durationPoint && points >= sleep.goodPoints());
    }

    /** Scores every effective night, each against the 7 nights ending at it. */
    public static Map<LocalDate, NightScore> scoreAll(Collection<SleepNight> nights, Rules rules) {
        Map<LocalDate, SleepNight> byNight = new HashMap<>();
        nights.forEach(night -> byNight.put(night.night(), night));
        Map<LocalDate, NightScore> scores = new TreeMap<>();
        byNight.forEach((date, night) ->
                scores.put(date, score(night, SleepRegularity.of(byNight, date, rules.sleep()), rules)));
        return scores;
    }

    /**
     * Signed minutes between when the night ended and the wake time set for that weekday (positive: later than the
     * target); empty when the weekday has none. The weekday and the target in force are those of the wake day.
     */
    public static OptionalInt wakeDrift(SleepNight night, SettingsHistory settings) {
        ZonedDateTime woke = night.wokeAt().atZone(night.zone());
        LocalTime target = settings.inForce(woke.toLocalDate()).wake().get(woke.getDayOfWeek());
        if (target == null) {
            return OptionalInt.empty();
        }
        long minutes = Duration.between(target, woke.toLocalTime()).toMinutes();
        // The shortest way round the clock: 23:50 against 00:10 is 20 minutes early, not a day.
        if (minutes > 720) {
            minutes -= 1440;
        } else if (minutes <= -720) {
            minutes += 1440;
        }
        return OptionalInt.of((int) minutes);
    }
}
