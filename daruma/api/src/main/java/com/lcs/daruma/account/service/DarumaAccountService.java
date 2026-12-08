package com.lcs.daruma.account.service;

import com.lcs.daruma.account.exception.DarumaAccountExceptions;
import com.lcs.daruma.account.repository.AccountExportRepository;
import com.lcs.daruma.account.request.DeleteDataRequest;
import com.lcs.daruma.account.response.ExportFactResponse;
import com.lcs.daruma.account.response.ExportResponse;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.NightFactService;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** What the player may do with their own data: take all of it, or erase all of it. */
@Service
public class DarumaAccountService {

    static final String CONFIRMATION = "APAGAR";

    private final PlayerService players;
    private final NightFactService facts;
    private final AccountExportRepository exports;

    public DarumaAccountService(PlayerService players, NightFactService facts, AccountExportRepository exports) {
        this.players = players;
        this.facts = facts;
        this.exports = exports;
    }

    /** Every fact and configuration row of the player; a player nobody wrote for yet exports nothing. */
    @DarumaTransactional(readOnly = true)
    public ExportResponse export(PlayerRef ref) {
        Optional<Player> player = players.find(ref);
        if (player.isEmpty()) {
            return new ExportResponse(List.of(), Map.of());
        }
        return new ExportResponse(
                facts.storedFactsOf(player.get().id()).stream()
                        .map(ExportFactResponse::from)
                        .toList(),
                exports.rowsOf(player.get().id()));
    }

    /**
     * Deletes the player's row, and with it every fact (the foreign keys cascade). The account and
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
