package com.lcs.daruma.pause.model;

import java.time.LocalDate;

/** A stored pause: every night from {@code firstNight} to {@code lastNight}, both included, is off. */
public record Pause(long id, LocalDate firstNight, LocalDate lastNight) {

    public PauseRange range() {
        return new PauseRange(firstNight, lastNight);
    }
}
