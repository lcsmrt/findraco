package com.lcs.daruma.character.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * Answers an open daily question negatively (did not do it, or does not remember): the habit and the day it asks about
 * (the night's date for sleep).
 */
public record AnswerQuestionRequest(
        @Schema(description = "O hábito: sleep, training ou reading (ou sono, treino, leitura).")
        @NotBlank
        @Size(max = 16)
        String habit,

        @NotNull LocalDate day,
        @Nullable @Size(max = 64) String idempotencyKey) {}
