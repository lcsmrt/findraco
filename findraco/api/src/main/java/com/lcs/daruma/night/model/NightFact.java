package com.lcs.daruma.night.model;

import java.time.Instant;
import java.time.LocalDate;

/** One stored fact about a night, as scoring reads it. Facts are never updated: a correction is a newer fact. */
public record NightFact(long id, LocalDate night, NightResult result, Instant recordedAt) {}
