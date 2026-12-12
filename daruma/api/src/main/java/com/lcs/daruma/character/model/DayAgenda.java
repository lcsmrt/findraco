package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.List;

/**
 * A day on the agenda: the awake window (minutes from the day's midnight), what the blocks take of it, what is free
 * and how much the plan exceeds it. Overlaps count once, a block past the window counts only inside it, and an untimed
 * block counts its whole duration.
 */
public record DayAgenda(
        LocalDate day,
        int windowStartMinute,
        int windowEndMinute,
        int plannedMinutes,
        int freeMinutes,
        int overMinutes,
        List<AgendaBlock> blocks) {}
