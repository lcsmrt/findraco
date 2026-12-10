package com.lcs.daruma.character.model;

import java.util.List;
import java.util.Optional;

/** The level of each attribute at the end of each of the last 12 months, oldest first (this month ends today). */
public record MonthlySeries(
        List<Optional<Level>> vigor,
        List<Optional<Level>> forca,
        List<Optional<Level>> resistencia,
        List<Optional<Level>> sabedoria) {}
