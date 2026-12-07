package com.lcs.daruma.character.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

/** The rule-based suggestions of Semana, S1 to S6 in order, each emitted when its condition holds. */
public final class Suggestions {

    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");
    private static final double DRIFT_LIMIT_MINUTES = 60;
    private static final double HIGH_FADIGA = 70;
    private static final double LOW_ENERGIA = 40;

    private Suggestions() {}

    public static List<String> of(
            LocalDate today,
            Status status,
            List<Condition> conditions,
            HabitWeek training,
            HabitWeek reading,
            List<LocalDate> sessionDays,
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
                                + condition.endsOn().format(DAY) + ".");
            }
        }
        LocalDate sunday = training.weekStart().plusDays(6);
        List<DayOfWeek> freeDays = new ArrayList<>();
        for (LocalDate day = today; !day.isAfter(sunday); day = day.plusDays(1)) {
            if (!sessionDays.contains(day)) {
                freeDays.add(day.getDayOfWeek());
            }
        }
        int missingTraining = training.target() - training.count();
        if (missingTraining > 0 && !freeDays.isEmpty()) {
            String days = freeDays.stream()
                    .map(d -> d.getDisplayName(TextStyle.FULL, PT_BR))
                    .collect(Collectors.joining(", "));
            suggestions.add((missingTraining == 1 ? "Falta 1 treino" : "Faltam " + missingTraining + " treinos")
                    + " para a meta; dias livres: " + days + ".");
        }
        int missingReading = reading.target() - reading.count();
        if (missingReading > 0 && !today.isAfter(sunday)) {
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
