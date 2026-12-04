package com.lcs.daruma.score.response;

import java.time.LocalDate;
import java.util.List;

/** The current week: its seven nights, the nights done and the goal (scaled for pauses). */
public record WeekResponse(LocalDate start, List<WeekNightResponse> nights, int done, int goal) {}
