package com.lcs.daruma.night.model;

import com.lcs.daruma.character.model.Rules;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * The columns every fact carries besides its own content: who it belongs to, the key that names the thing it records
 * (the newest fact of a key is the effective one), when and in which zone it was recorded, and under which rules.
 */
public record FactStamp(
        long playerId,
        String entryKey,
        Instant recordedAt,
        ZoneId zone,
        int schemaVersion,
        int rulesVersion,
        NightSource source,
        @Nullable String idempotencyKey) {

    /** The version of the stored shape of a fact. */
    public static final int SCHEMA_VERSION = 1;

    /** The columns of the stamp by the names the SQL of every fact table binds. */
    public Map<String, Object> parameters() {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("playerId", playerId);
        parameters.put("entryKey", entryKey);
        parameters.put("recordedAt", recordedAt.atOffset(ZoneOffset.UTC));
        parameters.put("zone", zone.getId());
        parameters.put("schemaVersion", schemaVersion);
        parameters.put("rulesVersion", rulesVersion);
        parameters.put("source", source.column());
        parameters.put("idempotencyKey", idempotencyKey);
        return parameters;
    }

    public static FactStamp of(
            long playerId,
            String entryKey,
            Instant recordedAt,
            ZoneId zone,
            NightSource source,
            @Nullable String idempotencyKey) {
        return of(playerId, entryKey, recordedAt, zone, source, idempotencyKey, SCHEMA_VERSION);
    }

    /** The stamp of a fact whose stored shape is not the first one. */
    public static FactStamp of(
            long playerId,
            String entryKey,
            Instant recordedAt,
            ZoneId zone,
            NightSource source,
            @Nullable String idempotencyKey,
            int schemaVersion) {
        return new FactStamp(
                playerId, entryKey, recordedAt, zone, schemaVersion, Rules.CURRENT.version(), source, idempotencyKey);
    }
}
