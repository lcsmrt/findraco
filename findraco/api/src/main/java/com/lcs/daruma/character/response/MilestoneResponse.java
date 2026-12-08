package com.lcs.daruma.character.response;

/** A streak milestone: {@code goodWeeks} good weeks in a row of a habit. */
public record MilestoneResponse(String habit, String label, int goodWeeks) {}
