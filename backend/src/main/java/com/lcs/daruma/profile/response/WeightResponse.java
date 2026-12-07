package com.lcs.daruma.profile.response;

import java.time.LocalDate;

/** A body weight recorded for a day. */
public record WeightResponse(LocalDate day, double kg) {}
