package com.lcs.daruma.training.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * The de-para of two machines of one exercise: {@code loadA} kg for {@code repsA} reps on machine A took the same
 * effort as {@code loadB} kg for {@code repsB} on machine B, both total kg (base included). Either machine may come
 * first; a load of 0 is refused by the service with its own problem.
 */
public record SaveEquivalenceRequest(
        long machineA,
        @DecimalMin("0") @DecimalMax("1000") double loadA,
        @Min(1) @Max(100) int repsA,
        long machineB,
        @DecimalMin("0") @DecimalMax("1000") double loadB,
        @Min(1) @Max(100) int repsB) {}
