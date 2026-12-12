package com.lcs.daruma.training.service;

import com.lcs.daruma.agenda.service.AgendaService;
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
import com.lcs.daruma.training.repository.MachineRepository;
import com.lcs.daruma.training.repository.TrainingConfigRepository;
import com.lcs.daruma.training.repository.TrainingConfigRepository.Line;
import com.lcs.daruma.training.response.DayPlanResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.MachineResponse;
import com.lcs.daruma.training.response.RoutineItemResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import com.lcs.daruma.training.response.WeekPlanResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * The training configuration, set through Claude: gyms with their machines and the base weight of each, routines and
 * the plan of the week. A gym configured again upserts its machines; a routine replaces; an exercise outside the
 * catalog refuses the whole call.
 */
@Service
public class TrainingConfigService {

    private static final int NAME_MAX = 60;
    private static final int CODE_MAX = 8;

    private final PlayerService players;
    private final TrainingConfigRepository config;
    private final MachineRepository machines;
    private final AgendaService agenda;
    private final Clock clock;

    public TrainingConfigService(
            PlayerService players,
            TrainingConfigRepository config,
            MachineRepository machines,
            AgendaService agenda,
            Clock clock) {
        this.players = players;
        this.agenda = agenda;
        this.config = config;
        this.machines = machines;
        this.clock = clock;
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

    /**
     * Stores the gym and creates or updates each machine told, by exercise and name; no machine is ever removed, so
     * the sets recorded on it remain.
     */
    @DarumaTransactional
    public GymResponse saveGym(PlayerRef ref, String name, List<EquipmentEntry> equipment) {
        String gym = text("nome", name, NAME_MAX);
        record Told(Exercise exercise, String machine, double baseKg) {}
        List<Told> told = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (EquipmentEntry entry : equipment) {
            Exercise exercise = catalog(entry.exercise());
            String machine =
                    entry.machine() == null ? exercise.displayName() : text("maquina", entry.machine(), NAME_MAX);
            if (!seen.add(exercise.name() + "|" + machine.toLowerCase(Locale.ROOT))) {
                throw new InvalidValueException(
                        "equipamentos", "Máquina repetida: " + machine + " (" + exercise.displayName() + ").");
            }
            told.add(new Told(exercise, machine, entry.baseKg()));
        }
        Instant now = clock.instant();
        Player player = players.lockForWrite(ref, null, now);
        long gymId = config.gymNamed(player.id(), gym, now);
        for (Told item : told) {
            machines.upsertByName(gymId, item.exercise(), item.machine(), item.baseKg(), now);
        }
        return new GymResponse(
                gym, machines.ofGym(gymId).stream().map(MachineResponse::of).toList());
    }

    /** Creates the gym; one that already has the name (ignoring case) is answered as it is, machines and all. */
    @DarumaTransactional
    public GymResponse createGym(PlayerRef ref, String name) {
        String gym = text("nome", name, NAME_MAX);
        Instant now = clock.instant();
        Player player = players.lockForWrite(ref, null, now);
        long gymId = config.findGym(player.id(), gym).orElseGet(() -> config.gymNamed(player.id(), gym, now));
        return new GymResponse(
                config.gymName(gymId),
                machines.ofGym(gymId).stream().map(MachineResponse::of).toList());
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

    /**
     * Plans the days named: a day named once with a routine plans that routine, a day named several times plans each
     * of them as its own workout, and a day named with none is cleared; the other days keep their plan.
     */
    @DarumaTransactional
    public WeekPlanResponse planWeek(PlayerRef ref, List<DayPlanEntry> days) {
        days.forEach(day -> {
            if (day.routineCode() != null) {
                text("rotina", day.routineCode(), CODE_MAX);
            }
        });
        Player player = players.lockForWrite(ref, null, clock.instant());
        Map<LocalDate, List<String>> routines = new LinkedHashMap<>();
        for (DayPlanEntry day : days) {
            List<String> planned = routines.computeIfAbsent(day.day(), d -> new ArrayList<>());
            if (day.routineCode() != null) {
                planned.add(day.routineCode().strip());
            }
        }
        routines.forEach((day, codes) -> agenda.planTraining(player.id(), day, codes));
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
