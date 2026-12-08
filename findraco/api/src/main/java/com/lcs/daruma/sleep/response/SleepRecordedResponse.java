package com.lcs.daruma.sleep.response;

import com.lcs.daruma.character.model.NightScore;
import com.lcs.daruma.character.model.Rules;
import java.time.LocalDate;
import java.util.OptionalInt;
import org.jspecify.annotations.Nullable;

/**
 * What a night earned: its duration, the points, the Sleep Regularity Index (absent, with the note "sem dados de
 * regularidade", while the week holds fewer than 3 pairs of nights), whether it is good and how far the wake time
 * was from the target of that weekday (signed minutes, later is positive; absent without a target), how many minutes
 * it fell short of the sleep need (0 when none), and, when the character service answered, Energia before and after
 * the record (each absent while "sem dados") and the Sono week the night counts in.
 */
public record SleepRecordedResponse(
        LocalDate night,
        long durationMinutes,
        SleepPointsResponse points,
        @Nullable Double sri,
        @Nullable String regularityNote,
        boolean good,
        @Nullable Integer wakeDriftMinutes,
        @Nullable Integer energiaBefore,
        @Nullable Integer energiaAfter,
        int shortfallMinutes,
        @Nullable SleepWeekResponse sleepWeek) {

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
                wakeDrift.isPresent() ? wakeDrift.getAsInt() : null,
                null,
                null,
                (int) Math.max(0, Rules.CURRENT.energia().needMinutes() - score.durationMinutes()),
                null);
    }

    /** The same answer with the effect of the record on Energia and on the Sono week. */
    public SleepRecordedResponse withFeedback(
            @Nullable Integer before, @Nullable Integer after, @Nullable SleepWeekResponse week) {
        return new SleepRecordedResponse(
                night,
                durationMinutes,
                points,
                sri,
                regularityNote,
                good,
                wakeDriftMinutes,
                before,
                after,
                shortfallMinutes,
                week);
    }
}
