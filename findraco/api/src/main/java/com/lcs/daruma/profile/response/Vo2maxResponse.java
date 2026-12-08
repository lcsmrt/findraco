package com.lcs.daruma.profile.response;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** A VO2max recorded for a day: the value (converted when it came from a Cooper run), its source and the distance. */
public record Vo2maxResponse(
        LocalDate day,
        double value,
        String source,
        @Nullable Integer cooperDistanceMeters) {}
