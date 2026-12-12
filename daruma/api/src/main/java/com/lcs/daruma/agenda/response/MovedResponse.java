package com.lcs.daruma.agenda.response;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** A block moved: what it is, the days it left and reached, and both days as they stand now. */
public record MovedResponse(
        String title,
        @Nullable String habit,
        LocalDate from,
        LocalDate to,
        DayAgendaResponse fromDay,
        DayAgendaResponse toDay) {}
