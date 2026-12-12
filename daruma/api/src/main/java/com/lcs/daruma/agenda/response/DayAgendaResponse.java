package com.lcs.daruma.agenda.response;

import com.lcs.daruma.character.model.DayAgenda;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A day on the agenda over its 24 hours: what the blocks take of it, what is free ({@code freeMinutes} is null on a
 * past day and counts from now today), how much the plan exceeds it and whether two timed blocks overlap.
 */
public record DayAgendaResponse(
        int plannedMinutes,
        @Nullable Integer freeMinutes,
        int overMinutes,
        boolean clash,
        List<AgendaBlockResponse> blocks) {

    public static DayAgendaResponse of(DayAgenda day) {
        return new DayAgendaResponse(
                day.plannedMinutes(),
                day.freeMinutes(),
                day.overMinutes(),
                day.clash(),
                day.blocks().stream().map(AgendaBlockResponse::of).toList());
    }
}
