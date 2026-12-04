package com.lcs.daruma.account.response;

import com.lcs.daruma.pause.model.PauseRange;
import java.time.LocalDate;

/** A planned pause: every night from {@code firstNight} to {@code lastNight} is off. */
public record ExportPauseResponse(LocalDate firstNight, LocalDate lastNight) {

    public static ExportPauseResponse from(PauseRange range) {
        return new ExportPauseResponse(range.firstNight(), range.lastNight());
    }
}
