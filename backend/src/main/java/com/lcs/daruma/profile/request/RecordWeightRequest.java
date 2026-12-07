package com.lcs.daruma.profile.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** A body weight in kg (30 to 300) for a day; without {@code day} it is the game's today. */
public record RecordWeightRequest(
        @NotNull Double kg, @Nullable LocalDate day) {}
