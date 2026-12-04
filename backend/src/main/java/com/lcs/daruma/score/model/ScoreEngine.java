package com.lcs.daruma.score.model;

import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.pause.model.PauseRange;
import com.lcs.daruma.score.model.Score.OpenNight;
import com.lcs.daruma.score.model.Score.Week;
import com.lcs.daruma.score.model.Score.WeekNight;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Derives the whole character from facts, on every read: nothing here is stored, so a rules change or a correction
 * recomputes everything and a late record scores exactly like an on-time one.
 */
public final class ScoreEngine {

    private static final int WEEK_NIGHTS = 7;
    private static final int FULL_HP = 100;

    private ScoreEngine() {}

    public static Score score(ScoreInput input, Rules rules) {
        NightClock clock = new NightClock(input.now().toInstant(), input.now().getZone());
        Set<LocalDate> paused = pausedNights(input.pauses());
        NavigableMap<LocalDate, NightResult> counted = effectiveFacts(input.facts(), paused);

        int xp = experience(counted, paused, clock, rules);
        int level = levelOf(xp, rules);
        int shown = Math.max(level, input.levelFloor());
        // Under the floor the progress toward the next level shows 0: the level was earned under other rules.
        int into = shown == level ? xp - rules.xpToReach(level) : 0;
        int toNext = rules.xpToReach(shown + 1) - rules.xpToReach(shown);

        return new Score(
                xp,
                shown,
                into,
                toNext,
                hitPoints(counted, input.currentNight(), rules),
                currentWeek(counted, paused, NightClock.weekOf(input.gameToday()), rules),
                openNights(counted, paused, clock));
    }

    /** Every night inside a pause, as a set the rest looks up. */
    private static Set<LocalDate> pausedNights(List<PauseRange> pauses) {
        Set<LocalDate> nights = new HashSet<>();
        for (PauseRange pause : pauses) {
            pause.firstNight().datesUntil(pause.lastNight().plusDays(1)).forEach(nights::add);
        }
        return nights;
    }

    /**
     * The newest fact of each night (ties by id), minus a withdrawn folga, minus paused nights: what is left is what
     * counts.
     */
    private static NavigableMap<LocalDate, NightResult> effectiveFacts(List<NightFact> facts, Set<LocalDate> paused) {
        Comparator<NightFact> newest =
                Comparator.comparing(NightFact::recordedAt).thenComparingLong(NightFact::id);
        Map<LocalDate, NightFact> latest =
                facts.stream().collect(Collectors.toMap(NightFact::night, fact -> fact, (a, b) -> max(newest, a, b)));
        NavigableMap<LocalDate, NightResult> counted = new TreeMap<>();
        latest.forEach((night, fact) -> {
            if (fact.result() != NightResult.REMOVIDA && !paused.contains(night)) {
                counted.put(night, fact.result());
            }
        });
        return counted;
    }

    private static NightFact max(Comparator<NightFact> order, NightFact a, NightFact b) {
        return order.compare(a, b) >= 0 ? a : b;
    }

    private static int experience(
            NavigableMap<LocalDate, NightResult> counted, Set<LocalDate> paused, NightClock clock, Rules rules) {
        int xp = 0;
        LocalDate unansweredFailure = null;
        Set<LocalDate> weeksWithReturnBonus = new HashSet<>();
        for (Map.Entry<LocalDate, NightResult> entry : counted.entrySet()) {
            LocalDate night = entry.getKey();
            if (entry.getValue() == NightResult.FALHEI) {
                unansweredFailure = night;
            } else if (entry.getValue() == NightResult.FIZ) {
                xp += rules.xpPerFiz();
                // Only the first fiz after a falhei can answer it, and only once a week.
                if (unansweredFailure != null) {
                    boolean withinWindow =
                            night.toEpochDay() - unansweredFailure.toEpochDay() <= rules.returnWindowNights();
                    if (withinWindow && weeksWithReturnBonus.add(NightClock.weekOf(night))) {
                        xp += rules.returnBonus();
                    }
                    unansweredFailure = null;
                }
            }
        }
        Set<LocalDate> weeks = counted.keySet().stream().map(NightClock::weekOf).collect(Collectors.toSet());
        for (LocalDate week : weeks) {
            if (earnsWeeklyBonus(counted, paused, clock, week, rules)) {
                xp += rules.weeklyBonus();
            }
        }
        return xp;
    }

    private static boolean earnsWeeklyBonus(
            NavigableMap<LocalDate, NightResult> counted,
            Set<LocalDate> paused,
            NightClock clock,
            LocalDate week,
            Rules rules) {
        int goal = scaledGoal(paused, week, rules);
        if (goal == 0 || done(counted, week) < goal) {
            return false;
        }
        // A week that closes with a night nobody recorded earns no bonus; while it is open the bonus counts
        // provisionally.
        boolean unrecordedNight =
                weekNights(week).anyMatch(night -> !paused.contains(night) && !counted.containsKey(night));
        return !(clock.weekClosed(week) && unrecordedNight);
    }

    private static int done(NavigableMap<LocalDate, NightResult> counted, LocalDate week) {
        return (int) weekNights(week)
                .filter(night -> counted.get(night) == NightResult.FIZ)
                .count();
    }

    private static int scaledGoal(Set<LocalDate> paused, LocalDate week, Rules rules) {
        long unpaused =
                weekNights(week).filter(night -> !paused.contains(night)).count();
        return Math.toIntExact(Math.round((double) rules.weeklyGoal() * unpaused / WEEK_NIGHTS));
    }

    private static Stream<LocalDate> weekNights(LocalDate week) {
        return IntStream.range(0, WEEK_NIGHTS).mapToObj(week::plusDays);
    }

    private static int hitPoints(NavigableMap<LocalDate, NightResult> counted, LocalDate currentNight, Rules rules) {
        long failures = IntStream.range(0, rules.hpWindowNights())
                .mapToObj(currentNight::minusDays)
                .filter(night -> counted.get(night) == NightResult.FALHEI)
                .count();
        return Math.max(0, FULL_HP - Math.toIntExact(failures) * rules.hpPerFailure());
    }

    private static int levelOf(int xp, Rules rules) {
        int level = 1;
        while (rules.xpToReach(level + 1) <= xp) {
            level++;
        }
        return level;
    }

    private static Week currentWeek(
            NavigableMap<LocalDate, NightResult> counted, Set<LocalDate> paused, LocalDate week, Rules rules) {
        List<WeekNight> nights = weekNights(week)
                .map(night -> new WeekNight(night, stateOf(night, counted, paused)))
                .toList();
        return new Week(week, nights, done(counted, week), scaledGoal(paused, week, rules));
    }

    private static NightState stateOf(
            LocalDate night, NavigableMap<LocalDate, NightResult> counted, Set<LocalDate> paused) {
        if (paused.contains(night)) {
            return NightState.PAUSA;
        }
        NightResult result = counted.get(night);
        if (result == null) {
            return NightState.SEM_REGISTRO;
        }
        return switch (result) {
            case FIZ -> NightState.FIZ;
            case FALHEI -> NightState.FALHEI;
            case FOLGA -> NightState.FOLGA;
            case REMOVIDA -> NightState.SEM_REGISTRO;
        };
    }

    /**
     * Started, unpaused nights with no fact, in the week of the current night and the one before it: no older week is
     * still open, since a week closes the Monday after it ends.
     */
    private static List<OpenNight> openNights(
            NavigableMap<LocalDate, NightResult> counted, Set<LocalDate> paused, NightClock clock) {
        LocalDate thisWeek = NightClock.weekOf(clock.currentNight());
        List<OpenNight> open = new ArrayList<>();
        for (LocalDate week : List.of(thisWeek.minusWeeks(1), thisWeek)) {
            if (clock.weekClosed(week)) {
                continue;
            }
            weekNights(week)
                    .filter(night -> clock.hasStarted(night) && !paused.contains(night) && !counted.containsKey(night))
                    .forEach(night -> open.add(new OpenNight(night, clock.recordDeadline(night))));
        }
        return open;
    }
}
