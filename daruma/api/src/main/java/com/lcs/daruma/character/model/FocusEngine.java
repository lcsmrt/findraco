package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Replays the focus choices into the habits in focus. A habit that reached Consolidado in a week on or after the week
 * it was chosen in leaves the foci, and does not come back if its score falls.
 */
public final class FocusEngine {

    private FocusEngine() {}

    /** The habits in focus, in the order they were chosen. */
    public static List<Habit> foci(List<FocusInput> events, MaturityEngine maturity) {
        Map<Habit, LocalDate> chosenOn = new LinkedHashMap<>();
        events.stream().sorted(Comparator.comparing(FocusInput::recordedAt)).forEach(event -> {
            if (event.add()) {
                chosenOn.putIfAbsent(event.habit(), event.day());
            } else {
                chosenOn.remove(event.habit());
            }
        });
        List<Habit> foci = new ArrayList<>();
        chosenOn.forEach((habit, day) -> {
            if (!maturity.reachedConsolidadoSince(habit, day)) {
                foci.add(habit);
            }
        });
        return foci;
    }

    /** A new focus may be added only when every current focus is at least Estável. */
    public static boolean canAddFocus(List<Habit> foci, MaturityEngine maturity) {
        return foci.stream().allMatch(habit -> maturity.maturity(habit).stage().atLeast(MaturityStage.ESTAVEL));
    }
}
