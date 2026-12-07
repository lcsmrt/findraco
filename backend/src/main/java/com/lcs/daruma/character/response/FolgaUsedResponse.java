package com.lcs.daruma.character.response;

import java.time.LocalDate;

/** A folga spent: the habit it counts for, the day and how many folgas of that habit are left. */
public record FolgaUsedResponse(String habit, String label, LocalDate day, int folgasLeft) {}
