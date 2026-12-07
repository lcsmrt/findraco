package com.lcs.daruma.character.response;

import org.jspecify.annotations.Nullable;

/** Who the rulers are told the player is: the animal, and the sex, age and bodyweight when known. */
public record SheetProfileResponse(
        String animal,
        @Nullable String sex,
        @Nullable Integer age,
        @Nullable Double bodyweight) {}
