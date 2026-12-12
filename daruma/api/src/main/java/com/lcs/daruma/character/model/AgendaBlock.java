package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * One activity laid out on a day. Times are minutes from the day's midnight and may pass 1440 (a block into the next
 * night); a block without a time is {@code untimed} and has no start, end or lane. {@code lane} of {@code lanes}
 * places blocks that overlap side by side.
 */
public record AgendaBlock(
        @Nullable Long seriesId,
        @Nullable Long eventId,
        long version,
        LocalDate day,
        String title,
        AgendaKind kind,
        @Nullable String routineCode,
        @Nullable Integer startMinute,
        @Nullable Integer endMinute,
        int durationMinutes,
        boolean untimed,
        boolean done,
        boolean movable,
        List<LocalDate> movableDays,
        int lane,
        int lanes) {}
