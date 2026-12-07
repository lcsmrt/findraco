package com.lcs.daruma.sleep;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.sleep.model.SleepTimes;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

/** Which night two times of day belong to, and when the night began and ended. */
class SleepTimesTest {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    private static final Instant NOON_DEC_7 =
            ZonedDateTime.of(2026, 12, 7, 15, 0, 0, 0, SAO_PAULO).toInstant();
    private static final Instant EARLY_DEC_7 =
            ZonedDateTime.of(2026, 12, 7, 6, 0, 0, 0, SAO_PAULO).toInstant();

    private static ZonedDateTime at(int month, int day, int hour, int minute) {
        return ZonedDateTime.of(2026, month, day, hour, minute, 0, 0, SAO_PAULO);
    }

    @Test
    void withoutNightTakesLatestFinishedPairAndNoonSplitsNights() {
        // Slept 23:40, woke 07:10, asked at 15:00 on the 7th: this morning's wake, last evening's sleep, the 6th's
        // night.
        SleepTimes.Resolved evening =
                SleepTimes.resolve(null, LocalTime.of(23, 40), LocalTime.of(7, 10), NOON_DEC_7, SAO_PAULO);
        assertThat(evening.night()).isEqualTo(LocalDate.of(2026, 12, 6));
        assertThat(evening.sleptAt()).isEqualTo(at(12, 6, 23, 40));
        assertThat(evening.wokeAt()).isEqualTo(at(12, 7, 7, 10));

        // A sleep time before 12:00 belongs to the previous date's night.
        SleepTimes.Resolved afterMidnight =
                SleepTimes.resolve(null, LocalTime.of(1, 30), LocalTime.of(9, 0), NOON_DEC_7, SAO_PAULO);
        assertThat(afterMidnight.night()).isEqualTo(LocalDate.of(2026, 12, 6));
        assertThat(afterMidnight.sleptAt()).isEqualTo(at(12, 7, 1, 30));

        // At 06:00 today's 07:10 has not happened: the latest finished wake is yesterday's.
        SleepTimes.Resolved beforeWake =
                SleepTimes.resolve(null, LocalTime.of(23, 40), LocalTime.of(7, 10), EARLY_DEC_7, SAO_PAULO);
        assertThat(beforeWake.night()).isEqualTo(LocalDate.of(2026, 12, 5));
        assertThat(beforeWake.wokeAt()).isEqualTo(at(12, 6, 7, 10));

        // With a night named, the sleep time at or after 12:00 stays on that date, before 12:00 goes to the next.
        SleepTimes.Resolved named = SleepTimes.resolve(
                LocalDate.of(2026, 12, 3), LocalTime.of(23, 40), LocalTime.of(7, 10), NOON_DEC_7, SAO_PAULO);
        assertThat(named.sleptAt()).isEqualTo(at(12, 3, 23, 40));
        assertThat(named.wokeAt()).isEqualTo(at(12, 4, 7, 10));
        SleepTimes.Resolved namedAfterMidnight = SleepTimes.resolve(
                LocalDate.of(2026, 12, 3), LocalTime.of(0, 20), LocalTime.of(8, 0), NOON_DEC_7, SAO_PAULO);
        assertThat(namedAfterMidnight.night()).isEqualTo(LocalDate.of(2026, 12, 3));
        assertThat(namedAfterMidnight.sleptAt()).isEqualTo(at(12, 4, 0, 20));
        assertThat(namedAfterMidnight.wokeAt()).isEqualTo(at(12, 4, 8, 0));
        SleepTimes.Resolved noonStart = SleepTimes.resolve(
                LocalDate.of(2026, 12, 3), LocalTime.of(12, 0), LocalTime.of(20, 0), NOON_DEC_7, SAO_PAULO);
        assertThat(noonStart.sleptAt()).isEqualTo(at(12, 3, 12, 0));
    }
}
