package com.lcs.daruma.account.service;

import com.lcs.daruma.account.exception.DarumaAccountExceptions;
import com.lcs.daruma.account.request.DeleteDataRequest;
import com.lcs.daruma.account.response.ExportFactResponse;
import com.lcs.daruma.account.response.ExportPauseResponse;
import com.lcs.daruma.account.response.ExportResponse;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.NightFactService;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.pause.service.PauseService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** What the player may do with their own data: take all of it, or erase all of it. */
@Service
public class DarumaAccountService {

    static final String CONFIRMATION = "APAGAR";

    private final PlayerService players;
    private final NightFactService facts;
    private final PauseService pauses;

    public DarumaAccountService(PlayerService players, NightFactService facts, PauseService pauses) {
        this.players = players;
        this.facts = facts;
        this.pauses = pauses;
    }

    /** Every fact and pause of the player; a player nobody wrote for yet exports nothing. */
    @DarumaTransactional(readOnly = true)
    public ExportResponse export(PlayerRef ref) {
        Optional<Player> player = players.find(ref);
        if (player.isEmpty()) {
            return new ExportResponse(List.of(), List.of());
        }
        return new ExportResponse(
                facts.storedFactsOf(player.get().id()).stream()
                        .map(ExportFactResponse::from)
                        .toList(),
                pauses.rangesOf(player.get().id()).stream()
                        .map(ExportPauseResponse::from)
                        .toList());
    }

    /**
     * Deletes the player's row, and with it every fact and pause (the foreign keys cascade). The account and
     * findraco's data live in another schema, out of this role's reach, so they are untouched by construction.
     */
    @DarumaTransactional
    public void deleteAll(PlayerRef ref, DeleteDataRequest request) {
        if (!CONFIRMATION.equals(request.confirmation())) {
            throw new DarumaAccountExceptions.DeleteNotConfirmedException();
        }
        players.delete(ref);
    }
}
