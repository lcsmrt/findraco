package com.lcs.daruma.training.service;

import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.training.exception.TrainingExceptions;
import com.lcs.daruma.training.model.DayPlanEntry;
import com.lcs.daruma.training.model.EquipmentEntry;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.RoutineEntry;
import com.lcs.daruma.training.repository.TrainingConfigRepository;
import com.lcs.daruma.training.repository.TrainingConfigRepository.Line;
import com.lcs.daruma.training.response.DayPlanResponse;
import com.lcs.daruma.training.response.GymEquipmentResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RoutineItemResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import com.lcs.daruma.training.response.WeekPlanResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * The training configuration, set through Claude: gyms with the base weight of each bar or machine, routines and the
 * plan of the week. Configuring again replaces; an exercise outside the catalog refuses the whole call.
 */
@Service
public class TrainingConfigService {

    private static final int NAME_MAX = 60;
    private static final int CODE_MAX = 8;

    private final PlayerService players;
    private final TrainingConfigRepository config;
    private final Clock clock;

    public TrainingConfigService(PlayerService players, TrainingConfigRepository config, Clock clock) {
        this.players = players;
        this.config = config;
        this.clock = clock;
    }

    /** The routine planned for each day of the player. */
    @DarumaTransactional(readOnly = true)
    public Map<LocalDate, String> plansOf(long playerId) {
        return config.plans(playerId);
    }

    /** The player's gyms with their base weights. */
    @DarumaTransactional(readOnly = true)
    public List<GymResponse> gymsOf(long playerId) {
        return config.gyms(playerId);
    }

    /** The player's routines with their exercises. */
    @DarumaTransactional(readOnly = true)
    public List<RoutineResponse> routinesOf(long playerId) {
        return config.routines(playerId);
    }

    /** The name of each routine of the player by its code. */
    @DarumaTransactional(readOnly = true)
    public Map<String, String> routineNamesOf(long playerId) {
        Map<String, String> names = new java.util.LinkedHashMap<>();
        config.routines(playerId).forEach(routine -> names.put(routine.code(), routine.name()));
        return names;
    }

    /** Stores the gym and replaces the base weights it had. */
    @DarumaTransactional
    public GymResponse saveGym(PlayerRef ref, String name, List<EquipmentEntry> equipment) {
        String gym = text("nome", name, NAME_MAX);
        List<Line> lines = new ArrayList<>();
        Set<Exercise> seen = new HashSet<>();
        for (EquipmentEntry entry : equipment) {
            Exercise exercise = catalog(entry.exercise());
            if (!seen.add(exercise)) {
                throw new InvalidValueException("equipamentos", "Exercício repetido: " + exercise.displayName() + ".");
            }
            lines.add(new Line(exercise, entry.baseKg(), 0, 0));
        }
        Instant now = clock.instant();
        Player player = players.lockForWrite(ref, null, now);
        config.replaceEquipment(config.gymNamed(player.id(), gym, now), lines);
        return new GymResponse(
                gym,
                lines.stream()
                        .map(line -> new GymEquipmentResponse(line.exercise().displayName(), line.baseKg()))
                        .toList());
    }

    /** Stores the routine and replaces the one that had the same code. */
    @DarumaTransactional
    public RoutineResponse saveRoutine(PlayerRef ref, String code, String name, List<RoutineEntry> exercises) {
        String routineCode = text("codigo", code, CODE_MAX);
        String routineName = text("nome", name, NAME_MAX);
        List<Line> lines = exercises.stream()
                .map(entry -> new Line(catalog(entry.exercise()), 0, entry.targetSets(), entry.targetReps()))
                .toList();
        Player player = players.lockForWrite(ref, null, clock.instant());
        config.replaceItems(config.routineWith(player.id(), routineCode, routineName), lines);
        return new RoutineResponse(
                routineCode,
                routineName,
                lines.stream()
                        .map(line -> new RoutineItemResponse(line.exercise().displayName(), line.sets(), line.reps()))
                        .toList());
    }

    /** Plans the days named, each with its routine or none; the other days keep their plan. */
    @DarumaTransactional
    public WeekPlanResponse planWeek(PlayerRef ref, List<DayPlanEntry> days) {
        days.forEach(day -> {
            if (day.routineCode() != null) {
                text("rotina", day.routineCode(), CODE_MAX);
            }
        });
        Player player = players.lockForWrite(ref, null, clock.instant());
        for (DayPlanEntry day : days) {
            if (day.routineCode() == null) {
                config.clearDay(player.id(), day.day());
            } else {
                config.planDay(player.id(), day.day(), day.routineCode().strip());
            }
        }
        return new WeekPlanResponse(days.stream()
                .map(day -> new DayPlanResponse(
                        day.day(),
                        day.routineCode() == null ? null : day.routineCode().strip()))
                .toList());
    }

    static Exercise catalog(String name) {
        return Exercise.fromName(name).orElseThrow(() -> new TrainingExceptions.ExerciseNotInCatalogException(name));
    }

    private static String text(String field, String value, int max) {
        String text = value.strip();
        if (text.isEmpty() || text.length() > max) {
            throw new InvalidValueException(field, "Use de 1 a " + max + " caracteres em '" + field + "'.");
        }
        return text;
    }
}
