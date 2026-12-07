package com.lcs.daruma.character.model;

import java.util.Optional;
import java.util.OptionalDouble;

/** Sleep quality over 90 days; no value ("dados insuficientes") under 7 recorded nights. */
public record Vigor(OptionalDouble value, int nights, Optional<Tier> tier) {}
