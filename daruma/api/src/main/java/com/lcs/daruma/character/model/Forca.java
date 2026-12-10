package com.lcs.daruma.character.model;

import java.util.List;
import java.util.Optional;

/** Strength: ruler lifts only. The level is the mean position over the lifts that have one. */
public record Forca(List<LiftResult> lifts, Optional<Level> level, boolean profileMissing) {}
