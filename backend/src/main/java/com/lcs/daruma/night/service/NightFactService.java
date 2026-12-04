package com.lcs.daruma.night.service;

import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.StoredNightFact;
import com.lcs.daruma.night.repository.NightFactRepository;
import com.lcs.daruma.shared.config.DarumaTransactional;
import java.util.List;
import org.springframework.stereotype.Service;

/** Read access to the facts of a player, for the features that derive something from them. */
@Service
public class NightFactService {

    private final NightFactRepository facts;

    public NightFactService(NightFactRepository facts) {
        this.facts = facts;
    }

    @DarumaTransactional(readOnly = true)
    public List<NightFact> factsOf(long playerId) {
        return facts.facts(playerId);
    }

    /** Every fact with the columns an export carries. */
    @DarumaTransactional(readOnly = true)
    public List<StoredNightFact> storedFactsOf(long playerId) {
        return facts.all(playerId);
    }
}
