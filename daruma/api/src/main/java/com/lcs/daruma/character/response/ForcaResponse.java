package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.LevelMissing;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Força: the level on the mean position of the ruler lifts that have one ({@code measuredCount} of the {@code
 * rulerLiftCount}), why it has none, each lift with a set, and the ruler lifts with none yet ({@code unmeasured}).
 */
public record ForcaResponse(
        @Nullable LevelResponse level,
        @Nullable LevelMissing missing,
        List<LiftResponse> lifts,
        int measuredCount,
        int rulerLiftCount,
        List<UnmeasuredLiftResponse> unmeasured) {}
