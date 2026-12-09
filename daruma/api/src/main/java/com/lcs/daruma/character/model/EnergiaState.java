package com.lcs.daruma.character.model;

import java.util.OptionalDouble;

/**
 * Energia with the debts behind it, so the screen can say why. {@code imputedNights} counts the unrecorded nights of the
 * 14-night window that cost the player's mean debt.
 */
public record EnergiaState(
        OptionalDouble value,
        double debtLast7Hours,
        double debtOlderHours,
        int recordedNights,
        EnergiaBand band,
        int imputedNights) {}
