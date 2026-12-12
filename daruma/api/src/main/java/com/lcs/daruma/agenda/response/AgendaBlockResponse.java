package com.lcs.daruma.agenda.response;

import com.lcs.daruma.character.model.AgendaBlock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

/**
 * One activity on a day. {@code eventId}, {@code seriesId}, {@code day} and {@code version} name it for a move or an
 * edit (a series occurrence has no {@code eventId} until it is changed). {@code start} and {@code end} are the clock
 * time ("09:00"), {@code startMinute} and {@code endMinute} the minutes from the day's midnight, which may pass 1440;
 * a block without a time ({@code untimed}) has none. {@code lane} of {@code lanes} places overlapping blocks side by
 * side.
 */
public record AgendaBlockResponse(
        @Nullable Long eventId,
        @Nullable Long seriesId,
        LocalDate day,
        long version,
        String title,
        String type,
        @Nullable String habit,
        @Nullable String routine,
        @Nullable String start,
        @Nullable String end,
        @Nullable Integer startMinute,
        @Nullable Integer endMinute,
        int durationMinutes,
        boolean series,
        boolean untimed,
        boolean done,
        boolean movable,
        List<LocalDate> movableDays,
        int lane,
        int lanes) {

    public static AgendaBlockResponse of(AgendaBlock block) {
        return new AgendaBlockResponse(
                block.eventId(),
                block.seriesId(),
                block.day(),
                block.version(),
                block.title(),
                block.kind().label(),
                block.kind().habit().map(h -> h.name().toLowerCase(Locale.ROOT)).orElse(null),
                block.routineCode(),
                clock(block.startMinute()),
                clock(block.endMinute()),
                block.startMinute(),
                block.endMinute(),
                block.durationMinutes(),
                block.seriesId() != null,
                block.untimed(),
                block.done(),
                block.movable(),
                block.movableDays(),
                block.lane(),
                block.lanes());
    }

    /** The clock time of a minute from midnight: past midnight it wraps ("00:30"). */
    public static @Nullable String clock(@Nullable Integer minute) {
        if (minute == null) {
            return null;
        }
        int wrapped = minute % 1440;
        return "%02d:%02d".formatted(wrapped / 60, wrapped % 60);
    }
}
