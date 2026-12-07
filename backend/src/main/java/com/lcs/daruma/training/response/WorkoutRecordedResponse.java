package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.StoredWorkout;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** A session stored: its key (send it again to correct the session), its load (effort x minutes) and its sets. */
public record WorkoutRecordedResponse(
        String sessionKey,
        LocalDate day,
        String gym,
        @Nullable String routine,
        int minutes,
        int effort,
        int load,
        List<WorkoutSetResponse> sets) {

    public static WorkoutRecordedResponse of(StoredWorkout stored) {
        return new WorkoutRecordedResponse(
                stored.workout().key(),
                stored.workout().day(),
                stored.workout().gym(),
                stored.routineCode(),
                stored.workout().minutes(),
                stored.workout().effort(),
                stored.workout().load(),
                stored.workout().sets().stream().map(WorkoutSetResponse::of).toList());
    }
}
