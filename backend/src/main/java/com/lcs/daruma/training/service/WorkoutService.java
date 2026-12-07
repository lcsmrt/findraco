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
import com.lcs.daruma.training.model.RecordWorkoutCommand;
import com.lcs.daruma.training.model.StoredWorkout;
import com.lcs.daruma.training.model.WorkoutSetEntry;
import com.lcs.daruma.training.repository.WorkoutRepository;
import com.lcs.daruma.training.repository.WorkoutRepository.Gym;
import com.lcs.daruma.training.response.WorkoutRecordedResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Records a workout: the gym and the exercises must exist, each set entry snapshots the gym's base weight for its
 * exercise (0 when the gym holds none), so a later change of the gym never rewrites a past session. Recording with a
 * known session key makes the new version the effective one and keeps the old rows.
 */
@Service
public class WorkoutService {

    private static final int KEY_MAX = 64;

    private final PlayerService players;
    private final WorkoutRepository workouts;
    private final Clock clock;

    public WorkoutService(PlayerService players, WorkoutRepository workouts, Clock clock) {
        this.players = players;
        this.workouts = workouts;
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
        Map<Exercise, Double> bases = workouts.baseWeights(gym.id());
        List<SetInput> sets = new ArrayList<>();
        for (int i = 0; i < exercises.size(); i++) {
            WorkoutSetEntry entry = command.sets().get(i);
            sets.add(new SetInput(
                    exercises.get(i),
                    bases.getOrDefault(exercises.get(i), 0.0),
                    entry.addedKg(),
                    entry.sets(),
                    entry.reps()));
        }
        long sessionId = workouts.insertSession(
                FactStamp.of(player.id(), sessionKey, now, player.zone(), command.source(), command.idempotencyKey()),
                day,
                gym.id(),
                command.routineCode() == null ? null : command.routineCode().strip(),
                command.minutes(),
                command.effort());
        for (int position = 0; position < sets.size(); position++) {
            workouts.insertSet(sessionId, position, sets.get(position));
        }
        return WorkoutRecordedResponse.of(new StoredWorkout(
                new WorkoutInput(sessionKey, day, gym.name(), command.minutes(), command.effort(), sets),
                command.routineCode() == null ? null : command.routineCode().strip()));
    }

    /** The effective session of each key, oldest first: what the engine reads. */
    @DarumaTransactional(readOnly = true)
    public List<StoredWorkout> sessionsOf(long playerId) {
        return workouts.effective(playerId);
    }
}
