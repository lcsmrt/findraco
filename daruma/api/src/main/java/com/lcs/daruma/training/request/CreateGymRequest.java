package com.lcs.daruma.training.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Creates a gym by name (1 to 60 characters); one that already has the name (ignoring case) is answered as it is. */
public record CreateGymRequest(@NotBlank @Size(max = 60) String name) {}
