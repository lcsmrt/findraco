package com.lcs.daruma.character.response;

import java.time.LocalDate;

/** The question that was closed. */
public record DailyAnswerResponse(String habit, LocalDate day) {}
