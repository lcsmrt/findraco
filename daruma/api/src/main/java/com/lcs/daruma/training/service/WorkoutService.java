package com.lcs.daruma.training.service;

import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.WorkoutInput;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.FutureDayException;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.training.exception.TrainingExceptions;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.Machine;
import com.lcs.daruma.training.model.ProposalPlanner;
import com.lcs.daruma.training.model.RecordWorkoutCommand;
import com.lcs.daruma.training.model.StoredWorkout;
import com.lcs.daruma.training.model.WorkoutSetEntry;
import com.lcs.daruma.training.repository.MachineRepository;
import com.lcs.daruma.training.repository.WorkoutRepository;
import com.lcs.daruma.training.repository.WorkoutRepository.Gym;
import com.lcs.daruma.training.response.EquivalenceProposalResponse;
import com.lcs.daruma.training.response.WorkoutRecordedResponse;
import com.lcs.daruma.training.response.WorkoutSavedResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Records a workout: the gym and the exercises must exist, each set lands on a machine of the gym and snapshots that
 * machine's base weight, so a later change of the machine never rewrites a past session. Recording with a
 * known session key makes the new version the effective one and keeps the old rows.
 */
@Service
public class WorkoutService {

    private static final int KEY_MAX = 64;

    /** The stored shape that carries the machine, the unilateral and the warm-up marks (1: neither; 2: no warm-up). */
    static final int WORKOUT_SCHEMA_VERSION = 3;

    private final PlayerService players;
    private final WorkoutRepository workouts;
    private final MachineRepository machines;
    private final Clock clock;

    public WorkoutService(PlayerService players, WorkoutRepository workouts, MachineRepository machines, Clock clock) {
        this.players = players;
        this.workouts = workouts;
        this.machines = machines;
        this.clock = clock;
    }

    @DarumaTransactional
    public WorkoutRecordedResponse record(PlayerRef ref, RecordWorkoutCommand command) {
        return record(ref, command, clock.instant());
    }

    @DarumaTransactional
    public WorkoutRecordedResponse record(PlayerRef ref, RecordWorkoutCommand command, Instant now) {
        List<Exercise> exercises = command.sets().stream()
                .map(WorkoutSetEntry::exercise)
                .map(TrainingConfigService::catalog)
                .toList();
        if (command.sessionKey() != null && command.sessionKey().length() > KEY_MAX) {
            throw new InvalidValueException("sessao", "A sessão deve ter de 1 a " + KEY_MAX + " caracteres.");
        }
        Player player = players.lockForWrite(ref, command.zone(), now);
        if (command.idempotencyKey() != null) {
            Optional<StoredWorkout> stored = workouts.findByKey(player.id(), command.idempotencyKey());
            if (stored.isPresent()) {
                return WorkoutRecordedResponse.of(stored.get());
            }
        }
        Gym gym = workouts.gym(player.id(), command.gym().strip())
                .orElseThrow(() -> new TrainingExceptions.GymNotFoundException(command.gym()));
        LocalDate today = new NightClock(now, player.zone()).gameToday();
        LocalDate day = command.day() != null ? command.day() : today;
        if (day.isAfter(today)) {
            throw new FutureDayException();
        }
        String sessionKey = command.sessionKey() != null
                ? command.sessionKey()
                : UUID.randomUUID().toString();
        List<SetInput> sets = new ArrayList<>();
        for (int i = 0; i < exercises.size(); i++) {
            WorkoutSetEntry entry = command.sets().get(i);
            Machine machine = machineOf(player.id(), gym, exercises.get(i), entry, now);
            sets.add(new SetInput(
                    exercises.get(i),
                    machine.baseKg(),
                    entry.addedKg(),
                    entry.sets(),
                    entry.reps(),
                    machine.id(),
                    machine.name(),
                    entry.unilateral() != null
                            ? entry.unilateral()
                            : exercises.get(i).perSide(),
                    Boolean.TRUE.equals(entry.warmup())));
        }
        long sessionId = workouts.insertSession(
                FactStamp.of(
                        player.id(),
                        sessionKey,
                        now,
                        player.zone(),
                        command.source(),
                        command.idempotencyKey(),
                        WORKOUT_SCHEMA_VERSION),
                day,
                gym.id(),
                command.routineCode() == null ? null : command.routineCode().strip(),
                command.minutes(),
                command.effort());
        for (int position = 0; position < sets.size(); position++) {
            workouts.insertSet(sessionId, position, sets.get(position));
        }
        return WorkoutRecordedResponse.of(new StoredWorkout(
                new WorkoutInput(
                        sessionKey,
                        day,
                        gym.name(),
                        command.minutes(),
                        command.effort(),
                        sets,
                        LocalDateTime.ofInstant(now, player.zone())),
                command.routineCode() == null ? null : command.routineCode().strip()));
    }

    /**
     * Records from the app and answers the stored session with the equivalences it offers: for each machine or cable
     * exercise done on a machine for the first time, against the last session on another one. A replay of the
     * idempotency key answers the same session with the same proposals.
     */
    @DarumaTransactional
    public WorkoutSavedResponse recordFromApp(PlayerRef ref, RecordWorkoutCommand command) {
        WorkoutRecordedResponse session = record(ref, command);
        long playerId = players.find(ref).orElseThrow().id();
        List<StoredWorkout> effective = workouts.effective(playerId);
        WorkoutInput saved = effective.stream()
                .map(StoredWorkout::workout)
                .filter(workout -> workout.key().equals(session.sessionKey()))
                .findFirst()
                .orElseThrow();
        List<WorkoutInput> before = effective.stream()
                .map(StoredWorkout::workout)
                .filter(workout -> !workout.day().isAfter(saved.day()))
                .toList();
        return new WorkoutSavedResponse(
                session,
                ProposalPlanner.proposals(saved, before).stream()
                        .map(EquivalenceProposalResponse::of)
                        .toList());
    }

    /**
     * The machine a set lands on: the one told by id or by name (it must be the gym's, for that exercise), else the
     * only one, else the one last used in the gym (the lowest id when none was), else a new one named after the
     * exercise with base weight 0.
     */
    private Machine machineOf(long playerId, Gym gym, Exercise exercise, WorkoutSetEntry entry, Instant now) {
        List<Machine> held = machines.ofGym(gym.id()).stream()
                .filter(machine -> machine.exercise() == exercise)
                .toList();
        if (entry.machineId() != null) {
            return held.stream()
                    .filter(machine -> machine.id() == entry.machineId())
                    .findFirst()
                    .orElseThrow(() -> notFound(gym, exercise, String.valueOf(entry.machineId()), held));
        }
        if (entry.machine() != null) {
            String wanted = entry.machine().strip();
            return held.stream()
                    .filter(machine -> machine.name().equalsIgnoreCase(wanted))
                    .findFirst()
                    .orElseThrow(() -> notFound(gym, exercise, wanted, held));
        }
        if (held.isEmpty()) {
            return machines.create(gym.id(), exercise, exercise.displayName(), 0, now);
        }
        if (held.size() == 1) {
            return held.getFirst();
        }
        Optional<Long> lastUsed = workouts.lastUsedMachine(playerId, gym.id(), exercise);
        return held.stream()
                .filter(machine -> lastUsed.isPresent() && machine.id() == lastUsed.get())
                .findFirst()
                .orElse(held.stream().min(Comparator.comparingLong(Machine::id)).orElseThrow());
    }

    private static TrainingExceptions.MachineNotFoundException notFound(
            Gym gym, Exercise exercise, String wanted, List<Machine> held) {
        return new TrainingExceptions.MachineNotFoundException(
                gym.name(),
                exercise.displayName(),
                wanted,
                held.stream().map(Machine::name).toList());
    }

    /** The effective session of each key, oldest first: what the engine reads. */
    @DarumaTransactional(readOnly = true)
    public List<StoredWorkout> sessionsOf(long playerId) {
        return workouts.effective(playerId);
    }
}
