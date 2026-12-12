package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;

/** The rule-based suggestions of Semana, S1 to S6 in order, each emitted when its condition holds. */
public final class Suggestions {

    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final double DRIFT_LIMIT_MINUTES = 60;
    private static final double HIGH_FADIGA = 70;
    private static final double LOW_ENERGIA = 40;

    private Suggestions() {}

    /** The weekday as three letters, "seg", "sáb". */
    private static String shortDay(LocalDate day) {
        return day.getDayOfWeek().getDisplayName(TextStyle.SHORT, PT_BR).replace(".", "");
    }

    public static List<String> of(
            LocalDate today,
            Status status,
            List<Condition> conditions,
            HabitWeek training,
            HabitWeek reading,
            List<LocalDate> sessionDays,
            Map<LocalDate, List<String>> plans,
            OptionalDouble meanWakeDrift) {
        List<String> suggestions = new ArrayList<>();
        if (status.fadiga() >= HIGH_FADIGA) {
            suggestions.add("Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono.");
        }
        if (status.energia().value().isPresent() && status.energia().value().getAsDouble() < LOW_ENERGIA) {
            suggestions.add("Energia baixa: mire 8 h de sono nas próximas noites.");
        }
        for (Condition condition : conditions) {
            if (condition.code() == ConditionCode.DOR_MUSCULAR) {
                suggestions.add(
                        "Evite treinar " + condition.muscleGroup().label().toLowerCase(PT_BR) + " até "
                                + RelativeDay.of(condition.endsOn(), today) + ".");
            }
        }
        LocalDate weekEnd = training.weekStart().plusDays(6);
        List<String> planned = new ArrayList<>();
        List<String> free = new ArrayList<>();
        for (LocalDate day = today; !day.isAfter(weekEnd); day = day.plusDays(1)) {
            if (sessionDays.contains(day)) {
                continue;
            }
            (plans.containsKey(day) ? planned : free).add(shortDay(day));
        }
        int missingTraining = training.target() - training.count();
        if (missingTraining > 0 && !(planned.isEmpty() && free.isEmpty())) {
            String line = missingTraining == 1 ? "Falta 1 treino" : "Faltam " + missingTraining + " treinos";
            line += " para a meta";
            if (!planned.isEmpty()) {
                line += ": planejados " + String.join(", ", planned);
            }
            if (planned.size() < missingTraining && !free.isEmpty()) {
                line += "; dias livres " + String.join(", ", free);
            }
            suggestions.add(line + ".");
        }
        int missingReading = reading.target() - reading.count();
        if (missingReading > 0 && !today.isAfter(weekEnd)) {
            suggestions.add((missingReading == 1 ? "Falta 1 dia" : "Faltam " + missingReading + " dias")
                    + " de leitura para a meta.");
        }
        if (meanWakeDrift.isPresent() && meanWakeDrift.getAsDouble() > DRIFT_LIMIT_MINUTES) {
            suggestions.add("Seu despertar variou " + Math.round(meanWakeDrift.getAsDouble())
                    + " min em média; regularidade é o que mais pesa no sono.");
        }
        return suggestions;
    }
}
