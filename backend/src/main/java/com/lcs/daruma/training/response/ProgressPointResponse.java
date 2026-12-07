package com.lcs.daruma.training.response;

import java.time.LocalDate;

/** The best e1RM of one session day. */
public record ProgressPointResponse(LocalDate day, double e1rm) {}
