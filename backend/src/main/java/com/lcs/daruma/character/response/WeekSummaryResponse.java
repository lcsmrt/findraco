package com.lcs.daruma.character.response;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** A week in review: each habit against its target, what Saúde moved (once the week is closed), streaks and records. */
public record WeekSummaryResponse(
        LocalDate weekStart,
        boolean closed,
        List<HabitResponse> habits,
        @Nullable Double saudeChange,
        @Nullable Integer saudeAfter,
        List<MilestoneResponse> milestones,
        List<RecordResponse> records) {}
