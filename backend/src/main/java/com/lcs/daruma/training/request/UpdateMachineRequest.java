package com.lcs.daruma.training.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A machine renamed and its base weight changed (0 to 500 kg); past sets keep the base they were recorded with. */
public record UpdateMachineRequest(
        @NotBlank @Size(max = 60) String name,
        @DecimalMin("0") @DecimalMax("500") double baseKg) {}
