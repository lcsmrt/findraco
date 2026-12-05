package com.lcs.daruma.score.model;

import com.lcs.daruma.night.model.NightResult;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * The character as a screen or a tool reply needs it: the derived {@link Score}, the rules version it was computed
 * under, the night a bare "record" would hit and what that night already says.
 */
public record CharacterSheet(
        Score score,
        int rulesVersion,
        LocalDate defaultNight,
        @Nullable NightResult defaultNightResult) {}
