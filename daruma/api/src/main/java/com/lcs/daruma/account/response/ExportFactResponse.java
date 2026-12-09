package com.lcs.daruma.account.response;

import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.StoredNightFact;
import java.time.Instant;
import java.time.LocalDate;

/** One stored fact as it was recorded: the rules version and zone it was judged in travel with it. */
public record ExportFactResponse(
        LocalDate night,
        NightResult result,
        Instant recordedAt,
        String timeZone,
        int rulesVersion,
        int schemaVersion,
        NightSource source) {

    public static ExportFactResponse from(StoredNightFact stored) {
        return new ExportFactResponse(
                stored.fact().night(),
                stored.fact().result(),
                stored.fact().recordedAt(),
                stored.zone().getId(),
                stored.rulesVersion(),
                stored.schemaVersion(),
                stored.source());
    }
}
