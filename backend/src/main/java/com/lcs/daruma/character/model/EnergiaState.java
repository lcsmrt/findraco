package com.lcs.daruma.character.model;

import java.util.OptionalDouble;

/** Energia with the debts behind it, so the screen can say why. */
public record EnergiaState(
        OptionalDouble value, double debtLast7Hours, double debtOlderHours, int recordedNights, EnergiaBand band) {}
