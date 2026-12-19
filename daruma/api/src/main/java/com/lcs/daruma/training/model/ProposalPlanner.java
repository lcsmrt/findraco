package com.lcs.daruma.training.model;

import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.WorkoutInput;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The de-para offered after a save: for each machine or cable exercise done on a machine for the first time, against
 * the most recent session of that exercise on another machine (TRR-05 AC1). Dumbbell, free-barbell and bodyweight
 * exercises carry their load as it is and get none (AC1a).
 */
public final class ProposalPlanner {

    private ProposalPlanner() {}

    /** The proposals for {@code saved}, given every effective session recorded {@code before} it. */
    public static List<EquivalenceProposal> proposals(WorkoutInput saved, List<WorkoutInput> before) {
        Map<Long, List<SetInput>> savedPerMachine = new LinkedHashMap<>();
        for (SetInput set : saved.sets()) {
            if (set.exercise().equipment().convertible() && !set.warmup()) {
                savedPerMachine
                        .computeIfAbsent(set.machineId(), k -> new ArrayList<>())
                        .add(set);
            }
        }
        List<EquivalenceProposal> proposals = new ArrayList<>();
        savedPerMachine.forEach((machineId, sets) -> {
            Exercise exercise = sets.getFirst().exercise();
            if (usedBefore(machineId, saved, before)) {
                return;
            }
            Optional<WorkoutInput> other = lastOnAnotherMachine(exercise, machineId, saved, before);
            if (other.isEmpty()) {
                return;
            }
            List<SetInput> otherSets = otherSets(other.get(), exercise, machineId);
            Optional<WorkingLoad> a = WorkingLoad.of(otherSets);
            Optional<WorkingLoad> b = WorkingLoad.of(sets);
            if (a.isEmpty() || b.isEmpty()) {
                return;
            }
            SetInput onA = otherSets.getFirst();
            SetInput onB = sets.getFirst();
            proposals.add(new EquivalenceProposal(
                    exercise,
                    onA.machineId(),
                    onA.machine(),
                    other.get().gym(),
                    a.get().totalKg(),
                    a.get().reps(),
                    machineId,
                    onB.machine(),
                    saved.gym(),
                    b.get().totalKg(),
                    b.get().reps()));
        });
        return proposals;
    }

    private static boolean usedBefore(long machineId, WorkoutInput saved, List<WorkoutInput> before) {
        return before.stream()
                .filter(session -> !session.key().equals(saved.key()))
                .flatMap(session -> session.sets().stream())
                .anyMatch(set -> set.machineId() == machineId);
    }

    private static Optional<WorkoutInput> lastOnAnotherMachine(
            Exercise exercise, long machineId, WorkoutInput saved, List<WorkoutInput> before) {
        WorkoutInput last = null;
        for (WorkoutInput session : before) {
            if (session.key().equals(saved.key())
                    || otherSets(session, exercise, machineId).isEmpty()) {
                continue;
            }
            if (last == null || !session.day().isBefore(last.day())) {
                last = session;
            }
        }
        return Optional.ofNullable(last);
    }

    /** The session's sets of the exercise on one machine other than {@code machineId}: the first such machine's. */
    private static List<SetInput> otherSets(WorkoutInput session, Exercise exercise, long machineId) {
        Long other = null;
        List<SetInput> sets = new ArrayList<>();
        for (SetInput set : session.sets()) {
            if (set.exercise() != exercise || set.machineId() == machineId || set.warmup()) {
                continue;
            }
            if (other == null) {
                other = set.machineId();
            }
            if (set.machineId() == other) {
                sets.add(set);
            }
        }
        return sets;
    }
}
