package com.lcs.daruma.training.response;

import java.time.LocalDate;

/** The heaviest total load of one session day. */
public record ProgressPointResponse(LocalDate day, double kg) {}
