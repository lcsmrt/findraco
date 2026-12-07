package com.lcs.daruma.sleep.response;

import com.lcs.daruma.character.model.NightScore;
import java.time.LocalDate;
import java.util.OptionalInt;
import org.jspecify.annotations.Nullable;

/**
 * What a night earned: its duration, the points, the Sleep Regularity Index (absent, with the note "sem dados de
 * regularidade", while the week holds fewer than 3 pairs of nights), whether it is good and how far the wake time
 * was from the target of that weekday (signed minutes, later is positive; absent without a target).
 */
public record SleepRecordedResponse(
        LocalDate night,
        long durationMinutes,
        SleepPointsResponse points,
        @Nullable Double sri,
        @Nullable String regularityNote,
        boolean good,
        @Nullable Integer wakeDriftMinutes) {

    public static final String NO_REGULARITY_DATA = "sem dados de regularidade";

    public static SleepRecordedResponse of(NightScore score, OptionalInt wakeDrift) {
        return new SleepRecordedResponse(
                score.night().night(),
                score.durationMinutes(),
                new SleepPointsResponse(
                        score.durationPoint(), score.timingPoint(), score.regularityPoint(), score.points()),
                score.regularity().map(regularity -> regularity.sri()).orElse(null),
                score.regularity().isPresent() ? null : NO_REGULARITY_DATA,
                score.good(),
                wakeDrift.isPresent() ? wakeDrift.getAsInt() : null);
    }
}
