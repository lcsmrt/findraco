package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import java.util.Optional;
import java.util.OptionalDouble;

/** One ruler lift: its estimated 1RM after detraining, the last set that fed it and, with a profile, its tier. */
public record LiftResult(
        Exercise exercise, double e1rm, LocalDate lastSetOn, OptionalDouble ratio, Optional<Tier> tier) {}
