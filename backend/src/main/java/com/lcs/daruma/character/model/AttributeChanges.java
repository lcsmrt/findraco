package com.lcs.daruma.character.model;

import java.util.OptionalDouble;

/** The change of each attribute's value against 30 days before; empty when either end has no value. */
public record AttributeChanges(OptionalDouble vigor, OptionalDouble forca, OptionalDouble resistencia) {}
