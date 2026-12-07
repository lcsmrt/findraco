package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;

/** A best, with the day it happened. {@code exercise} and {@code gym} are set for e1RM records (gym only off the ruler). */
public record PersonalRecord(RecordKind kind, Exercise exercise, String gym, double value, LocalDate date) {}
