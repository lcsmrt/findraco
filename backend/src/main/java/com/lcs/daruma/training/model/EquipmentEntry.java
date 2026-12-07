package com.lcs.daruma.training.model;

/** One machine or bar of a gym as told: the exercise (catalog code or Portuguese name) and its base weight in kg. */
public record EquipmentEntry(String exercise, double baseKg) {}
