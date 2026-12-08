package com.lcs.daruma.training.response;

import java.util.List;

/** The days a plan call named, as they stand now. */
public record WeekPlanResponse(List<DayPlanResponse> days) {}
