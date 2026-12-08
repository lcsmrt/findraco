package com.lcs.daruma.character.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** An effective v1 night as the engine sees it: when it started, the instants, and the zone it is judged in. */
public record SleepNight(LocalDate night, Instant sleptAt, Instant wokeAt, int wakeFeeling, ZoneId zone) {}
