package com.lcs.daruma.training.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A new machine in a gym: the exercise (code or Portuguese name), its name and its base weight in kg (0 to 500). */
public record CreateMachineRequest(
        @NotBlank @Size(max = 60) String gym,
        @NotBlank @Size(max = 60) String exercise,
        @NotBlank @Size(max = 60) String name,
        @DecimalMin("0") @DecimalMax("500") double baseKg) {}
