package com.lcs.daruma.pause.model;

import java.time.LocalDate;

/** A planned pause: every night from {@code firstNight} to {@code lastNight}, both included, is off. */
public record PauseRange(LocalDate firstNight, LocalDate lastNight) {

    public boolean contains(LocalDate night) {
        return !night.isBefore(firstNight) && !night.isAfter(lastNight);
    }
}
