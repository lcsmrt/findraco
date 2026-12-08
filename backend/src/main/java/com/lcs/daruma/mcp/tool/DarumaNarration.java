package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.character.response.EnergiaResponse;
import com.lcs.daruma.character.response.FolgaUsedResponse;
import com.lcs.daruma.character.response.ForcaResponse;
import com.lcs.daruma.character.response.HabitResponse;
import com.lcs.daruma.character.response.HomeResponse;
import com.lcs.daruma.character.response.LiftResponse;
import com.lcs.daruma.character.response.RemovedResponse;
import com.lcs.daruma.character.response.ResistenciaResponse;
import com.lcs.daruma.character.response.SheetResponse;
import com.lcs.daruma.character.response.StillQuestionResponse;
import com.lcs.daruma.character.response.VigorResponse;
import com.lcs.daruma.character.response.WeekResponse;
import com.lcs.daruma.character.response.WeekSummaryResponse;
import com.lcs.daruma.checkin.response.CheckinResponse;
import com.lcs.daruma.profile.response.ProfileResponse;
import com.lcs.daruma.profile.response.TargetsResponse;
import com.lcs.daruma.profile.response.Vo2maxResponse;
import com.lcs.daruma.profile.response.WeightResponse;
import com.lcs.daruma.reading.response.BookResponse;
import com.lcs.daruma.reading.response.ReadingRecordedResponse;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import com.lcs.daruma.training.model.Kg;
import com.lcs.daruma.training.response.CatalogAreaResponse;
import com.lcs.daruma.training.response.CatalogResponse;
import com.lcs.daruma.training.response.EquivalenceResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import com.lcs.daruma.training.response.TrainingResponse;
import com.lcs.daruma.training.response.WeekPlanResponse;
import com.lcs.daruma.training.response.WorkoutRecordedResponse;
import com.lcs.daruma.training.response.WorkoutSetResponse;
import java.time.DayOfWeek;
import java.time.LocalDate;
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
        if (sleep.wakeDriftMinutes() != null) {
            int drift = sleep.wakeDriftMinutes();
            text += " Despertar "
                    + (drift == 0
                            ? "no horário da meta"
                            : Math.abs(drift) + " min " + (drift > 0 ? "depois" : "antes") + " da meta")
                    + ".";
        }
        if (sleep.energiaBefore() != null && sleep.energiaAfter() != null) {
            text += " Energia " + sleep.energiaBefore() + " → " + sleep.energiaAfter() + ".";
        }
        return text;
    }

    /** A check-in stored for its day. */
    public static String checkin(CheckinResponse checkin) {
        return "Check-in de " + dayAndMonth(checkin.day()) + " registrado: qualidade do sono "
                + checkin.sleepQuality() + " de 7 (7 é muito bem), estresse " + checkin.stress() + ", fadiga "
                + checkin.fatigue() + ", dor " + checkin.soreness() + " (7 é o máximo).";
    }

    /** A gym stored with its base weights. */
    public static String gym(GymResponse gym) {
        String equipment = gym.machines().isEmpty()
                ? "sem equipamentos"
                : gym.machines().stream()
                        .map(item -> item.exercise()
                                + (item.name().equals(item.exercise()) ? "" : " (" + item.name() + ")")
                                + " " + decimal(item.baseKg()) + " kg")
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
                + (workout.sets().isEmpty() ? "" : " (" + sets(workout.sets()) + ")")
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
                ? "teste de Cooper, " + vo2max.cooperDistanceMeters() + " m"
                : switch (vo2max.source()) {
                    case "lab" -> "teste de laboratório";
                    case "watch" -> "relógio";
                    default -> vo2max.source();
                };
        return "VO2max de " + dayAndMonth(vo2max.day()) + " registrado: " + decimal(vo2max.value()) + " ml/kg/min ("
                + origin + ").";
    }

    /**
     * Início in words: Energia, Saúde, the shown Fadiga and Estresse, each condition with how to leave it, the "still?"
     * questions due and the habits of the week.
     */
    public static String home(HomeResponse home) {
        List<String> parts = new ArrayList<>();
        EnergiaResponse energia = home.energia();
        parts.add(
                "Energia " + (energia.value() == null ? "sem dados" : energia.value()) + " (" + energia.reason() + ")");
        parts.add("Saúde " + home.saude().value());
        if (home.fadiga() != null) {
            parts.add("Fadiga " + home.fadiga().value());
        }
        if (home.estresse() != null) {
            parts.add("Estresse " + home.estresse().value());
        }
        String text = String.join(", ", parts) + ".";
        if (home.notice() != null) {
            text += " " + home.notice();
        }
        text += home.conditions().isEmpty()
                ? " Sem condições ativas."
                : " Condições: "
                        + home.conditions().stream()
                                .map(c -> c.name()
                                        + (c.muscleGroup() == null
                                                ? ""
                                                : " (" + c.muscleGroup().label() + ")")
                                        + ", " + c.effect() + "; para sair: " + c.exit())
                                .collect(Collectors.joining(" | "))
                        + ".";
        if (!home.stillQuestions().isEmpty()) {
            text += " Perguntas do dia: "
                    + home.stillQuestions().stream()
                            .map(StillQuestionResponse::text)
                            .collect(Collectors.joining(" "));
        }
        return text + " Semana: "
                + home.habits().stream()
                        .map(h -> h.label() + " " + h.done() + "/" + h.target()
                                + (h.folgas() != null && h.folgas() > 0
                                        ? " (" + h.folgas() + " folga" + (h.folgas() > 1 ? "s" : "") + ")"
                                        : ""))
                        .collect(Collectors.joining(", "))
                + ".";
    }

    /** Ficha in words: each attribute with its tier, the way to the next one and the 30-day change, then the records. */
    public static String sheet(SheetResponse sheet) {
        List<String> parts = new ArrayList<>();
        VigorResponse vigor = sheet.vigor();
        parts.add("Vigor "
                + attribute(
                        vigor.value(),
                        vigor.tier(),
                        vigor.nextTier(),
                        vigor.progressPercent(),
                        vigor.change30d(),
                        "dados insuficientes"));
        ForcaResponse forca = sheet.forca();
        parts.add("Força "
                + attribute(
                        forca.overall(),
                        forca.tier(),
                        forca.nextTier(),
                        forca.progressPercent(),
                        forca.change30d(),
                        "sem levantamento de régua"));
        ResistenciaResponse resistencia = sheet.resistencia();
        parts.add("Resistência "
                + attribute(
                        resistencia.vo2max(),
                        resistencia.tier(),
                        resistencia.nextTier(),
                        resistencia.progressPercent(),
                        resistencia.change30d(),
                        "sem VO2max"));
        parts.add("Sabedoria " + sheet.sabedoria().totalPages() + " páginas, "
                + sheet.sabedoria().booksFinished()
                + (sheet.sabedoria().booksFinished() == 1 ? " livro terminado" : " livros terminados"));
        String text = String.join("; ", parts) + ".";
        if (sheet.profileMissing()) {
            text += " Faltam peso, nascimento ou sexo para ranquear a Força.";
        }
        if (!sheet.forca().lifts().isEmpty()) {
            text += " Levantamentos: "
                    + sheet.forca().lifts().stream().map(DarumaNarration::lift).collect(Collectors.joining(", "))
                    + ".";
        }
        if (!sheet.records().isEmpty()) {
            text += " Recordes: "
                    + sheet.records().stream()
                            .map(record -> record.label() + " "
                                    + (record.reps() == null
                                            ? decimal(record.value()) + " " + record.unit()
                                            : Kg.format(record.value()) + " kg × " + record.reps())
                                    + " em " + dayAndMonth(record.date()))
                            .collect(Collectors.joining(", "))
                    + ".";
        }
        return text;
    }

    /** A ruler lift: its ratio and tier with the set it was estimated from, never an estimated kg. */
    private static String lift(LiftResponse lift) {
        if (lift.needsShortSet()) {
            return lift.name() + " sem medida: faça uma série de até 10 repetições";
        }
        String set = (lift.bodyweight()
                        ? "peso do corpo" + (lift.setKg() > 0 ? " + " + Kg.format(lift.setKg()) + " kg" : "")
                        : Kg.format(lift.setKg()) + " kg")
                + " × " + lift.setReps();
        if (lift.ratio() == null) {
            return lift.name() + " " + set;
        }
        return lift.name() + " ×" + "%.2f".formatted(lift.ratio()).replace('.', ',') + " do peso"
                + (lift.tier() == null ? "" : " (" + lift.tier() + ")") + ", estimado de " + set;
    }

    private static String attribute(
            Double value, String tier, String next, Double progress, Double change, String missing) {
        if (value == null) {
            return missing;
        }
        String text = decimal(value)
                + (tier == null
                        ? ""
                        : " (" + tier + (next == null ? "" : ", " + Math.round(progress) + "% para " + next) + ")");
        return change == null ? text : text + ", " + (change >= 0 ? "+" : "") + decimal(change) + " em 30 dias";
    }

    /** Semana in words: the habits against their targets, the suggestions and the summary of the week in review. */
    public static String week(WeekResponse week) {
        String text = "Semana de " + dayAndMonth(week.start()) + ": " + habitsLine(week.habits()) + ".";
        if (!week.suggestions().isEmpty()) {
            text += " Sugestões: " + String.join(" ", week.suggestions());
        }
        WeekSummaryResponse summary = week.summary();
        if (summary != null) {
            text += (week.isSunday() ? " Resumo da semana que termina" : " Resumo da semana passada") + " ("
                    + dayAndMonth(summary.weekStart()) + "): " + habitsLine(summary.habits());
            if (summary.saudeChange() != null) {
                text += "; Saúde " + (summary.saudeChange() >= 0 ? "+" : "") + decimal(summary.saudeChange());
            }
            if (!summary.milestones().isEmpty()) {
                text += "; "
                        + summary.milestones().stream()
                                .map(m -> m.goodWeeks() + " semanas boas seguidas de " + m.label())
                                .collect(Collectors.joining(", "));
            }
            text += ".";
        }
        if (week.sundayNote() != null) {
            text += " " + week.sundayNote();
        }
        return text;
    }

    private static String habitsLine(List<HabitResponse> habits) {
        return habits.stream()
                .map(h -> h.label() + " " + h.done() + "/" + h.target() + (h.good() ? " (boa)" : ""))
                .collect(Collectors.joining(", "));
    }

    /**
     * Treino in words: the routines, the gyms with their machines, the equivalences and the latest sessions with their
     * rendimento and sets.
     */
    public static String training(TrainingResponse training) {
        List<String> parts = new ArrayList<>();
        parts.add(
                training.routines().isEmpty()
                        ? "Nenhuma rotina cadastrada"
                        : "Rotinas: "
                                + training.routines().stream()
                                        .map(r -> r.code() + " (" + r.name() + ")")
                                        .collect(Collectors.joining(", ")));
        parts.add(
                training.gyms().isEmpty()
                        ? "nenhuma academia cadastrada"
                        : "academias: "
                                + training.gyms().stream()
                                        .map(DarumaNarration::gymMachines)
                                        .collect(Collectors.joining(", ")));
        if (!training.equivalences().isEmpty()) {
            parts.add("equivalências: "
                    + training.equivalences().stream()
                            .map(DarumaNarration::equivalence)
                            .collect(Collectors.joining(", ")));
        }
        String text = String.join("; ", parts) + ".";
        if (training.sessions().isEmpty()) {
            return text + " Nenhuma sessão registrada.";
        }
        return text + " Últimas sessões: "
                + training.sessions().stream()
                        .limit(5)
                        .map(s -> dayAndMonth(s.day()) + " em " + s.gym() + ", carga " + s.load() + ", rendimento "
                                + s.rendimentoPercent() + "%"
                                + (s.sets().isEmpty() ? "" : " (" + sets(s.sets()) + ")"))
                        .collect(Collectors.joining("; "))
                + ".";
    }

    /**
     * Set entries in words: "<exercise> em <machine> <added> kg por lado 3x10", the machine named only when it is not
     * the exercise's own name and "por lado" only for a unilateral set (TRR-03 AC4).
     */
    static String sets(List<WorkoutSetResponse> sets) {
        return sets.stream()
                .map(set -> set.exercise()
                        + (set.machine().equalsIgnoreCase(set.exercise()) ? "" : " em " + set.machine())
                        + " " + Kg.format(set.addedKg()) + " kg" + (set.unilateral() ? " por lado" : "") + " "
                        + set.sets() + "x" + set.reps())
                .collect(Collectors.joining(", "));
    }

    /** A gym with its machines and their base weights. */
    private static String gymMachines(GymResponse gym) {
        if (gym.machines().isEmpty()) {
            return gym.name();
        }
        return gym.name() + " ("
                + gym.machines().stream()
                        .map(machine -> machine.exercise()
                                + (machine.name().equalsIgnoreCase(machine.exercise()) ? "" : " " + machine.name())
                                + " base " + Kg.format(machine.baseKg()) + " kg")
                        .collect(Collectors.joining(", "))
                + ")";
    }

    /** "<A> kg x<repsA> em <machine A> (<gym A>) ≈ <B> kg x<repsB> em <machine B> (<gym B>)". */
    private static String equivalence(EquivalenceResponse e) {
        return e.exercise() + ": " + Kg.format(e.loadA()) + " kg x" + e.repsA() + " em " + e.machineA() + " ("
                + e.gymA() + ") ≈ " + Kg.format(e.loadB()) + " kg x" + e.repsB() + " em " + e.machineB() + " ("
                + e.gymB() + ")";
    }

    /** The catalog in words: exercises by muscle group, the ruler lifts and the areas. */
    public static String catalog(CatalogResponse catalog) {
        Map<String, List<String>> byGroup = new LinkedHashMap<>();
        catalog.exercises()
                .forEach(e -> byGroup.computeIfAbsent(e.muscleGroupLabel(), group -> new ArrayList<>())
                        .add(e.name() + " (" + e.equipmentLabel() + ")"));
        return "Exercícios por grupo: "
                + byGroup.entrySet().stream()
                        .map(group -> group.getKey() + ": " + String.join(", ", group.getValue()))
                        .collect(Collectors.joining("; "))
                + ". Régua de Força: " + String.join(", ", catalog.rulerLifts()) + ". Áreas do conhecimento: "
                + catalog.areas().stream().map(CatalogAreaResponse::name).collect(Collectors.joining(", ")) + ".";
    }

    /** A folga spent. */
    public static String folga(FolgaUsedResponse folga) {
        return "Folga de " + folga.label() + " usada em " + dayAndMonth(folga.day()) + ": o dia conta para a meta de "
                + folga.label() + ". Restam " + folga.folgasLeft() + (folga.folgasLeft() == 1 ? " folga" : " folgas")
                + " de " + folga.label() + ".";
    }

    /** A record taken out of the counts. */
    public static String removal(RemovedResponse removed) {
        return "Registro removido: " + removed.kind() + " " + removed.key()
                + ". Nada foi apagado; registrar de novo com a mesma chave devolve o registro.";
    }
}
