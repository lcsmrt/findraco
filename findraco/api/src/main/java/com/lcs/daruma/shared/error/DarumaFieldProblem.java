package com.lcs.daruma.shared.error;

import org.jspecify.annotations.Nullable;

/** One failed constraint of a 422 {@code validation-failed} problem; {@code code} is the constraint's simple name. */
public record DarumaFieldProblem(@Nullable String field, String code, String message) {}
