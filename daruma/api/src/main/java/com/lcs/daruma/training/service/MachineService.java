package com.lcs.daruma.training.service;

import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.training.exception.TrainingExceptions;
import com.lcs.daruma.training.model.Equipment;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.Machine;
import com.lcs.daruma.training.repository.MachineRepository;
import com.lcs.daruma.training.repository.WorkoutRepository;
import com.lcs.daruma.training.repository.WorkoutRepository.Gym;
import com.lcs.daruma.training.response.MachineResponse;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;

/**
 * Machines made and renamed from the app. A machine is only ever created or edited, never removed, so the sets
 * recorded on it keep their history; renaming keeps its id, so its sets, progression line and equivalences follow.
 */
@Service
public class MachineService {

    private static final int NAME_MAX = 60;
    private static final double BASE_MAX = 500;

    private final PlayerService players;
    private final WorkoutRepository gyms;
    private final MachineRepository machines;
    private final Clock clock;

    public MachineService(PlayerService players, WorkoutRepository gyms, MachineRepository machines, Clock clock) {
        this.players = players;
        this.gyms = gyms;
        this.machines = machines;
        this.clock = clock;
    }

    /** A new machine of the exercise in the gym; a name the gym already uses for it (ignoring case) is a 409. */
    @DarumaTransactional
    public MachineResponse create(PlayerRef ref, String gymName, String exercise, String name, double baseKg) {
        Exercise catalog = TrainingConfigService.catalog(exercise.strip());
        String machine = name(name);
        base(baseKg);
        baseAllowed(catalog, baseKg);
        Instant now = clock.instant();
        Player player = players.lockForWrite(ref, null, now);
        Gym gym = gyms.gym(player.id(), gymName.strip())
                .orElseThrow(() -> new TrainingExceptions.GymNotFoundException(gymName));
        return MachineResponse.of(machines.create(gym.id(), catalog, machine, baseKg, now));
    }

    /** Renames the machine and changes its base weight; a machine that is not the player's is a 404. */
    @DarumaTransactional
    public MachineResponse update(PlayerRef ref, long machineId, String name, double baseKg) {
        String machine = name(name);
        base(baseKg);
        Player player = players.lockForWrite(ref, null, clock.instant());
        Machine current =
                machines.find(player.id(), machineId).orElseThrow(TrainingExceptions.UnknownMachineException::new);
        baseAllowed(current.exercise(), baseKg);
        machines.update(current, machine, baseKg);
        return MachineResponse.of(machines.find(player.id(), machineId).orElseThrow());
    }

    private static String name(String value) {
        String text = value.strip();
        if (text.isEmpty() || text.length() > NAME_MAX) {
            throw new InvalidValueException("nome", "Use de 1 a " + NAME_MAX + " caracteres em 'nome'.");
        }
        return text;
    }

    /** Dumbbell and bodyweight exercises carry no base: a machine row exists for their sets, but its base stays 0. */
    private static void baseAllowed(Exercise exercise, double baseKg) {
        boolean free = exercise.equipment() == Equipment.HALTER || exercise.equipment() == Equipment.PESO_CORPORAL;
        if (free && baseKg != 0) {
            throw new TrainingExceptions.MachineBaseNotAllowedException(exercise.displayName());
        }
    }

    private static void base(double baseKg) {
        if (baseKg < 0 || baseKg > BASE_MAX) {
            throw new InvalidValueException("peso_base_kg", "O peso base vai de 0 a 500 kg.");
        }
    }
}
