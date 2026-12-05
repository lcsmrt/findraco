package com.lcs.daruma.score.model;

import com.lcs.daruma.night.model.NightFact;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Everything the engine reads: the stored facts, the nights that mean "now" in the player's zone, and
 * {@code now} itself, which decides which weeks have closed. {@code levelFloor} is the highest level ever reached.
 */
public record ScoreInput(
        List<NightFact> facts, LocalDate currentNight, LocalDate gameToday, ZonedDateTime now, int levelFloor) {}
