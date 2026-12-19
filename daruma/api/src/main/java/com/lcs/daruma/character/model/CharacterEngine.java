package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Kg;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.TreeMap;

/**
 * The single entry point of the pure character engine: facts in, one derived state out, nothing stored. v0 nights are
 * legacy: they are carried for display and score nothing, and a v1 night of the same date hides the legacy one.
 */
public final class CharacterEngine {

    /** How far back an achievement still lifts the companion. */
    private static final int ACHIEVEMENT_DAYS = 1;

    private CharacterEngine() {}

    public static CharacterState compute(CharacterInput input, Rules rules) {
        LocalDate today = input.today();
        Map<LocalDate, NightScore> nights = NightScoring.scoreAll(input.sleep(), rules);
        Map<LocalDate, CheckinInput> checkins = new HashMap<>();
        input.checkins().forEach(checkin -> checkins.put(checkin.day(), checkin));
        Status status = StatusEngine.compute(today, nights, input.checkins(), input.sessions(), rules);
        ConditionEngine conditionEngine = ConditionEngine.of(
                today, nights, status.fadigaSeries(), input.sessions(), input.checkins(), input.answers(), rules);
        List<Condition> conditions = conditionEngine.active();

        AttributeEngine attributes = new AttributeEngine(
                nights,
                input.sessions(),
                input.readings(),
                input.books(),
                input.weights(),
                input.vo2max(),
                input.profile(),
                rules);
        SettingsHistory settings = new SettingsHistory(input.settings(), rules);
        WeekEngine weeks = new WeekEngine(
                today,
                firstRecordDay(input, nights),
                nights,
                input.sessions(),
                input.readings(),
                input.folgas(),
                settings,
                rules);

        MaturityEngine maturity = new MaturityEngine(today, nights, input.sessions(), input.readings(), weeks, rules);

        List<Habit> foci = FocusEngine.foci(input.focus(), maturity);

        List<PersonalRecord> records = attributes.records(today);
        List<ExerciseEvolution> evolution = new EvolutionEngine(input.sessions(), input.weights()).lines(today);
        List<Achievement> achievements = achievements(today, weeks, records, attributes.records(today.minusDays(2)));
        Map<LocalDate, OptionalInt> drift = new TreeMap<>();
        nights.values().forEach(n -> drift.put(n.night().night(), NightScoring.wakeDrift(n.night(), settings)));

        return new CharacterState(
                rules.version(),
                nights,
                drift,
                input.legacyNights().stream()
                        .filter(legacy -> !nights.containsKey(legacy.night()))
                        .toList(),
                status,
                conditionEngine,
                conditions,
                conditionEngine.stillQuestions(today),
                attributes.vigor(today),
                attributes.forca(today),
                attributes.resistencia(today),
                attributes.sabedoria(today),
                records,
                attributes.monthlySeries(today),
                attributes.progression(),
                evolution,
                EvolutionEngine.recentRecords(evolution),
                weeks,
                rendimentos(input, nights, status, conditionEngine, rules),
                achievements,
                Companion.mood(status, conditions, achievements),
                suggestions(input, weeks, status, conditions, drift, rules),
                maturity.all(),
                foci,
                FocusEngine.canAddFocus(foci, maturity),
                DailyQuestions.open(input, nights, rules));
    }

    private static LocalDate firstRecordDay(CharacterInput input, Map<LocalDate, NightScore> nights) {
        List<LocalDate> days = new ArrayList<>(nights.keySet());
        input.checkins().forEach(c -> days.add(c.day()));
        input.sessions().forEach(s -> days.add(s.day()));
        input.readings().forEach(r -> days.add(r.day()));
        input.folgas().forEach(f -> days.add(f.day()));
        return days.stream().min(LocalDate::compareTo).orElse(null);
    }

    private static Map<String, Double> rendimentos(
            CharacterInput input,
            Map<LocalDate, NightScore> nights,
            Status status,
            ConditionEngine conditions,
            Rules rules) {
        Map<String, Double> byKey = new HashMap<>();
        // Found once: looking it up for every session made Início quadratic in the years of records.
        LocalDate firstRecordedNight =
                nights.keySet().stream().min(LocalDate::compareTo).orElse(null);
        for (WorkoutInput session : input.sessions()) {
            LocalDate day = session.day();
            LocalDate lastNight =
                    day.equals(input.today()) ? StatusEngine.lastNightKnownOn(day, nights) : day.minusDays(1);
            EnergiaState energia = StatusEngine.energia(lastNight, nights, firstRecordedNight, rules);
            byKey.put(
                    session.key(),
                    StatusEngine.rendimento(
                            energia,
                            status.fadigaSeries().beforeOn(day),
                            conditions.privadoOn(day),
                            conditions.descansadoOn(day),
                            rules));
        }
        return byKey;
    }

    private static List<Achievement> achievements(
            LocalDate today, WeekEngine weeks, List<PersonalRecord> records, List<PersonalRecord> before) {
        LocalDate since = today.minusDays(ACHIEVEMENT_DAYS);
        List<Achievement> achievements = new ArrayList<>();
        for (Habit habit : Habit.values()) {
            for (HabitWeek week : weeks.weeksOf(habit)) {
                LocalDate closedOn = week.weekStart().plusWeeks(1);
                if (week.closed() && week.good() && !closedOn.isBefore(since)) {
                    achievements.add(new Achievement(
                            AchievementKind.GOOD_WEEK,
                            "Semana de "
                                    + "%02d/%02d"
                                            .formatted(
                                                    week.weekStart().getDayOfMonth(),
                                                    week.weekStart().getMonthValue())
                                    + ": boa de " + habit.label(),
                            closedOn));
                }
            }
        }
        for (Milestone milestone : weeks.milestones()) {
            LocalDate closedOn = milestone.weekStart().plusWeeks(1);
            if (!closedOn.isBefore(since)) {
                achievements.add(new Achievement(
                        AchievementKind.STREAK_MILESTONE,
                        milestone.goodWeeks() + " semanas boas seguidas de "
                                + milestone.habit().label() + ".",
                        closedOn));
            }
        }
        Map<String, PersonalRecord> previous = new HashMap<>();
        before.forEach(record -> previous.put(recordKey(record), record));
        for (PersonalRecord record : records) {
            PersonalRecord old = previous.get(recordKey(record));
            // The good-night run grows nightly while it lasts; good weeks and streak milestones celebrate it instead.
            if (record.kind() != RecordKind.GOOD_NIGHT_RUN
                    && old != null
                    && AttributeEngine.heavier(record.value(), record.reps(), old.value(), old.reps())
                    && !record.date().isBefore(since)) {
                achievements.add(new Achievement(AchievementKind.RECORD, recordText(record), record.date()));
            }
        }
        return achievements;
    }

    private static String recordKey(PersonalRecord record) {
        return record.kind() + "|" + record.exercise() + "|" + record.gym() + "|" + record.machine() + "|"
                + record.unilateral();
    }

    private static String recordText(PersonalRecord record) {
        return switch (record.kind()) {
            case HEAVIEST_SET ->
                "Recorde em " + record.exercise().displayName() + ": " + Kg.format(record.value()) + " kg × "
                        + record.reps() + ".";
            case GOOD_NIGHT_RUN -> "Recorde: " + Math.round(record.value()) + " boas noites seguidas.";
            case PAGES_IN_A_DAY -> "Recorde: " + Math.round(record.value()) + " páginas em um dia.";
        };
    }

    private static List<String> suggestions(
            CharacterInput input,
            WeekEngine weeks,
            Status status,
            List<Condition> conditions,
            Map<LocalDate, OptionalInt> drift,
            Rules rules) {
        LocalDate weekStart = WeekEngine.weekStartOf(input.today(), rules);
        OptionalDouble meanDrift = drift.entrySet().stream()
                .filter(e -> !e.getKey().isBefore(weekStart) && e.getValue().isPresent())
                .mapToDouble(e -> Math.abs(e.getValue().getAsInt()))
                .average();
        return Suggestions.of(
                input.today(),
                status,
                conditions,
                weeks.week(Habit.TRAINING, weekStart),
                weeks.week(Habit.READING, weekStart),
                input.sessions().stream().map(WorkoutInput::day).toList(),
                input.plans(),
                meanDrift);
    }
}
