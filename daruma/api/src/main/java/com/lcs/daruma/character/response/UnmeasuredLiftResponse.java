package com.lcs.daruma.character.response;

import com.lcs.daruma.training.model.Exercise;

/** A ruler lift of Força with no bilateral working set yet. */
public record UnmeasuredLiftResponse(Exercise exercise, String name) {}
