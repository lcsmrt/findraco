package com.lcs.daruma.training.model;

import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.WorkoutInput;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/**
 * What the register screen starts from in one gym: per catalog exercise the gym's machines for it, the default machine
 * and, per machine, the sets to prefill (TRR-04 AC4–AC7).
 */
public final class PrefillPlanner {

    /** Where a machine's prefill comes from. */
    public enum Kind {
        /** The last session on this machine (AC4). */
        OWN,
        /** The source machine's last session converted through the equivalence chain (AC5). */
        CHAIN,
        /** A dumbbell, free-barbell or bodyweight exercise: the last session on any machine, as it was (AC5a). */
        CARRY,
        /** No own session, no chain: no load, a hint of the last time (AC6). */
        HINT,
        /** Never recorded (AC7). */
        NONE
    }

    /** One set row: the load added to the machine's base ({@code null} when left empty), reps and side. */
    public record PrefillSet(@Nullable Double addedKg, int reps, boolean unilateral) {}

    /** The next load a routine that lists the exercise proposes: its rows and the line that says why (FPR-03). */
    public record RoutineSuggestion(String routine, List<PrefillSet> sets, String line) {}

    /**
     * A machine's prefill: one row per set, in the order done, the hint when the load is left empty and, for its own
     * or a carried session, one suggestion per routine that lists the exercise.
     */
    public record Prefill(
            Kind kind, List<PrefillSet> sets, @Nullable String hint, List<RoutineSuggestion> suggestions) {

        static final Prefill NOTHING = new Prefill(Kind.NONE, List.of(), null, List.of());
    }

    /** A machine of the gym with its prefill. */
    public record MachinePlan(Machine machine, Prefill prefill) {}

    /**
     * One catalog exercise in the gym: its machines there, the default one ({@code null} when it has none) and the
     * prefill a new machine of it would get.
     */
    public record ExercisePlan(
            Exercise exercise,
            List<MachinePlan> machines,
            @Nullable Long defaultMachineId,
            Prefill newMachine) {}

    private record Done(WorkoutInput session, List<SetInput> sets) {}

    private PrefillPlanner() {}

    /**
     * The plan of every catalog exercise in the gym {@code gymId}, from every machine of the player (a chain's or a
     * hint's source may be in another gym), the effective sessions (oldest day first) and every stored equivalence. Own
     * and carried prefills get the next load of each routine ({@code routines}, code to entries) that lists the
     * exercise, held back by {@code holdBack}; chain, hint, none and a new machine get none (FPR-03 AC4, AC6).
     */
    public static List<ExercisePlan> plan(
            long gymId,
            List<Machine> machines,
            List<WorkoutInput> history,
            List<Equivalence> equivalences,
            Map<String, List<RoutineEntry>> routines,
            Optional<String> holdBack,
            Rules rules) {
        Map<Long, Machine> byId = machines.stream().collect(Collectors.toMap(Machine::id, m -> m));
        List<ExercisePlan> plans = new ArrayList<>();
        for (Exercise exercise : Exercise.values()) {
            List<Machine> here = machines.stream()
                    .filter(m -> m.gymId() == gymId && m.exercise() == exercise)
                    .toList();
            Map<Long, Done> lastOn = lastPerMachine(exercise, history);
            Optional<Done> lastAny = lastOf(exercise, history);
            List<MachinePlan> machinePlans = new ArrayList<>();
            for (Machine machine : here) {
                Prefill prefill = prefill(exercise, machine, lastOn, lastAny, byId, equivalences);
                machinePlans.add(new MachinePlan(
                        machine,
                        withSuggestions(prefill, exercise, machine, lastOn, lastAny, routines, holdBack, rules)));
            }
            plans.add(new ExercisePlan(
                    exercise, machinePlans, defaultMachine(here, lastOn), withoutOwnOrChain(exercise, lastAny, byId)));
        }
        return plans;
    }

    private static Prefill prefill(
            Exercise exercise,
            Machine machine,
            Map<Long, Done> lastOn,
            Optional<Done> lastAny,
            Map<Long, Machine> byId,
            List<Equivalence> equivalences) {
        Done own = lastOn.get(machine.id());
        if (own != null) {
            return new Prefill(Kind.OWN, rows(own.sets(), set -> set.addedKg()), null, List.of());
        }
        if (exercise.equipment().convertible()) {
            Set<Long> ofExercise = byId.values().stream()
                    .filter(m -> m.exercise() == exercise)
                    .map(Machine::id)
                    .collect(Collectors.toSet());
            List<Equivalence> pairs = equivalences.stream()
                    .filter(e -> ofExercise.contains(e.machineAId()) && ofExercise.contains(e.machineBId()))
                    .toList();
            Map<Long, LocalDate> lastUsed = new HashMap<>();
            lastOn.forEach((id, done) -> lastUsed.put(id, done.session().day()));
            Optional<EquivalenceGraph.Chain> chain =
                    new EquivalenceGraph(pairs).shortestTo(machine.id(), lastOn.keySet(), lastUsed);
            if (chain.isPresent()) {
                double ratio = chain.get().ratio();
                Done source = lastOn.get(chain.get().source());
                return new Prefill(
                        Kind.CHAIN,
                        rows(source.sets(), set -> LoadRounding.down(set.totalKg() * ratio - machine.baseKg())),
                        null,
                        List.of());
            }
        }
        return withoutOwnOrChain(exercise, lastAny, byId);
    }

    /** A machine with no session of its own and no chain: CARRY, HINT or NONE. */
    private static Prefill withoutOwnOrChain(Exercise exercise, Optional<Done> lastAny, Map<Long, Machine> byId) {
        if (lastAny.isEmpty()) {
            return Prefill.NOTHING;
        }
        Done last = lastAny.get();
        if (!exercise.equipment().convertible()) {
            return new Prefill(Kind.CARRY, rows(last.sets(), set -> set.addedKg()), null, List.of());
        }
        return new Prefill(Kind.HINT, rows(last.sets(), set -> null), hint(last, byId), List.of());
    }

    /**
     * An own or carried prefill with the next load of each routine that lists the exercise, at the first entry's target
     * reps; the sets judged are the ones the prefill was built from.
     */
    private static Prefill withSuggestions(
            Prefill prefill,
            Exercise exercise,
            Machine machine,
            Map<Long, Done> lastOn,
            Optional<Done> lastAny,
            Map<String, List<RoutineEntry>> routines,
            Optional<String> holdBack,
            Rules rules) {
        List<SetInput> lastSets;
        if (prefill.kind() == Kind.OWN) {
            lastSets = lastOn.get(machine.id()).sets();
        } else if (prefill.kind() == Kind.CARRY) {
            lastSets = lastAny.orElseThrow().sets();
        } else {
            return prefill;
        }
        List<RoutineSuggestion> suggestions = new ArrayList<>();
        routines.forEach((code, entries) -> entries.stream()
                .filter(entry -> Exercise.fromName(entry.exercise())
                        .filter(exercise::equals)
                        .isPresent())
                .findFirst()
                .flatMap(entry -> NextLoad.suggest(lastSets, exercise.equipment(), entry.targetReps(), holdBack, rules))
                .ifPresent(next -> suggestions.add(new RoutineSuggestion(code, next.sets(), next.line()))));
        return new Prefill(prefill.kind(), prefill.sets(), prefill.hint(), List.copyOf(suggestions));
    }

    /** "Última vez: <added working load> kg em <machine> (<gym>)", the added load being what the field takes. */
    private static String hint(Done last, Map<Long, Machine> byId) {
        List<SetInput> sets = last.sets();
        boolean perSide = sets.stream().allMatch(SetInput::unilateral);
        List<SetInput> counted = perSide
                ? sets.stream()
                        .map(s -> new SetInput(
                                s.exercise(),
                                s.baseKg(),
                                s.addedKg(),
                                s.sets(),
                                s.reps(),
                                s.machineId(),
                                s.machine(),
                                false))
                        .toList()
                : sets;
        double total = WorkingLoad.of(counted).orElseThrow().totalKg();
        SetInput atLoad =
                counted.stream().filter(s -> s.totalKg() == total).findFirst().orElseThrow();
        Machine machine = byId.get(atLoad.machineId());
        String machineName = machine == null ? atLoad.machine() : machine.name();
        String gym = machine == null ? last.session().gym() : machine.gym();
        return "Última vez: " + Kg.format(atLoad.addedKg()) + " kg" + (perSide ? " por lado" : "") + " em "
                + machineName + " (" + gym + ")";
    }

    private interface Load {
        @Nullable
        Double of(SetInput set);
    }

    /** One row per set done, keeping the order of the entries. */
    private static List<PrefillSet> rows(List<SetInput> sets, Load load) {
        List<PrefillSet> rows = new ArrayList<>();
        for (SetInput set : sets) {
            for (int i = 0; i < set.sets(); i++) {
                rows.add(new PrefillSet(load.of(set), set.reps(), set.unilateral()));
            }
        }
        return List.copyOf(rows);
    }

    /** The default machine: the one last used in the gym for the exercise, else the only one, else none. */
    private static @Nullable Long defaultMachine(List<Machine> here, Map<Long, Done> lastOn) {
        Machine best = null;
        LocalDate bestDay = null;
        for (Machine machine : here) {
            Done done = lastOn.get(machine.id());
            if (done != null && (bestDay == null || !done.session().day().isBefore(bestDay))) {
                best = machine;
                bestDay = done.session().day();
            }
        }
        if (best != null) {
            return best.id();
        }
        return here.size() == 1 ? here.getFirst().id() : null;
    }

    /** Per machine, the exercise's sets in the last session on it (a later session of the same day wins). */
    private static Map<Long, Done> lastPerMachine(Exercise exercise, List<WorkoutInput> history) {
        Map<Long, Done> last = new HashMap<>();
        for (WorkoutInput session : history) {
            Map<Long, List<SetInput>> perMachine = new HashMap<>();
            for (SetInput set : session.sets()) {
                if (set.exercise() == exercise && !set.warmup()) {
                    perMachine
                            .computeIfAbsent(set.machineId(), k -> new ArrayList<>())
                            .add(set);
                }
            }
            perMachine.forEach((id, sets) -> {
                Done current = last.get(id);
                if (current == null || !session.day().isBefore(current.session().day())) {
                    last.put(id, new Done(session, List.copyOf(sets)));
                }
            });
        }
        return last;
    }

    /** The exercise's working sets in its most recent session on any machine. */
    private static Optional<Done> lastOf(Exercise exercise, List<WorkoutInput> history) {
        Done last = null;
        for (WorkoutInput session : history) {
            List<SetInput> sets = session.sets().stream()
                    .filter(set -> set.exercise() == exercise && !set.warmup())
                    .toList();
            if (!sets.isEmpty()
                    && (last == null || !session.day().isBefore(last.session().day()))) {
                last = new Done(session, sets);
            }
        }
        return Optional.ofNullable(last);
    }
}
