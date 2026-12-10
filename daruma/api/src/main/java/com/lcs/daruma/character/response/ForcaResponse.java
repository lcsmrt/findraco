package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.LevelMissing;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Força: the level on the mean position of the ruler lifts that have one, why it has none, and each lift. */
public record ForcaResponse(
        @Nullable LevelResponse level, @Nullable LevelMissing missing, List<LiftResponse> lifts) {}
