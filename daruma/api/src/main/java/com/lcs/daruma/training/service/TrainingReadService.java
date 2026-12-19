package com.lcs.daruma.training.service;

import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.training.model.Machine;
import com.lcs.daruma.training.model.StoredWorkout;
import com.lcs.daruma.training.repository.MachineRepository;
import com.lcs.daruma.training.response.EquivalenceResponse;
import com.lcs.daruma.training.response.EvolutionLineResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RecentRecordResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import com.lcs.daruma.training.response.TrainingResponse;
import com.lcs.daruma.training.response.TrainingSessionResponse;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * Treino: the configuration, the last sessions with the rendimento each was worth, the Evolução and the
 * equivalences.
 */
@Service
public class TrainingReadService {

    private static final int RECENT_SESSIONS = 20;

    private final PlayerService players;
    private final CharacterService characters;
    private final TrainingConfigService config;
    private final WorkoutService workouts;
    private final MachineRepository machines;

    public TrainingReadService(
            PlayerService players,
            CharacterService characters,
            TrainingConfigService config,
            WorkoutService workouts,
            MachineRepository machines) {
        this.players = players;
        this.characters = characters;
        this.config = config;
        this.workouts = workouts;
        this.machines = machines;
    }

    @DarumaTransactional(readOnly = true)
    public TrainingResponse training(PlayerRef ref, @Nullable String zoneHeader) {
        CharacterView view = characters.view(ref, zoneHeader);
        Optional<Player> player = players.find(ref);
        if (player.isEmpty()) {
            return new TrainingResponse(
                    view.state().rulesVersion(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        }
        long id = player.get().id();
        List<GymResponse> gyms = config.gymsOf(id);
        List<RoutineResponse> routines = config.routinesOf(id);
        Map<String, Double> rendimento = view.state().rendimentoBySession();
        List<TrainingSessionResponse> sessions = workouts.sessionsOf(id).stream()
                .sorted(Comparator.comparing((StoredWorkout s) -> s.workout().day())
                        .thenComparing(s -> s.workout().key())
                        .reversed())
                .limit(RECENT_SESSIONS)
                .map(stored -> TrainingSessionResponse.of(
                        stored, rendimento.getOrDefault(stored.workout().key(), 1.0)))
                .toList();
        List<EvolutionLineResponse> evolution =
                view.state().evolution().stream().map(EvolutionLineResponse::of).toList();
        List<RecentRecordResponse> recentRecords = view.state().recentRecords().stream()
                .map(RecentRecordResponse::of)
                .toList();
        Map<Long, Machine> byId =
                machines.ofPlayer(id).stream().collect(Collectors.toMap(Machine::id, Function.identity()));
        List<EquivalenceResponse> equivalences = machines.equivalences(id).stream()
                .map(equivalence -> EquivalenceResponse.of(equivalence, byId))
                .toList();
        return new TrainingResponse(
                view.state().rulesVersion(), gyms, routines, sessions, evolution, recentRecords, equivalences);
    }
}
