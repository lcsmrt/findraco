package com.lcs.daruma.night.service;

import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.repository.PlayerRepository;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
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
}
