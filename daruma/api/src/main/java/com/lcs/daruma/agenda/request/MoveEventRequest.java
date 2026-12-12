package com.lcs.daruma.agenda.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** Moves a block of the agenda to another day of the week: the block as the week payload names it, and the day. */
public record MoveEventRequest(
        @Schema(description = "O id do bloco guardado (uma atividade avulsa ou uma ocorrência já alterada).") @Nullable
        Long eventId,

        @Schema(description = "O id da série, quando o bloco é uma ocorrência dela ainda sem alteração.") @Nullable
        Long seriesId,

        @Schema(description = "O dia do bloco; obrigatório com seriesId.") @Nullable
        LocalDate day,

        @Schema(description = "A versão do bloco que o cliente leu; uma versão antiga recusa o movimento.") @Nullable
        Long version,

        @Schema(description = "O dia para onde o bloco vai.") @NotNull
        LocalDate toDay) {}
