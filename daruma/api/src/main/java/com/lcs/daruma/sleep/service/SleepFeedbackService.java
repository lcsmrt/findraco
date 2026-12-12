package com.lcs.daruma.sleep.service;

import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.HabitWeek;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.WeekEngine;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import com.lcs.daruma.sleep.response.SleepWeekResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.OptionalDouble;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * Records a night and answers with what it changed: Energia before and after and the Sono week the night counts in.
 * It sits beside {@link SleepService}, which {@link CharacterService} depends on, so the write service cannot read the
 * character itself. Both views are read in the transaction of the write, so "after" sees the record; a replay of the
 * same idempotency key writes nothing and answers before = after.
 */
@Service
public class SleepFeedbackService {

    private final SleepService sleep;
    private final CharacterService character;
    private final Clock clock;

    public SleepFeedbackService(SleepService sleep, CharacterService character, Clock clock) {
        this.sleep = sleep;
        this.character = character;
        this.clock = clock;
    }

    @DarumaTransactional
    public SleepRecordedResponse recordNight(PlayerRef ref, RecordSleepCommand command) {
        return recordNight(ref, command, clock.instant());
    }

    @DarumaTransactional
    public SleepRecordedResponse recordNight(PlayerRef ref, RecordSleepCommand command, Instant now) {
        ZoneId zone = command.zone();
        String zoneHeader = zone == null ? null : zone.getId();
        CharacterView before = character.view(ref, zoneHeader, now);
        SleepRecordedResponse answer = sleep.record(ref, command, now);
        CharacterView after = character.view(ref, zoneHeader, now);
        return answer.withFeedback(energia(before), energia(after), sleepWeek(after, answer.night()));
    }

    private static @Nullable Integer energia(CharacterView view) {
        OptionalDouble value = view.state().status().energia().value();
        return value.isPresent() ? (int) Math.round(value.getAsDouble()) : null;
    }

    private static SleepWeekResponse sleepWeek(CharacterView view, LocalDate night) {
        HabitWeek week = view.state().weeks().week(Habit.SLEEP, WeekEngine.weekStartOf(night, Rules.CURRENT));
        return new SleepWeekResponse(week.weekStart(), week.count(), week.target(), week.good());
    }
}
