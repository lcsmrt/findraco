package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.StrengthPoint;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * A line's força estimada: the best estimate of the last 60 days (else the last one), its margin in whole percent, the
 * set it came from as told and, for a bodyweight exercise, the bodyweight it added.
 */
public record StrengthHeadlineResponse(
        LocalDate day,
        double estimateKg,
        int marginPercent,
        double kg,
        int reps,
        @Nullable Double bodyweightKg) {

    public static StrengthHeadlineResponse of(StrengthPoint point) {
        return new StrengthHeadlineResponse(
                point.day(),
                point.estimateKg(),
                (int) Math.round(point.margin() * 100),
                point.kg(),
                point.reps(),
                point.bodyweightKg().isPresent() ? point.bodyweightKg().getAsDouble() : null);
    }
}
