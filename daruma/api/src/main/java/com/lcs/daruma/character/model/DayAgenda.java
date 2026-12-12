package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A day on the agenda, over its 24 hours: what the blocks take of it (overlaps count once, a block that crosses
 * midnight counts only its part of the day, an untimed block its whole duration), what is free and how much the plan
 * exceeds it. {@code freeMinutes} is null on a past day, and counts from now on today; {@code clash} says two timed
 * blocks overlap.
 */
public record DayAgenda(
        LocalDate day,
        int plannedMinutes,
        @Nullable Integer freeMinutes,
        int overMinutes,
        boolean clash,
        List<AgendaBlock> blocks) {}
