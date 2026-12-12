package com.lcs.daruma.character.response;

import com.lcs.daruma.agenda.response.DayAgendaResponse;
import com.lcs.daruma.character.model.AgendaEngine;
import com.lcs.daruma.character.model.CharacterInput;
import com.lcs.daruma.character.model.CharacterState;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.HabitWeek;
import com.lcs.daruma.character.model.LegacyNightInput;
import com.lcs.daruma.character.model.NightScore;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SettingsHistory;
import com.lcs.daruma.character.model.WeekEngine;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import org.jspecify.annotations.Nullable;

/**
 * Semana: the seven days of the week that starts on {@code start} (agenda, wake target, what was done), each habit
 * against its target, the suggestions and a summary: the week that is ending while the game day is the week's last day
 * (then {@code sundayNote} is set, and {@code isSunday} is true: the names are the contract's, kept from when the week
 * ended on Sunday), else the last closed week. A v1 night hides the v0 night of its date.
 */
public record WeekResponse(
        int rulesVersion,
        LocalDate gameDay,
        LocalDate start,
        boolean current,
        boolean isSunday,
        @Nullable String sundayNote,
        List<WeekDayResponse> days,
        List<HabitResponse> habits,
        List<String> suggestions,
        @Nullable WeekSummaryResponse summary) {

    public static final String SUNDAY_NOTE = "Domingo começa uma semana nova.";

    private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm");

    public static WeekResponse of(CharacterView view, @Nullable LocalDate requestedStart) {
        CharacterInput input = view.input();
        CharacterState state = view.state();
        LocalDate today = input.today();
        LocalDate weekStart = WeekEngine.weekStartOf(requestedStart != null ? requestedStart : today, Rules.CURRENT);
        boolean sunday =
                today.equals(WeekEngine.weekStartOf(today, Rules.CURRENT).plusDays(6));
        boolean current = weekStart.equals(WeekEngine.weekStartOf(today, Rules.CURRENT));
        SettingsHistory settings = new SettingsHistory(input.settings(), Rules.CURRENT);
        WeekEngine weeks = state.weeks();
        List<WeekDayResponse> days = new ArrayList<>();
        for (int offset = 0; offset < 7; offset++) {
            days.add(day(view, settings, weekStart.plusDays(offset)));
        }
        return new WeekResponse(
                state.rulesVersion(),
                today,
                weekStart,
                current,
                sunday,
                sunday && current ? SUNDAY_NOTE : null,
                days,
                habits(weeks, weekStart, current),
                current ? state.suggestions() : List.of(),
                summary(view, summaryWeekStart(today, weekStart, sunday)));
    }

    private static List<HabitResponse> habits(WeekEngine weeks, LocalDate weekStart, boolean current) {
        return Arrays.stream(Habit.values())
                .map(habit -> HabitResponse.of(weeks, habit, weeks.week(habit, weekStart), current))
                .toList();
    }

    /** The week the summary is about: the current week leads with the ending or last closed one; a closed week with itself; a future week with none. */
    private static @Nullable LocalDate summaryWeekStart(LocalDate today, LocalDate weekStart, boolean sunday) {
        LocalDate currentWeekStart = WeekEngine.weekStartOf(today, Rules.CURRENT);
        if (weekStart.equals(currentWeekStart)) {
            return sunday ? currentWeekStart : currentWeekStart.minusWeeks(1);
        }
        return weekStart.isBefore(currentWeekStart) ? weekStart : null;
    }

    private static WeekDayResponse day(CharacterView view, SettingsHistory settings, LocalDate date) {
        CharacterInput input = view.input();
        CharacterState state = view.state();
        LocalTime wake = settings.inForce(date).wake().get(date.getDayOfWeek());
        NightScore night = state.nights().get(date);
        OptionalInt drift = state.wakeDriftMinutes().getOrDefault(date, OptionalInt.empty());
        LocalDate weekStart = WeekEngine.weekStartOf(date, Rules.CURRENT);
        return new WeekDayResponse(
                date,
                AgendaEngine.routinesOn(input.agenda(), date).stream()
                        .findFirst()
                        .orElse(null),
                wake == null ? null : wake.format(HOUR_MINUTE),
                night == null ? null : dayNight(night, drift, settings),
                state.legacyNights().stream()
                        .filter(legacy -> legacy.night().equals(date))
                        .findFirst()
                        .map(WeekResponse::legacy)
                        .orElse(null),
                input.checkins().stream().anyMatch(c -> c.day().equals(date)),
                (int) input.sessions().stream()
                        .filter(s -> s.day().equals(date))
                        .count(),
                input.readings().stream()
                        .filter(r -> r.day().equals(date))
                        .mapToInt(r -> r.pages())
                        .sum(),
                Arrays.stream(Habit.values())
                        .filter(habit -> state.weeks()
                                .week(habit, weekStart)
                                .fundedFolgaDays()
                                .contains(date))
                        .map(habit -> habit.name().toLowerCase(Locale.ROOT))
                        .toList(),
                DayAgendaResponse.of(AgendaEngine.dayOf(input, settings, date)));
    }

    private static DayNightResponse dayNight(NightScore night, OptionalInt drift, SettingsHistory settings) {
        ZonedDateTime woke = night.night().wokeAt().atZone(night.night().zone());
        LocalTime target = settings.wakeTarget(woke.toLocalDate());
        return new DayNightResponse(
                night.points(),
                night.good(),
                drift.isPresent() ? drift.getAsInt() : null,
                woke.toLocalTime().format(HOUR_MINUTE),
                target == null ? null : target.format(HOUR_MINUTE));
    }

    private static LegacyNightResponse legacy(LegacyNightInput legacy) {
        return new LegacyNightResponse(legacy.result());
    }

    private static @Nullable WeekSummaryResponse summary(CharacterView view, @Nullable LocalDate weekStart) {
        if (weekStart == null) {
            return null;
        }
        CharacterInput input = view.input();
        CharacterState state = view.state();
        LocalDate weekEnd = weekStart.plusDays(6);
        boolean anyRecord = state.nights().keySet().stream().anyMatch(d -> !d.isAfter(weekEnd))
                || input.checkins().stream().anyMatch(c -> !c.day().isAfter(weekEnd))
                || input.sessions().stream().anyMatch(s -> !s.day().isAfter(weekEnd))
                || input.readings().stream().anyMatch(r -> !r.day().isAfter(weekEnd));
        if (!anyRecord) {
            return null;
        }
        WeekEngine weeks = state.weeks();
        List<HabitWeek> judged =
                Arrays.stream(Habit.values()).map(h -> weeks.week(h, weekStart)).toList();
        return new WeekSummaryResponse(
                weekStart,
                judged.get(0).closed(),
                habits(
                        weeks,
                        weekStart,
                        weekStart.equals(WeekEngine.weekStartOf(view.input().today(), Rules.CURRENT))),
                weeks.milestones().stream()
                        .filter(m -> m.weekStart().equals(weekStart))
                        .map(m -> new MilestoneResponse(
                                m.habit().name().toLowerCase(Locale.ROOT),
                                m.habit().label(),
                                m.goodWeeks()))
                        .toList(),
                state.records().stream()
                        .filter(r -> !r.date().isBefore(weekStart) && !r.date().isAfter(weekEnd))
                        .map(RecordResponse::of)
                        .toList());
    }
}
