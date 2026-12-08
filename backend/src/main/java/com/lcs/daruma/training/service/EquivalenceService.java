package com.lcs.daruma.training.service;

import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.training.exception.TrainingExceptions;
import com.lcs.daruma.training.model.Equivalence;
import com.lcs.daruma.training.model.Machine;
import com.lcs.daruma.training.repository.MachineRepository;
import com.lcs.daruma.training.request.SaveEquivalenceRequest;
import com.lcs.daruma.training.response.EquivalenceResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;

/** Stores the de-para between two machines of one exercise; a pair that already has one is replaced. */
@Service
public class EquivalenceService {

    private final PlayerService players;
    private final MachineRepository machines;
    private final Clock clock;

    public EquivalenceService(PlayerService players, MachineRepository machines, Clock clock) {
        this.players = players;
        this.machines = machines;
        this.clock = clock;
    }

    /**
     * Saves the pair with the lower machine id as A (swapping the loads and reps with it). A machine that is not the
     * player's is a 404; the same machine twice, machines of two exercises or a load that is not above 0 is a 422.
     */
    @DarumaTransactional
    public EquivalenceResponse save(PlayerRef ref, SaveEquivalenceRequest request) {
        Instant now = clock.instant();
        Player player = players.lockForWrite(ref, null, now);
        Machine first = machines.find(player.id(), request.machineA())
                .orElseThrow(TrainingExceptions.UnknownMachineException::new);
        Machine second = machines.find(player.id(), request.machineB())
                .orElseThrow(TrainingExceptions.UnknownMachineException::new);
        if (first.id() == second.id()) {
            throw new TrainingExceptions.EquivalenceInvalidException("As duas máquinas precisam ser diferentes.");
        }
        if (first.exercise() != second.exercise()) {
            throw new TrainingExceptions.EquivalenceInvalidException(
                    "As duas máquinas precisam ser do mesmo exercício.");
        }
        if (request.loadA() <= 0 || request.loadB() <= 0) {
            throw new TrainingExceptions.EquivalenceInvalidException("As duas cargas precisam ser maiores que 0.");
        }
        Equivalence pair = first.id() < second.id()
                ? new Equivalence(
                        first.id(), request.loadA(), request.repsA(), second.id(), request.loadB(), request.repsB())
                : new Equivalence(
                        second.id(), request.loadB(), request.repsB(), first.id(), request.loadA(), request.repsA());
        machines.upsertEquivalence(pair, now);
        return EquivalenceResponse.of(pair, Map.of(first.id(), first, second.id(), second));
    }
}
