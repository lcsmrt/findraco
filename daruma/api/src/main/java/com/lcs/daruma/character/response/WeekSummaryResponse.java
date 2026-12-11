package com.lcs.daruma.character.response;

import java.time.LocalDate;
import java.util.List;

/** A week in review: each habit against its target, streaks and records. */
public record WeekSummaryResponse(
        LocalDate weekStart,
        boolean closed,
        List<HabitResponse> habits,
        List<MilestoneResponse> milestones,
        List<RecordResponse> records) {}
