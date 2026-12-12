package com.lcs.daruma.agenda.response;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What a change to the agenda left: {@code action} is {@code scheduled}, {@code edited}, {@code cancelled}, {@code
 * removed} or {@code ended}. A series carries its {@code weekdays} (dom to sáb), the day it {@code from}s and the day it
 * runs {@code until}; one occurrence or a single carries its {@code day}.
 */
public record AgendaChangeResponse(
        String action,
        String title,
        String type,
        @Nullable Long seriesId,
        @Nullable Long eventId,
        @Nullable String start,
        @Nullable Integer durationMinutes,
        List<String> weekdays,
        @Nullable LocalDate day,
        @Nullable LocalDate from,
        @Nullable LocalDate until) {}
