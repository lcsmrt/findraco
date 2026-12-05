package com.lcs.daruma.score.response;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** A started night still without a record, and the instant its week closes. */
public record OpenNightResponse(LocalDate night, OffsetDateTime deadline) {}
