package com.lcs.daruma.checkin.model;

import com.lcs.daruma.night.model.NightSource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A check-in ready to store: four ratings from 1 (muito bem) to 7 (péssimo), the Hooper scale, so {@code sleepQuality}
 * is already converted from the told direction ({@link SleepQualityScale#toStored}), and the answers to "still?"
 * questions.
 */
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
