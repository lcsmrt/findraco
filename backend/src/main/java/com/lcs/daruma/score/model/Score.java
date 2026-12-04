package com.lcs.daruma.score.model;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * The character derived from facts: XP, level and progress to the next, HP, the current week and the open nights
 * still waiting for a record.
 */
public record Score(
        int xp, int level, int xpIntoLevel, int xpForNextLevel, int hp, Week week, List<OpenNight> openNights) {

    /** The week of "today": its seven nights, the nights {@code done} and the {@code goal} scaled for pauses. */
    public record Week(LocalDate start, List<WeekNight> nights, int done, int goal) {}

    public record WeekNight(LocalDate night, NightState state) {}

    /** A started, unpaused night with no fact whose week is still open, and the instant that week closes. */
    public record OpenNight(LocalDate night, ZonedDateTime deadline) {}
}
