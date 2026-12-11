package com.lcs.daruma.character.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Chooses the habit to focus on: its code ({@code sleep}, {@code training}, {@code reading}) or its Portuguese name. */
public record ChooseFocusRequest(
        @Schema(description = "O hábito: sleep, training ou reading (ou sono, treino, leitura).")
        @NotBlank
        @Size(max = 16)
        String habit) {}
