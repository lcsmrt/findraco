package com.lcs.daruma.agenda.response;

import com.lcs.daruma.character.model.DayAgenda;
import java.util.List;

/**
 * A day on the agenda: the awake window (as clock times and minutes from midnight), what the blocks take of it, what
 * is free and how much the plan exceeds it.
 */
public record DayAgendaResponse(
        String windowStart,
        String windowEnd,
        int windowStartMinute,
        int windowEndMinute,
        int plannedMinutes,
        int freeMinutes,
        int overMinutes,
        List<AgendaBlockResponse> blocks) {

    public static DayAgendaResponse of(DayAgenda day) {
        return new DayAgendaResponse(
                AgendaBlockResponse.clock(day.windowStartMinute()),
                AgendaBlockResponse.clock(day.windowEndMinute()),
                day.windowStartMinute(),
                day.windowEndMinute(),
                day.plannedMinutes(),
                day.freeMinutes(),
                day.overMinutes(),
                day.blocks().stream().map(AgendaBlockResponse::of).toList());
    }
}
