package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.MuscleGroup;

public record StillQuestion(ConditionCode condition, MuscleGroup muscleGroup, String text) {}
