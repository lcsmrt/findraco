package com.lcs.daruma.night.service;

import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.repository.PlayerRepository;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * Who plays: a player exists once they signed in through the account or something was written for them; reads never
 * create one.
 */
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

    /** The player of an account user who signed in, created at their first sign-in in the default zone. */
    @DarumaTransactional
    public Player findOrCreate(PlayerRef ref, Instant now) {
        return players.lockOrCreate(ref, PlayerZones.DEFAULT, now);
    }

    /** The player's row, created on the first write and locked until the surrounding write transaction ends. */
    @DarumaTransactional
    public Player lockOrCreate(PlayerRef ref, ZoneId zone, Instant now) {
        return players.lockOrCreate(ref, zone, now);
    }

    /**
     * The player's row for a write, created on the first one and locked until the surrounding transaction ends. The
     * zone of the request, when it names one, becomes the player's zone and the one the write is judged in.
     */
    @DarumaTransactional
    public Player lockForWrite(PlayerRef ref, @Nullable ZoneId requested, Instant now) {
        Player player = players.lockOrCreate(ref, requested != null ? requested : PlayerZones.DEFAULT, now);
        if (requested == null || requested.equals(player.zone())) {
            return player;
        }
        players.updateZone(player.id(), requested);
        return new Player(player.id(), player.issuer(), player.subject(), requested, player.maxLevel());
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

    /** Erases the player's row; their facts go with it. */
    @DarumaTransactional
    public void delete(PlayerRef ref) {
        players.delete(ref);
    }
}
