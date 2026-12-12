package com.lcs.daruma.character.model;

import java.time.LocalDateTime;
import org.jspecify.annotations.Nullable;

/**
 * The sleep planned for one night, as a whole block from {@code start} to {@code end} (it usually crosses midnight).
 * {@code seriesId} or {@code eventId} name the stored row that set it; both are null for the night the engine derived
 * from the wake targets.
 */
public record PlannedSleep(
        LocalDateTime start,
        LocalDateTime end,
        @Nullable Long seriesId,
        @Nullable Long eventId,
        long version) {}
