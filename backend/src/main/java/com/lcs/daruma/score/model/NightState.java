package com.lcs.daruma.score.model;

/** How a night reads on the week: a night with no fact is {@code SEM_REGISTRO}, never a failure. */
public enum NightState {
    FIZ,
    FALHEI,
    FOLGA,
    PAUSA,
    SEM_REGISTRO
}
