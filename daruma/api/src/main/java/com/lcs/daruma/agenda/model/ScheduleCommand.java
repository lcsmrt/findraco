package com.lcs.daruma.agenda.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * An activity to schedule: weekly on {@code weekdays} from {@code from} (today when null), or once on {@code day} when
 * no weekday is given. {@code type} is the word the player used.
 */
public record ScheduleCommand(
        String name,
        String type,
        LocalTime start,
        int durationMinutes,
        Set<DayOfWeek> weekdays,
        @Nullable LocalDate day,
        @Nullable LocalDate from) {}
