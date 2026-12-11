package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.DailyQuestion;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * An open question: its habit, its day (the night's date for sleep), {@code when} ("hoje" or "ontem"), the planned
 * routine of a workout, the books in progress of a reading (the most recently read first) and, for sleep, the times to
 * prefill.
 */
public record DailyQuestionResponse(
        @Schema(allowableValues = {"sleep", "training", "reading"})
        String habit,

        LocalDate day,
        @Schema(allowableValues = {"hoje", "ontem"}) String when,
        @Nullable PlannedRoutineResponse routine,
        List<DailyQuestionBookResponse> books,
        @Nullable String slept,
        @Nullable String woke) {

    public static DailyQuestionResponse of(
            DailyQuestion question,
            LocalDate today,
            Map<String, String> routineNames,
            @Nullable String slept,
            @Nullable String woke) {
        String routine = question.routine();
        return new DailyQuestionResponse(
                question.habit().name().toLowerCase(Locale.ROOT),
                question.day(),
                question.day().equals(today) ? "hoje" : "ontem",
                routine == null
                        ? null
                        : new PlannedRoutineResponse(routine, routineNames.getOrDefault(routine, routine)),
                question.books().stream()
                        .map(book -> new DailyQuestionBookResponse(book.id(), book.title()))
                        .toList(),
                slept,
                woke);
    }
}
