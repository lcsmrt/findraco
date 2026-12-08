package com.lcs.daruma.training.model;

import org.jspecify.annotations.Nullable;

/**
 * One machine or bar of a gym as told: the exercise (catalog code or Portuguese name), the machine's name (the
 * exercise's own name when not told) and its base weight in kg.
 */
public record EquipmentEntry(String exercise, @Nullable String machine, double baseKg) {}
