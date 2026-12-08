package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

/**
 * Energia, Fadiga and Estresse, the status that moves in days. Energia follows measured sleep only; Fadiga is a daily
 * accumulator that the check-in corrects halfway; Estresse is what Lucas reports. Pure: facts in, values out.
 *
 * <p>A night is named by the date it starts and ends on the morning of the next one, so "the night before" a day is
 * the night dated the day before.
 */
public final class StatusEngine {

    static final int SERIES_DAYS = 120;
    private static final int STRESS_DAYS = 3;
    private static final String DIVERGENCE_NOTICE =
            "Seu relato diverge do sono registrado; a Energia segue o sono medido.";

    private StatusEngine() {}

    public static Status compute(
            LocalDate today,
            Map<LocalDate, NightScore> nights,
            Collection<CheckinInput> checkins,
            Collection<WorkoutInput> sessions,
            Rules rules) {
        Map<LocalDate, CheckinInput> checkinByDay = byDay(checkins);
        EnergiaState energia = energia(lastNightKnownOn(today, nights), nights, rules);
        FadigaSeries series = fadigaSeries(today, nights, checkinByDay, sessions, rules);
        double fadiga = series.on(today);
        CheckinInput todays = checkinByDay.get(today);
        boolean reportedHigh =
                todays != null && todays.fatigue() >= rules.visibility().reportedFatigueShownFrom();
        OptionalDouble estresse = estresse(today, checkinByDay);
        return new Status(
                energia,
                fadiga,
                fadiga >= rules.visibility().fadigaShownFrom() || reportedHigh,
                estresse,
                estresse.isPresent()
                        && estresse.getAsDouble() >= rules.visibility().estresseShownFrom(),
                notice(energia, todays),
                series);
    }

    /** The newest night that has ended by the end of {@code today}: yesterday's, or today's when it is recorded. */
    public static LocalDate lastNightKnownOn(LocalDate today, Map<LocalDate, NightScore> nights) {
        LocalDate yesterday = today.minusDays(1);
        return nights.containsKey(today) ? today : yesterday;
    }

    /** Energia with {@code firstRecordedNight} taken from the nights themselves. */
    public static EnergiaState energia(LocalDate lastNight, Map<LocalDate, NightScore> nights, Rules rules) {
        return energia(
                lastNight,
                nights,
                nights.keySet().stream().min(LocalDate::compareTo).orElse(null),
                rules);
    }

    /**
     * Energia from the 7 nights ending at {@code lastNight} and the 7 before them. A night without a record on or
     * after {@code firstRecordedNight} costs the mean debt of the recorded nights of those 14 (a forgotten night is
     * not a perfect one); before the first record it costs nothing. With no recorded night among the last 7, Energia
     * is "sem dados".
     */
    public static EnergiaState energia(
            LocalDate lastNight,
            Map<LocalDate, NightScore> nights,
            @Nullable LocalDate firstRecordedNight,
            Rules rules) {
        Rules.Energia r = rules.energia();
        int recentNights = r.olderFromNight() - 1;
        double recordedDebt = 0;
        int recordedInWindow = 0;
        int recordedRecent = 0;
        for (int back = 0; back < r.olderToNight(); back++) {
            NightScore night = nights.get(lastNight.minusDays(back));
            if (night != null) {
                recordedInWindow++;
                recordedDebt += debtHours(night, r);
                if (back < recentNights) {
                    recordedRecent++;
                }
            }
        }
        double mean = recordedInWindow == 0 ? 0 : recordedDebt / recordedInWindow;
        double recent = 0;
        double older = 0;
        int imputed = 0;
        for (int back = 0; back < r.olderToNight(); back++) {
            LocalDate date = lastNight.minusDays(back);
            NightScore night = nights.get(date);
            double debt;
            if (night != null) {
                debt = debtHours(night, r);
            } else if (firstRecordedNight != null && !date.isBefore(firstRecordedNight)) {
                debt = mean;
                if (mean > 0) {
                    imputed++;
                }
            } else {
                debt = 0;
            }
            if (back < recentNights) {
                recent += debt;
            } else {
                older += debt;
            }
        }
        if (recordedRecent == 0) {
            return new EnergiaState(OptionalDouble.empty(), 0, older, 0, EnergiaBand.SEM_DADOS, 0);
        }
        double value = 100
                - r.perHourOfDebt() * recent
                - r.perHourOfOlderDebt() * Math.max(0, older - r.olderThresholdHours());
        value = clamp(value);
        return new EnergiaState(OptionalDouble.of(value), recent, older, recordedRecent, band(value, rules), imputed);
    }

    private static double debtHours(NightScore night, Rules.Energia r) {
        return Math.max(0, r.needMinutes() - night.durationMinutes()) / 60.0;
    }

    private static EnergiaBand band(double energia, Rules rules) {
        if (energia >= rules.rendimento().energiaHighFrom()) {
            return EnergiaBand.ALTA;
        }
        return energia >= rules.rendimento().energiaMidFrom() ? EnergiaBand.MEDIA : EnergiaBand.BAIXA;
    }

    /**
     * Fadiga for each day from the first v1 record (at most 120 days back) to {@code today}: the previous day's value
     * times the recovery factor of the night before (less a bonus after a rest day), averaged with the reported
     * fatigue when the day has a check-in, plus the day's session load divided by 15.
     */
    public static FadigaSeries fadigaSeries(
            LocalDate today,
            Map<LocalDate, NightScore> nights,
            Map<LocalDate, CheckinInput> checkins,
            Collection<WorkoutInput> sessions,
            Rules rules) {
        Rules.Fadiga r = rules.fadiga();
        Map<LocalDate, Integer> loads = new HashMap<>();
        sessions.forEach(session -> loads.merge(session.day(), session.load(), Integer::sum));
        Map<LocalDate, Double> before = new TreeMap<>();
        Map<LocalDate, Double> after = new TreeMap<>();
        LocalDate first = firstRecordDay(today, nights, checkins, loads);
        if (first == null) {
            return new FadigaSeries(before, after);
        }
        double previous = 0;
        for (LocalDate day = first; !day.isAfter(today); day = day.plusDays(1)) {
            double recovery = recoveryFactor(nights.get(day.minusDays(1)), r);
            if (!loads.containsKey(day.minusDays(1))) {
                recovery -= r.restDayBonus();
            }
            double start = previous * recovery;
            CheckinInput checkin = checkins.get(day);
            if (checkin != null) {
                start = start * (1 - r.checkinWeight()) + reportedFatigue(checkin) * r.checkinWeight();
            }
            before.put(day, start);
            previous = clamp(start + loads.getOrDefault(day, 0) / r.loadDivisor());
            after.put(day, previous);
        }
        return new FadigaSeries(before, after);
    }

    private static LocalDate firstRecordDay(
            LocalDate today,
            Map<LocalDate, NightScore> nights,
            Map<LocalDate, CheckinInput> checkins,
            Map<LocalDate, Integer> loads) {
        LocalDate first = null;
        for (LocalDate night : nights.keySet()) {
            first = earliest(first, night.plusDays(1));
        }
        for (LocalDate day : checkins.keySet()) {
            first = earliest(first, day);
        }
        for (LocalDate day : loads.keySet()) {
            first = earliest(first, day);
        }
        if (first == null || first.isAfter(today)) {
            return null;
        }
        LocalDate floor = today.minusDays(SERIES_DAYS - 1L);
        return first.isBefore(floor) ? floor : first;
    }

    private static LocalDate earliest(LocalDate current, LocalDate candidate) {
        return current == null || candidate.isBefore(current) ? candidate : current;
    }

    private static double recoveryFactor(NightScore night, Rules.Fadiga r) {
        if (night == null) {
            return r.recoveryUnrecorded();
        }
        if (night.good()) {
            return r.recoveryGood();
        }
        return night.durationMinutes() >= r.shortNightMinutes() ? r.recoveryNotGood() : r.recoveryShort();
    }

    /** A 1-7 rating mapped to 0-100. */
    public static double reportedFatigue(CheckinInput checkin) {
        return scale(checkin.fatigue());
    }

    private static double scale(int rating) {
        return (rating - 1) * 100.0 / 6;
    }

    /** Mean of the stress ratings of the check-ins in the last 3 game days, mapped to 0-100; none without one. */
    public static OptionalDouble estresse(LocalDate today, Map<LocalDate, CheckinInput> checkins) {
        List<Double> values = new java.util.ArrayList<>();
        for (int back = 0; back < STRESS_DAYS; back++) {
            CheckinInput checkin = checkins.get(today.minusDays(back));
            if (checkin != null) {
                values.add(scale(checkin.stress()));
            }
        }
        return values.stream().mapToDouble(Double::doubleValue).average();
    }

    private static Optional<String> notice(EnergiaState energia, CheckinInput todays) {
        if (todays == null || energia.value().isEmpty()) {
            return Optional.empty();
        }
        double value = energia.value().getAsDouble();
        boolean feelsBad = todays.sleepQuality() >= 6 && value >= 70;
        boolean feelsGood = todays.sleepQuality() <= 2 && value < 40;
        return feelsBad || feelsGood ? Optional.of(DIVERGENCE_NOTICE) : Optional.empty();
    }

    /**
     * The rendimento of a session: the Energia and Fadiga bands multiplied, 0.9 while Privado de sono, 1.1 while
     * Descansado, capped. Energia and Fadiga are the values the session's day starts with, before its own load.
     */
    public static double rendimento(
            EnergiaState energia, double fadigaBefore, boolean privado, boolean descansado, Rules rules) {
        Rules.Rendimento r = rules.rendimento();
        double factor =
                switch (energia.band()) {
                    case SEM_DADOS, ALTA -> 1.0;
                    case MEDIA -> r.midBand();
                    case BAIXA -> r.lowBand();
                };
        if (fadigaBefore >= r.fadigaLowFrom()) {
            factor *= r.lowBand();
        } else if (fadigaBefore >= r.fadigaMidFrom()) {
            factor *= r.midBand();
        }
        if (privado) {
            factor *= r.privado();
        }
        if (descansado) {
            factor *= r.descansado();
        }
        return Math.min(r.cap(), factor);
    }

    static Map<LocalDate, CheckinInput> byDay(Collection<CheckinInput> checkins) {
        Map<LocalDate, CheckinInput> map = new HashMap<>();
        checkins.forEach(checkin -> map.put(checkin.day(), checkin));
        return map;
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }
}
