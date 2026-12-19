package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.ExerciseEvolution;
import com.lcs.daruma.character.model.RecentRecord;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** One of the newest records, with the line it belongs to named as Evolução names it. */
public record RecentRecordResponse(
        String name,
        @Nullable String gym,
        @Nullable String machine,
        boolean unilateral,
        boolean rulerLift,
        boolean bodyweight,
        int reps,
        double kg,
        LocalDate day) {

    public static RecentRecordResponse of(RecentRecord recent) {
        ExerciseEvolution line = recent.line();
        return new RecentRecordResponse(
                line.exercise().displayName(),
                line.gym(),
                line.machine(),
                line.unilateral(),
                line.exercise().rulerLift() && !line.unilateral(),
                line.exercise().bodyweight(),
                recent.record().reps(),
                recent.record().kg(),
                recent.record().day());
    }
}
