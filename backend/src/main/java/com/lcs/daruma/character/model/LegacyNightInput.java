package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** A v0 night (fiz, falhei, folga, removida): kept for display only, never scored. */
public record LegacyNightInput(LocalDate night, String result) {}
