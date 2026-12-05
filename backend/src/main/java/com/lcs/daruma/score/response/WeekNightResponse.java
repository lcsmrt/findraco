package com.lcs.daruma.score.response;

import com.lcs.daruma.score.model.NightState;
import java.time.LocalDate;

/** One of the seven nights of the week and how it reads. */
public record WeekNightResponse(LocalDate night, NightState state) {}
