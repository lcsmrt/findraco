package com.lcs.daruma.night.service;

import com.lcs.daruma.character.model.LegacyNightInput;
import com.lcs.daruma.night.model.StoredNightFact;
import com.lcs.daruma.night.repository.LegacyNightRepository;
import com.lcs.daruma.shared.config.DarumaTransactional;
import java.util.List;
import org.springframework.stereotype.Service;

/** Read access to the v0 night facts of a player: what the legacy display shows and what an export carries. */
@Service
public class NightFactService {

    private final LegacyNightRepository facts;

    public NightFactService(LegacyNightRepository facts) {
        this.facts = facts;
    }

    /** The v0 nights as they end up: one result per date, for display only. */
    @DarumaTransactional(readOnly = true)
    public List<LegacyNightInput> legacyNightsOf(long playerId) {
        return facts.legacyNights(playerId);
    }

    /** Every fact with the columns an export carries. */
    @DarumaTransactional(readOnly = true)
    public List<StoredNightFact> storedFactsOf(long playerId) {
        return facts.all(playerId);
    }
}
