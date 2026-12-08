package com.lcs.daruma.character.service;

import com.lcs.daruma.character.exception.CharacterExceptions;
import com.lcs.daruma.character.model.RemovalKind;
import com.lcs.daruma.character.repository.RemovalRepository;
import com.lcs.daruma.character.response.RemovedResponse;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;

/**
 * Removes a record from the counts by writing a removal fact: every row of the record stays, and recording the same
 * key again afterwards makes the record effective again.
 */
@Service
public class RemovalService {

    private final PlayerService players;
    private final RemovalRepository removals;
    private final Clock clock;

    public RemovalService(PlayerService players, RemovalRepository removals, Clock clock) {
        this.players = players;
        this.removals = removals;
        this.clock = clock;
    }

    @DarumaTransactional
    public RemovedResponse remove(PlayerRef ref, RemovalKind kind, String key) {
        return remove(ref, kind, key, clock.instant());
    }

    @DarumaTransactional
    public RemovedResponse remove(PlayerRef ref, RemovalKind kind, String key, Instant now) {
        Player player = players.lock(ref).orElseThrow(CharacterExceptions.RecordNotFoundException::new);
        if (!removals.recorded(player.id(), kind, key)) {
            throw new CharacterExceptions.RecordNotFoundException();
        }
        removals.insert(player.id(), kind, key, now, player.zone(), NightSource.MCP);
        return new RemovedResponse(kind.word(), key);
    }
}
