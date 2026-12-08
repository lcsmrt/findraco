package com.lcs.daruma.training.service;

import com.lcs.daruma.character.model.WorkoutInput;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.training.model.Equivalence;
import com.lcs.daruma.training.model.Machine;
import com.lcs.daruma.training.model.PrefillPlanner;
import com.lcs.daruma.training.model.StoredWorkout;
import com.lcs.daruma.training.repository.MachineRepository;
import com.lcs.daruma.training.repository.WorkoutRepository;
import com.lcs.daruma.training.repository.WorkoutRepository.Gym;
import com.lcs.daruma.training.response.ExercisePlanResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RegisterResponse;
import java.time.Clock;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * The bundle the register screen opens with. The gym is the one asked, else the one of the last effective workout,
 * else the first by name, else none; the prefill of every exercise reads the effective sessions, so a session
 * corrected through Claude is read as corrected.
 */
@Service
public class RegisterService {

    private final PlayerService players;
    private final TrainingConfigService config;
    private final WorkoutService workouts;
    private final MachineRepository machines;
    private final WorkoutRepository gymRows;
    private final Clock clock;

    public RegisterService(
            PlayerService players,
            TrainingConfigService config,
            WorkoutService workouts,
            MachineRepository machines,
            WorkoutRepository gymRows,
            Clock clock) {
        this.players = players;
        this.config = config;
        this.workouts = workouts;
        this.machines = machines;
        this.gymRows = gymRows;
        this.clock = clock;
    }

    @DarumaTransactional(readOnly = true)
    public RegisterResponse register(PlayerRef ref, @Nullable String gymAsked, @Nullable String zoneHeader) {
        Optional<Player> player = players.find(ref);
        ZoneId zone = PlayerZones.resolve(zoneHeader, player.orElse(null));
        var gameDay = new NightClock(clock.instant(), zone).gameToday();
        if (player.isEmpty()) {
            return new RegisterResponse(gameDay, null, List.of(), List.of(), plans(0, List.of(), List.of(), List.of()));
        }
        long id = player.get().id();
        List<GymResponse> gyms = config.gymsOf(id);
        List<StoredWorkout> sessions = workouts.sessionsOf(id);
        Optional<GymResponse> chosen = choose(gyms, gymAsked, sessions);
        List<Machine> all = machines.ofPlayer(id);
        long gymId =
                chosen.flatMap(gym -> gymRows.gym(id, gym.name())).map(Gym::id).orElse(0L);
        List<WorkoutInput> history =
                sessions.stream().map(StoredWorkout::workout).toList();
        return new RegisterResponse(
                gameDay,
                chosen.map(GymResponse::name).orElse(null),
                gyms,
                config.routinesOf(id),
                plans(gymId, all, history, machines.equivalences(id)));
    }

    private static Optional<GymResponse> choose(
            List<GymResponse> gyms, @Nullable String asked, List<StoredWorkout> sessions) {
        if (asked != null) {
            Optional<GymResponse> named = named(gyms, asked.strip());
            if (named.isPresent()) {
                return named;
            }
        }
        if (!sessions.isEmpty()) {
            Optional<GymResponse> last =
                    named(gyms, sessions.getLast().workout().gym());
            if (last.isPresent()) {
                return last;
            }
        }
        return gyms.stream().findFirst();
    }

    private static Optional<GymResponse> named(List<GymResponse> gyms, String name) {
        return gyms.stream().filter(gym -> gym.name().equalsIgnoreCase(name)).findFirst();
    }

    private static List<ExercisePlanResponse> plans(
            long gymId, List<Machine> all, List<WorkoutInput> history, List<Equivalence> equivalences) {
        return PrefillPlanner.plan(gymId, all, history, equivalences).stream()
                .map(ExercisePlanResponse::of)
                .toList();
    }
}
