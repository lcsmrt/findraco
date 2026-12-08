package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** The heaviest total load of one session day. */
public record ProgressPoint(LocalDate day, double kg) {}
