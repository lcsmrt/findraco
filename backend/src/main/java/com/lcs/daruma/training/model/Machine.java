package com.lcs.daruma.training.model;

/** A gym's named place to do one exercise, with its base weight: the empty bar or machine, in kg. */
public record Machine(long id, long gymId, String gym, Exercise exercise, String name, double baseKg) {}
