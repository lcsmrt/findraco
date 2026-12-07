package com.lcs.daruma.character.model;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/** Strength: ruler lifts only. {@code overall} is the mean continuous position over the lifts that have a tier. */
public record Forca(List<LiftResult> lifts, OptionalDouble overall, Optional<Tier> tier, boolean profileMissing) {}
