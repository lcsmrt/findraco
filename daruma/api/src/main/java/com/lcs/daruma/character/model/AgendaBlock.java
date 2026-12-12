package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * One activity laid out on a day, as the part of it that falls on that day. {@code startMinute} and {@code endMinute}
 * are minutes from the day's midnight within 0 to 1440; a block that crosses midnight is cut there: {@code
 * continuesNext} marks the part that goes on tomorrow, {@code fromPrevious} the part that began yesterday, and {@code
 * fullStart} to {@code fullEnd} is the whole block. A block without a time is {@code untimed}: it has no start, end,
 * lane or whole span, and {@code durationMinutes} is its whole length; a timed block's is its part of the day. {@code
 * day} is the day of the occurrence (yesterday's, for a part that came from it). {@code lane} of {@code lanes} places
 * blocks that overlap side by side and {@code clash} marks the ones that overlap another timed block.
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
        int lanes,
        boolean clash,
        boolean continuesNext,
        boolean fromPrevious,
        @Nullable LocalDateTime fullStart,
        @Nullable LocalDateTime fullEnd) {

    /** The block placed in a lane of a cluster of overlapping blocks. */
    AgendaBlock inLane(int newLane, int newLanes) {
        return new AgendaBlock(
                seriesId,
                eventId,
                version,
                day,
                title,
                kind,
                routineCode,
                startMinute,
                endMinute,
                durationMinutes,
                untimed,
                done,
                movable,
                movableDays,
                newLane,
                newLanes,
                clash,
                continuesNext,
                fromPrevious,
                fullStart,
                fullEnd);
    }

    /** The block marked as overlapping another timed block of its day. */
    AgendaBlock clashing() {
        return new AgendaBlock(
                seriesId,
                eventId,
                version,
                day,
                title,
                kind,
                routineCode,
                startMinute,
                endMinute,
                durationMinutes,
                untimed,
                done,
                movable,
                movableDays,
                lane,
                lanes,
                true,
                continuesNext,
                fromPrevious,
                fullStart,
                fullEnd);
    }
}
