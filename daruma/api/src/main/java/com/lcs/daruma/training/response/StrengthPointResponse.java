package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.StrengthPoint;
import java.time.LocalDate;

/**
 * A session day of a line: its estimated strength with the error band, the line there (the best of that day and the 59
 * before it), and the set it came from as told ({@code kg}: the added load for a bodyweight exercise).
 */
public record StrengthPointResponse(
        LocalDate day, double estimateKg, double lowKg, double highKg, double lineKg, double kg, int reps) {

    public static StrengthPointResponse of(StrengthPoint point) {
        return new StrengthPointResponse(
                point.day(),
                point.estimateKg(),
                point.lowKg(),
                point.highKg(),
                point.lineKg(),
                point.kg(),
                point.reps());
    }
}
