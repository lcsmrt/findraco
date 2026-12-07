package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.StoredWorkout;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** A recent session: what was recorded, its load and the rendimento (percent) it was worth given the day's status. */
public record TrainingSessionResponse(
        String sessionKey,
        LocalDate day,
        String gym,
        @Nullable String routine,
        int minutes,
        int effort,
        int load,
        int rendimentoPercent,
        List<WorkoutSetResponse> sets) {

    public static TrainingSessionResponse of(StoredWorkout stored, double rendimento) {
        WorkoutRecordedResponse session = WorkoutRecordedResponse.of(stored);
        return new TrainingSessionResponse(
                session.sessionKey(),
                session.day(),
                session.gym(),
                session.routine(),
                session.minutes(),
                session.effort(),
                session.load(),
                (int) Math.round(rendimento * 100),
                session.sets());
    }
}
