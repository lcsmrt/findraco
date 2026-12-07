package com.lcs.daruma.checkin.model;

import com.lcs.daruma.night.model.NightSource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** A check-in as told: four ratings from 1 (muito bem) to 7 (péssimo) and the answers to "still?" questions. */
public record RecordCheckinCommand(
        @Nullable LocalDate day,
        int sleepQuality,
        int stress,
        int fatigue,
        int soreness,
        List<StillAnswer> answers,
        @Nullable String idempotencyKey,
        @Nullable ZoneId zone,
        NightSource source) {}
