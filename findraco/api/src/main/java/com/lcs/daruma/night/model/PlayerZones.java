package com.lcs.daruma.night.model;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** Which zone a request is judged in: the {@code Time-Zone} header, else the player's stored zone, else the default. */
public final class PlayerZones {

    public static final String HEADER = "Time-Zone";
    public static final ZoneId DEFAULT = ZoneId.of("America/Sao_Paulo");

    private PlayerZones() {}

    /** The zone a header names, empty when it is absent or not an IANA zone id. */
    public static Optional<ZoneId> parse(@Nullable String header) {
        if (header == null || header.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(ZoneId.of(header.strip()));
        } catch (DateTimeException exception) {
            return Optional.empty();
        }
    }

    public static ZoneId resolve(@Nullable String header, @Nullable Player player) {
        return parse(header).orElseGet(() -> player != null ? player.zone() : DEFAULT);
    }
}
