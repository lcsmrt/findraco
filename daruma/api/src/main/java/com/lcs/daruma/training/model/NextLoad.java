package com.lcs.daruma.training.model;

import com.lcs.daruma.character.model.Condition;
import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.Status;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The next load of an exercise by double progression (FPR-03): when every set at the last session's heaviest load
 * reached the routine's target reps, that load goes up one step; otherwise it stays. The day's state only holds the
 * raise back, never lowers the load. The line names the load above the base, as typed, plus the total when there is a
 * base.
 */
public final class NextLoad {

    /** The rows to prefill, in the order done, and the line that says why. */
    public record Suggestion(List<PrefillPlanner.PrefillSet> sets, String line) {}

    private NextLoad() {}

    /**
     * Why the load should not go up today: "Energia baixa" below the rendimento's middle band (Energia with no data
     * holds nothing back), "Fadiga alta" from its low band and "Privado de sono" while that condition is active, joined
     * by ", " in that order; empty when nothing holds back.
     */
    public static Optional<String> holdBack(Status status, List<Condition> conditions, Rules rules) {
        List<String> reasons = new ArrayList<>();
        OptionalDouble energia = status.energia().value();
        if (energia.isPresent() && energia.getAsDouble() < rules.rendimento().energiaMidFrom()) {
            reasons.add("Energia baixa");
        }
        if (status.fadiga() >= rules.rendimento().fadigaLowFrom()) {
            reasons.add("Fadiga alta");
        }
        if (conditions.stream().anyMatch(c -> c.code() == ConditionCode.PRIVADO_DE_SONO)) {
            reasons.add("Privado de sono");
        }
        return reasons.isEmpty() ? Optional.empty() : Optional.of(String.join(", ", reasons));
    }

    /**
     * The suggestion from the exercise's sets in its last session on the machine: only the sets at the heaviest total
     * load are judged, a unilateral set by its reps per side; warm-ups are left out. A bodyweight exercise or no
     * working sets give none.
     */
    public static Optional<Suggestion> suggest(
            List<SetInput> told, Equipment equipment, int targetReps, Optional<String> holdBack, Rules rules) {
        List<SetInput> lastSets = told.stream().filter(set -> !set.warmup()).toList();
        if (lastSets.isEmpty() || equipment == Equipment.PESO_CORPORAL) {
            return Optional.empty();
        }
        double step = equipment == Equipment.HALTER
                ? rules.progression().dumbbellStepKg()
                : rules.progression().stepKg();
        double top = lastSets.stream().mapToDouble(SetInput::totalKg).max().orElseThrow();
        List<SetInput> judged =
                lastSets.stream().filter(set -> set.totalKg() == top).toList();
        int count = judged.stream().mapToInt(SetInput::sets).sum();
        boolean reached = judged.stream().allMatch(set -> set.reps() >= targetReps);
        boolean raise = reached && holdBack.isEmpty();
        double added = judged.getFirst().addedKg();
        double base = judged.getFirst().baseKg();
        List<PrefillPlanner.PrefillSet> rows = new ArrayList<>();
        for (SetInput set : lastSets) {
            double load = raise && set.totalKg() == top ? set.addedKg() + step : set.addedKg();
            for (int i = 0; i < set.sets(); i++) {
                rows.add(new PrefillPlanner.PrefillSet(load, set.reps(), set.unilateral()));
            }
        }
        String line;
        if (raise) {
            line = "Bateu " + count + "×" + targetReps + " com " + Kg.format(added) + " kg: sobe para "
                    + Kg.format(added + step) + " kg" + withTotal(added + step, base);
        } else if (reached) {
            line = "Mantém " + Kg.format(added) + " kg" + withTotal(added, base) + " hoje: " + holdBack.orElseThrow();
        } else {
            line = "Mantém " + Kg.format(added) + " kg" + withTotal(added, base) + " e busca " + targetReps
                    + " repetições";
        }
        return Optional.of(new Suggestion(List.copyOf(rows), line));
    }

    /**
     * The hint's load is what goes on top of the machine's base, as it is typed; every other screen shows the total, so
     * a base adds " (97,5 kg no total)".
     */
    private static String withTotal(double added, double base) {
        return base > 0 ? " (" + Kg.format(added + base) + " kg no total)" : "";
    }
}
