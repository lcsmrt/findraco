package com.lcs.daruma.training.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/**
 * One set entry of a workout: the catalog exercise (code or Portuguese name), the machine by id (omitted: the gym's
 * own choice), the load added to the machine's base, sets x reps, and whether they were done one side at a time (load
 * and reps per side); omitted, the
 * exercise's default), and whether it was a warm-up (omitted: a working set).
 */
public record RecordSetRequest(
        @NotBlank @Size(max = 60) String exercise,
        @Nullable Long machineId,
        @DecimalMin("0") @DecimalMax("500") double addedKg,
        @Min(1) @Max(20) int sets,
        @Min(1) @Max(100) int reps,
        @Nullable Boolean unilateral,
        @Nullable Boolean warmup) {}
