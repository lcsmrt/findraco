package com.lcs.daruma.character.response;

import org.jspecify.annotations.Nullable;

/** Energia: its value (none while "sem dados"), the band and the reason in one sentence. */
public record EnergiaResponse(@Nullable Integer value, String band, String reason) {}
