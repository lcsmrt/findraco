package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.CharacterInput;
import com.lcs.daruma.character.model.CharacterState;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.Companion;
import com.lcs.daruma.character.model.Durations;
import com.lcs.daruma.character.model.EnergiaState;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.NightScore;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SettingsHistory;
import com.lcs.daruma.character.model.SleepNight;
import com.lcs.daruma.character.model.Status;
import com.lcs.daruma.character.model.StillQuestion;
import com.lcs.daruma.character.model.WeekEngine;
import com.lcs.daruma.checkin.response.CheckinResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Início: the companion in today's mood, Energia always, Fadiga and Estresse only when they are shown, the
 * active conditions, the "still?" questions due, what today holds, each habit's week and its maturity (the foci first).
 */
public record HomeResponse(
        int rulesVersion,
        LocalDate gameDay,
        CompanionResponse companion,
        EnergiaResponse energia,
        @Nullable ValueResponse fadiga,
        @Nullable ValueResponse estresse,
        @Nullable String notice,
        List<ConditionResponse> conditions,
        List<StillQuestionResponse> stillQuestions,
        TodayResponse today,
        List<HabitResponse> habits,
        List<AchievementResponse> achievements,
        List<HabitMaturityResponse> maturity,
        boolean canAddFocus,
        List<DailyQuestionResponse> questions) {

    private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm");

    public static HomeResponse of(CharacterView view, Map<String, String> routineNames) {
        CharacterInput input = view.input();
        CharacterState state = view.state();
        LocalDate today = input.today();
        Status status = state.status();
        WeekEngine weeks = state.weeks();
        LocalDate weekStart = WeekEngine.weekStartOf(today, Rules.CURRENT);
        TodayResponse todayResponse = today(view, routineNames);
        return new HomeResponse(
                state.rulesVersion(),
                today,
                new CompanionResponse(
                        view.animal().column(),
                        state.mood().name().toLowerCase(Locale.ROOT),
                        Companion.reason(state.mood(), status, state.achievements())
                                .orElse(null)),
                energia(status.energia()),
                status.fadigaShown() ? new ValueResponse((int) Math.round(status.fadiga())) : null,
                status.estresseShown() && status.estresse().isPresent()
                        ? new ValueResponse((int) Math.round(status.estresse().getAsDouble()))
                        : null,
                status.notice().orElse(null),
                state.conditions().stream().map(ConditionResponse::of).toList(),
                state.stillQuestions().stream().map(HomeResponse::still).toList(),
                todayResponse,
                Arrays.stream(Habit.values())
                        .map(habit -> HabitResponse.of(weeks, habit, weeks.week(habit, weekStart), true))
                        .toList(),
                state.achievements().stream().map(AchievementResponse::of).toList(),
                HabitMaturityResponse.of(state.maturity(), state.foci()),
                state.canAddFocus(),
                questions(view, todayResponse, routineNames));
    }

    /** The sleep question is prefilled with the last bedtime and the wake target (the last wake time without one). */
    private static List<DailyQuestionResponse> questions(
            CharacterView view, TodayResponse today, Map<String, String> routineNames) {
        CharacterState state = view.state();
        String woke = today.wakeTarget() != null
                ? today.wakeTarget()
                : state.nights().entrySet().stream()
                        .max(Map.Entry.comparingByKey())
                        .map(latest -> clock(
                                latest.getValue().night().wokeAt(),
                                latest.getValue().night().zone()))
                        .orElse(null);
        return state.questions().stream()
                .map(question -> question.habit() == Habit.SLEEP
                        ? DailyQuestionResponse.of(
                                question, view.input().today(), routineNames, today.lastSleptAt(), woke)
                        : DailyQuestionResponse.of(question, view.input().today(), routineNames, null, null))
                .toList();
    }

    private static TodayResponse today(CharacterView view, Map<String, String> routineNames) {
        CharacterInput input = view.input();
        CharacterState state = view.state();
        LocalDate today = input.today();
        LocalDate expected = today.minusDays(1);
        LocalTime wakeTarget = new SettingsHistory(input.settings(), Rules.CURRENT).wakeTarget(today);
        List<String> routines = input.plans().get(today);
        String routine = routines == null ? null : routines.get(0);
        return new TodayResponse(
                expected,
                !state.nights().isEmpty() || !input.legacyNights().isEmpty(),
                night(state.nights().get(expected)),
                input.checkins().stream()
                        .filter(c -> c.day().equals(today))
                        .findFirst()
                        .map(CheckinResponse::of)
                        .orElse(null),
                wakeTarget == null ? null : wakeTarget.format(HOUR_MINUTE),
                state.nights().entrySet().stream()
                        .max(Map.Entry.comparingByKey())
                        .map(latest -> clock(
                                latest.getValue().night().sleptAt(),
                                latest.getValue().night().zone()))
                        .orElse(null),
                routine == null
                        ? null
                        : new PlannedRoutineResponse(routine, routineNames.getOrDefault(routine, routine)),
                (int) input.sessions().stream()
                        .filter(s -> s.day().equals(today))
                        .count(),
                input.readings().stream()
                        .filter(r -> r.day().equals(today))
                        .mapToInt(r -> r.pages())
                        .sum());
    }

    private static @Nullable TodayNightResponse night(@Nullable NightScore score) {
        if (score == null) {
            return null;
        }
        SleepNight night = score.night();
        return new TodayNightResponse(
                night.night(),
                score.points(),
                score.good(),
                clock(night.sleptAt(), night.zone()),
                clock(night.wokeAt(), night.zone()),
                night.wakeFeeling());
    }

    private static String clock(Instant instant, ZoneId zone) {
        return instant.atZone(zone).toLocalTime().format(HOUR_MINUTE);
    }

    private static StillQuestionResponse still(StillQuestion question) {
        return new StillQuestionResponse(question.condition(), question.muscleGroup(), question.text());
    }

    private static EnergiaResponse energia(EnergiaState energia) {
        String band = energia.band().name().toLowerCase(Locale.ROOT);
        if (energia.value().isEmpty()) {
            return new EnergiaResponse(null, band, "Nenhuma noite registrada nos últimos 7 dias.");
        }
        String reason = energia.debtLast7Hours() <= 0 && energia.debtOlderHours() <= 0
                ? "Sono em dia nas últimas noites."
                : "Faltaram " + Durations.hoursAndMinutes(energia.debtLast7Hours()) + " de sono nas últimas 7 noites"
                        + (energia.debtOlderHours() > 0
                                ? " e " + Durations.hoursAndMinutes(energia.debtOlderHours()) + " nas 7 antes delas"
                                : "")
                        + ".";
        if (energia.imputedNights() > 0) {
            boolean one = energia.imputedNights() == 1;
            reason += " (" + energia.imputedNights()
                    + (one ? " noite sem registro contada" : " noites sem registro contadas") + " pela sua média)";
        }
        return new EnergiaResponse((int) Math.round(energia.value().getAsDouble()), band, reason);
    }
}
