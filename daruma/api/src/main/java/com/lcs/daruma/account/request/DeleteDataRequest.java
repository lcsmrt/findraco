package com.lcs.daruma.account.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Deleting every Daruma row of the player is confirmed by typing {@code APAGAR}; anything else deletes nothing. */
public record DeleteDataRequest(@NotNull @Size(max = 32) String confirmation) {}
