package com.lcs.daruma.night.service;

import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.repository.PlayerRepository;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Who plays: a player exists once something was written for them, and reads never create one. */
@Service
public class PlayerService {

    private final PlayerRepository players;

    public PlayerService(PlayerRepository players) {
        this.players = players;
    }

    @DarumaTransactional(readOnly = true)
    public Optional<Player> find(PlayerRef ref) {
        return players.find(ref);
    }

    /** The player's row, created on the first write and locked until the surrounding write transaction ends. */
    @DarumaTransactional
    public Player lockOrCreate(PlayerRef ref, ZoneId zone, Instant now) {
        return players.lockOrCreate(ref, zone, now);
    }

    /** The existing player's row, locked until the surrounding write transaction ends. */
    @DarumaTransactional
    public Optional<Player> lock(PlayerRef ref) {
        return players.lock(ref);
    }

    @DarumaTransactional
    public void updateZone(long id, ZoneId zone) {
        players.updateZone(id, zone);
    }

    @DarumaTransactional
    public void raiseMaxLevel(long id, int level) {
        players.raiseMaxLevel(id, level);
    }

    /** Erases the player's row; their facts and pauses go with it. */
    @DarumaTransactional
    public void delete(PlayerRef ref) {
        players.delete(ref);
    }
}
