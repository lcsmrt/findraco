package com.lcs.daruma.character.response;

import org.jspecify.annotations.Nullable;

/** The animal ({@code cat} or {@code dog}) and its mood, which name the sprite, and the few words that say why. */
public record CompanionResponse(
        String animal, String mood, @Nullable String reason) {}
