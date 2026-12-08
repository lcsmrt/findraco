package com.lcs.daruma.character.model;

import java.util.List;
import java.util.OptionalDouble;

/** The value of each attribute at the end of each of the last 12 months, oldest first (this month ends today). */
public record MonthlySeries(List<OptionalDouble> vigor, List<OptionalDouble> forca, List<OptionalDouble> resistencia) {}
