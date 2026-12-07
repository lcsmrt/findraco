package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.checkin.response.CheckinResponse;
import com.lcs.daruma.profile.response.ProfileResponse;
import com.lcs.daruma.profile.response.TargetsResponse;
import com.lcs.daruma.profile.response.Vo2maxResponse;
import com.lcs.daruma.profile.response.WeightResponse;
import com.lcs.daruma.reading.response.BookResponse;
import com.lcs.daruma.reading.response.ReadingRecordedResponse;
import com.lcs.daruma.score.response.CharacterResponse;
import com.lcs.daruma.score.response.OpenNightResponse;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import com.lcs.daruma.training.response.WeekPlanResponse;
import com.lcs.daruma.training.response.WorkoutRecordedResponse;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The fixed templates Claude's replies are narrated with: values in, text out, never free text. Pure Portuguese
 * formatting, written by hand because the weekday abbreviations of the spec ("sex 11", "seg 14/12 23h59") are not the
 * JDK's.
 */
public final class DarumaNarration {

    private static final Map<DayOfWeek, String> DAYS = Map.of(
            DayOfWeek.MONDAY, "seg",
            DayOfWeek.TUESDAY, "ter",
            DayOfWeek.WEDNESDAY, "qua",
            DayOfWeek.THURSDAY, "qui",
            DayOfWeek.FRIDAY, "sex",
            DayOfWeek.SATURDAY, "sáb",
            DayOfWeek.SUNDAY, "dom");

    private DarumaNarration() {}

    static String dayAndMonth(LocalDate date) {
        return "%02d/%02d".formatted(date.getDayOfMonth(), date.getMonthValue());
    }

    /** A number with one decimal and the Brazilian comma. */
    static String decimal(double value) {
        return "%.1f".formatted(value).replace('.', ',');
    }

    /** A recorded night: its length, the points it earned, whether it is good, the regularity and the wake drift. */
    public static String sleep(SleepRecordedResponse sleep) {
        List<String> earned = new ArrayList<>();
        if (sleep.points().duration()) {
            earned.add("duração");
        }
        if (sleep.points().timing()) {
            earned.add("horário");
        }
        if (sleep.points().regularity()) {
            earned.add("regularidade");
        }
        String regularity = sleep.sri() != null ? "regularidade (SRI) " + decimal(sleep.sri()) : sleep.regularityNote();
        String text = "Noite de " + dayAndMonth(sleep.night()) + " registrada: "
                + "%dh%02d".formatted(sleep.durationMinutes() / 60, sleep.durationMinutes() % 60) + " de sono, "
                + sleep.points().total() + " de 3 pontos"
                + (earned.isEmpty() ? "" : " (" + String.join(", ", earned) + ")") + ", "
                + (sleep.good() ? "noite boa" : "noite fraca") + "; " + regularity + ".";
        if (sleep.wakeDriftMinutes() == null) {
            return text;
        }
        int drift = sleep.wakeDriftMinutes();
        return text + " Despertar "
                + (drift == 0
                        ? "no horário da meta"
                        : Math.abs(drift) + " min " + (drift > 0 ? "depois" : "antes") + " da meta")
                + ".";
    }

    /** A check-in stored for its day. */
    public static String checkin(CheckinResponse checkin) {
        return "Check-in de " + dayAndMonth(checkin.day()) + " registrado: sono " + checkin.sleepQuality()
                + ", estresse " + checkin.stress() + ", fadiga " + checkin.fatigue() + ", dor " + checkin.soreness()
                + " (1 é muito bem, 7 é péssimo).";
    }

    /** A gym stored with its base weights. */
    public static String gym(GymResponse gym) {
        String equipment = gym.equipment().isEmpty()
                ? "sem equipamentos"
                : gym.equipment().stream()
                        .map(item -> item.exercise() + " " + decimal(item.baseKg()) + " kg")
                        .collect(Collectors.joining(", "));
        return "Academia " + gym.name() + " salva: " + equipment + ".";
    }

    /** A routine stored. */
    public static String routine(RoutineResponse routine) {
        return "Rotina " + routine.code() + " (" + routine.name() + ") salva: "
                + routine.items().stream()
                        .map(item -> item.exercise() + " " + item.targetSets() + "x" + item.targetReps())
                        .collect(Collectors.joining(", "))
                + ".";
    }

    /** The days a plan call named. */
    public static String weekPlan(WeekPlanResponse plan) {
        return "Plano salvo: "
                + plan.days().stream()
                        .map(day -> DAYS.get(day.day().getDayOfWeek()) + " " + dayAndMonth(day.day()) + " "
                                + (day.routine() == null ? "sem rotina" : "rotina " + day.routine()))
                        .collect(Collectors.joining(", "))
                + ".";
    }

    /** A workout stored: where, how long, how hard, its load and the key that corrects it. */
    public static String workout(WorkoutRecordedResponse workout) {
        return "Treino de " + dayAndMonth(workout.day()) + " registrado em " + workout.gym() + ": "
                + workout.minutes() + " min, esforço " + workout.effort() + ", carga " + workout.load() + ", "
                + workout.sets().size() + (workout.sets().size() == 1 ? " exercício" : " exercícios")
                + ". Para corrigir essa sessão, mande de novo com a sessão " + workout.sessionKey() + ".";
    }

    /** A book stored. */
    public static String book(BookResponse book) {
        return "Livro \"" + book.title() + "\" (" + book.author() + ", " + book.totalPages() + " páginas) salvo com o "
                + "id " + book.id() + ".";
    }

    /** A reading stored: the day, the book, the pages and the key that corrects it. */
    public static String reading(ReadingRecordedResponse reading) {
        return "Leitura de " + dayAndMonth(reading.day()) + " registrada: " + reading.pages()
                + (reading.pages() == 1 ? " página" : " páginas") + " de \"" + reading.title()
                + "\". Para corrigir essa leitura, mande de novo com a chave " + reading.key() + ".";
    }

    /** The profile as stored. */
    public static String profile(ProfileResponse profile) {
        return "Perfil atualizado: nascimento "
                + (profile.birthDate() != null ? profile.birthDate() : "não informado") + ", sexo "
                + (profile.sex() != null ? profile.sex() : "não informado") + ", companheiro "
                + ("dog".equals(profile.companion()) ? "cachorro" : "gato") + ".";
    }

    /** The targets row stored: from when it holds and what it asks. */
    public static String targets(TargetsResponse targets) {
        String wake = targets.wake().isEmpty()
                ? "sem horário de despertar"
                : targets.wake().entrySet().stream()
                        .map(entry -> DAYS.get(entry.getKey()) + " " + entry.getValue())
                        .collect(Collectors.joining(", "));
        return "Metas valendo desde " + dayAndMonth(targets.effectiveFrom()) + ": " + targets.trainingPerWeek()
                + " treinos e " + targets.readingDaysPerWeek() + " dias de leitura por semana; despertar: " + wake
                + ".";
    }

    /** A weight recorded. */
    public static String weight(WeightResponse weight) {
        return "Peso de " + dayAndMonth(weight.day()) + " registrado: " + decimal(weight.kg()) + " kg.";
    }

    /** A VO2max recorded. */
    public static String vo2max(Vo2maxResponse vo2max) {
        String origin = vo2max.cooperDistanceMeters() != null
                ? "cooper, " + vo2max.cooperDistanceMeters() + " m"
                : vo2max.source();
        return "VO2max de " + dayAndMonth(vo2max.day()) + " registrado: " + decimal(vo2max.value()) + " ml/kg/min ("
                + origin + ").";
    }

    /** The state of the character in one line, then the nights still waiting for a record. */
    public static String character(CharacterResponse character) {
        List<String> parts = new ArrayList<>();
        parts.add("Nível " + character.level() + " · " + character.xp() + " XP (" + character.xpIntoLevel() + "/"
                + character.xpForNextLevel() + " para o próximo nível) · HP " + character.hp() + " · "
                + character.week().done() + "/" + character.week().goal() + " nesta semana");
        String open = openNights(character.openNights());
        if (!open.isEmpty()) {
            parts.add(open);
        }
        return String.join(". ", parts) + ".";
    }

    /**
     * The open nights and the deadline of each group, such as "2 noites sem registro (sex 11, sáb 12) · prazo seg
     * 14/12 23h59". Nights of two open weeks have two deadlines and read as two groups. Empty when none is open.
     */
    public static String openNights(List<OpenNightResponse> open) {
        Map<OffsetDateTime, List<LocalDate>> byDeadline = new LinkedHashMap<>();
        for (OpenNightResponse night : open) {
            byDeadline
                    .computeIfAbsent(night.deadline(), deadline -> new ArrayList<>())
                    .add(night.night());
        }
        return byDeadline.entrySet().stream()
                .map(group -> {
                    int count = group.getValue().size();
                    String nights = group.getValue().stream()
                            .map(night -> DAYS.get(night.getDayOfWeek()) + " " + night.getDayOfMonth())
                            .collect(Collectors.joining(", "));
                    return count + (count == 1 ? " noite sem registro (" : " noites sem registro (") + nights
                            + ") · prazo " + deadline(group.getKey());
                })
                .collect(Collectors.joining("; "));
    }

    private static String deadline(OffsetDateTime deadline) {
        return "%s %02d/%02d %02dh%02d"
                .formatted(
                        DAYS.get(deadline.getDayOfWeek()),
                        deadline.getDayOfMonth(),
                        deadline.getMonthValue(),
                        deadline.getHour(),
                        deadline.getMinute());
    }
}
