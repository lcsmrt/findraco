package com.lcs.daruma.pause.response;

import com.lcs.daruma.pause.model.Pause;
import java.time.LocalDate;

/** A planned pause. */
public record PauseResponse(long id, LocalDate firstNight, LocalDate lastNight) {

    public static PauseResponse from(Pause pause) {
        return new PauseResponse(pause.id(), pause.firstNight(), pause.lastNight());
    }
}
