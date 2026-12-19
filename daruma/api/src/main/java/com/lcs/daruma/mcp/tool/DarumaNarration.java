package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.agenda.response.AgendaBlockResponse;
import com.lcs.daruma.agenda.response.AgendaChangeResponse;
import com.lcs.daruma.agenda.response.DayAgendaResponse;
import com.lcs.daruma.agenda.response.HabitTimeResponse;
import com.lcs.daruma.agenda.response.MovedResponse;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.LevelMissing;
import com.lcs.daruma.character.response.DailyAnswerResponse;
import com.lcs.daruma.character.response.DailyQuestionResponse;
import com.lcs.daruma.character.response.EnergiaResponse;
import com.lcs.daruma.character.response.FociResponse;
import com.lcs.daruma.character.response.FolgaUsedResponse;
import com.lcs.daruma.character.response.ForcaResponse;
import com.lcs.daruma.character.response.HabitMaturityResponse;
import com.lcs.daruma.character.response.HabitResponse;
import com.lcs.daruma.character.response.HomeResponse;
import com.lcs.daruma.character.response.LevelResponse;
import com.lcs.daruma.character.response.LiftResponse;
import com.lcs.daruma.character.response.RemovedResponse;
import com.lcs.daruma.character.response.ResistenciaResponse;
import com.lcs.daruma.character.response.SabediriaResponse;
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
import com.lcs.daruma.training.response.EvolutionLineResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import com.lcs.daruma.training.response.StrengthHeadlineResponse;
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

    /** What a change to the agenda left: a series or a single scheduled, one occurrence changed or cancelled, a night of sleep removed, a series changed or ended. */
    public static String agendaChange(AgendaChangeResponse change) {
        String what = "\"" + change.title() + "\" (" + change.type() + ")";
        String when = change.start() == null ? "" : " às " + change.start();
        String length = change.durationMinutes() == null ? "" : " por " + change.durationMinutes() + " min";
        String weekdays = String.join(", ", change.weekdays());
        return switch (change.action()) {
            case "scheduled" ->
                change.day() != null
                        ? "Agendado " + what + " em " + dayAndDate(change.day()) + when + length + "."
                        : "Agendado " + what + " toda semana (" + weekdays + ")" + when + length + ", a partir de "
                                + dayAndMonth(change.from()) + ".";
            case "cancelled" -> "Cancelado " + what + " em " + dayAndDate(change.day()) + "; o resto da série segue.";
            case "removed" ->
                "Removido " + what + " da noite de " + dayAndDate(change.day()) + "; as outras noites seguem.";
            case "ended" ->
                change.until().isBefore(change.from())
                        ? "Série " + what + " removida."
                        : "Série " + what + " encerrada: a última ocorrência foi em " + dayAndMonth(change.until())
                                + ".";
            default ->
                change.day() != null
                        ? "Alterado " + what + " em " + dayAndDate(change.day()) + ": agora" + when + length + "."
                        : "Alterado " + what + " a partir de " + dayAndMonth(change.from()) + ": toda semana ("
                                + weekdays + ")" + when + length + ".";
        };
    }

    /** A habit's time stored. */
    public static String habitTime(HabitTimeResponse time) {
        return "Horário de " + Habit.parse(time.habit()).orElseThrow().label() + " salvo: " + time.start()
                + (time.durationMinutes() == null ? "" : " por " + time.durationMinutes() + " min")
                + ", em todos os dias em que o hábito está planejado.";
    }

    /** A planned habit moved to another day, keeping its time. */
    public static String moved(MovedResponse moved) {
        return moved.title() + " movido de " + dayAndDate(moved.from()) + " para " + dayAndDate(moved.to())
                + ", no mesmo horário.";
    }

    private static String dayAndDate(LocalDate date) {
        return DAYS.get(date.getDayOfWeek()) + " " + dayAndMonth(date);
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
     * Início in words: Energia, the shown Fadiga and Estresse, each condition with how to leave it, the "still?"
     * questions due and the habits of the week.
     */
    public static String home(HomeResponse home) {
        List<String> parts = new ArrayList<>();
        EnergiaResponse energia = home.energia();
        parts.add(
                "Energia " + (energia.value() == null ? "sem dados" : energia.value()) + " (" + energia.reason() + ")");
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
        text += " " + questions(home.questions());
        return text + " " + maturity(home.maturity()) + " Semana: "
                + home.habits().stream()
                        .map(h -> h.label() + " " + h.done() + "/" + h.target()
                                + (h.folgas() != null && h.folgas() > 0
                                        ? " (" + h.folgas() + " folga" + (h.folgas() > 1 ? "s" : "") + ")"
                                        : ""))
                        .collect(Collectors.joining(", "))
                + ".";
    }

    /** The open questions, each with its habit and day, or that none is open. */
    private static String questions(List<DailyQuestionResponse> questions) {
        if (questions.isEmpty()) {
            return "Nenhuma pergunta aberta.";
        }
        return "Perguntas abertas: "
                + questions.stream()
                        .map(q -> {
                            Habit habit = Habit.parse(q.habit()).orElseThrow();
                            return habit == Habit.SLEEP
                                    ? "Sono da noite de " + dayAndMonth(q.day())
                                    : habit.displayName() + " de " + q.when();
                        })
                        .collect(Collectors.joining("; "))
                + ".";
    }

    /** A daily question closed with a negative answer. */
    public static String answered(Habit habit, DailyAnswerResponse answered) {
        return "Pergunta de " + habit.label() + " de " + dayAndMonth(answered.day()) + " fechada.";
    }

    /** Each habit's stage and score, the foci first and marked, or that none is in focus. */
    private static String maturity(List<HabitMaturityResponse> maturity) {
        String habits = "Hábitos: "
                + maturity.stream()
                        .map(m -> m.name() + (m.focus() ? " (foco)" : "") + " " + m.stage() + ", " + m.score()
                                + (m.score() == 1 ? " ponto" : " pontos")
                                + (m.pointsToNext() == null
                                        ? ""
                                        : ", " + (m.pointsToNext() == 1 ? "falta 1" : "faltam " + m.pointsToNext())
                                                + " para " + m.nextStage()))
                        .collect(Collectors.joining("; "))
                + ".";
        return maturity.stream().anyMatch(HabitMaturityResponse::focus) ? habits : habits + " Nenhum hábito em foco.";
    }

    /** The habits in focus after a choice or a release. */
    public static String foci(FociResponse foci) {
        if (foci.foci().isEmpty()) {
            return "Nenhum hábito em foco.";
        }
        return "Foco: "
                + foci.foci().stream()
                        .map(code -> Habit.parse(code).orElseThrow().displayName())
                        .collect(Collectors.joining(", "))
                + ".";
    }

    /**
     * Ficha in words: each attribute with its tier and division, why it sits there and the next step with its measure
     * (or what earns the first level), then the lifts, the records and the ladder.
     */
    public static String sheet(SheetResponse sheet) {
        List<String> parts = new ArrayList<>();
        parts.add(vigor(sheet.vigor()));
        parts.add(forca(sheet.forca()));
        parts.add(resistencia(sheet.resistencia()));
        parts.add(sabedoria(sheet.sabedoria()));
        String text = String.join("; ", parts) + ".";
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
        return text + " Escada: " + String.join(", ", sheet.ladder().tiers()) + ", cada um de IV a I.";
    }

    private static String vigor(VigorResponse vigor) {
        if (vigor.level() == null) {
            return "Vigor sem nível: registre " + vigor.minNights() + " noites (" + vigor.nights() + "/"
                    + vigor.minNights() + ")";
        }
        return "Vigor " + vigor.level().name() + " (" + decimal(vigor.value()) + "/100 em " + vigor.nights()
                + " noites; " + next(vigor.level(), vigor.nextValue() == null ? null : Kg.format(vigor.nextValue()))
                + ")";
    }

    private static String forca(ForcaResponse forca) {
        if (forca.level() == null) {
            return "Força sem nível: "
                    + (forca.missing() == LevelMissing.RULER_SET
                            ? "faça uma série de até 10 repetições de um levantamento de régua"
                            : "complete o perfil (peso, nascimento, sexo)");
        }
        return "Força " + forca.level().name() + " (acima de ~" + percent(forca.level()) + "% de quem treina; "
                + next(forca.level(), null) + ")";
    }

    private static String resistencia(ResistenciaResponse resistencia) {
        if (resistencia.level() == null) {
            return "Resistência sem nível: "
                    + (resistencia.missing() == LevelMissing.VO2MAX
                            ? "registre um VO2max"
                            : "complete o perfil (peso, nascimento, sexo)");
        }
        return "Resistência " + resistencia.level().name() + " (VO2max " + decimal(resistencia.vo2max())
                + ", acima de ~" + percent(resistencia.level()) + "% das pessoas do seu sexo e idade; "
                + next(
                        resistencia.level(),
                        resistencia.nextVo2max() == null ? null : Kg.format(resistencia.nextVo2max()))
                + ")";
    }

    private static String sabedoria(SabediriaResponse sabedoria) {
        return "Sabedoria " + sabedoria.level().name() + " (" + sabedoria.pagesYear() + " páginas em 365 dias, "
                + sabedoria.booksFinished()
                + (sabedoria.booksFinished() == 1 ? " livro terminado" : " livros terminados") + "; "
                + next(sabedoria.level(), sabedoria.nextPages() == null ? null : sabedoria.nextPages() + " páginas")
                + ")";
    }

    private static int percent(LevelResponse level) {
        return Math.min(99, (int) Math.floor(level.position()));
    }

    /** "próximo: X" (with its measure when there is one), or "topo da escada" at the last step. */
    private static String next(LevelResponse level, String measure) {
        if (level.next() == null) {
            return "topo da escada";
        }
        return "próximo: " + level.next() + (measure == null ? "" : " com " + measure);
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
        if (lift.level() == null) {
            return lift.name() + " ×" + "%.2f".formatted(lift.ratio()).replace('.', ',') + " do peso, estimado de "
                    + set;
        }
        String text = lift.name() + " " + lift.level().name() + ", ×"
                + "%.2f".formatted(lift.ratio()).replace('.', ',') + " do peso, estimado de " + set;
        if (lift.nextKg() == null || lift.level().next() == null) {
            return text;
        }
        String load = lift.bodyweight()
                ? "peso do corpo" + (lift.nextKg() > 0 ? " + " + Kg.format(lift.nextKg()) + " kg" : "")
                : Kg.format(lift.nextKg()) + " kg";
        return text + "; " + load + " × " + lift.setReps() + " → "
                + lift.level().next();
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
            if (!summary.milestones().isEmpty()) {
                text += "; "
                        + summary.milestones().stream()
                                .map(m -> m.goodWeeks() + " semanas boas seguidas de " + m.label())
                                .collect(Collectors.joining(", "));
            }
            text += ".";
        }
        text += agenda(week);
        if (week.sundayNote() != null) {
            text += " " + week.sundayNote();
        }
        return text;
    }

    /** Each day's blocks and what is left of its 24 hours: free time, what does not fit, a clash; a past day has none. */
    private static String agenda(WeekResponse week) {
        List<String> days = week.days().stream()
                .filter(day -> !day.agenda().blocks().isEmpty())
                .map(day -> dayAndDate(day.date()) + ": "
                        + day.agenda().blocks().stream()
                                .map(DarumaNarration::block)
                                .collect(Collectors.joining(", "))
                        + room(day.agenda()))
                .toList();
        return days.isEmpty() ? "" : " Agenda: " + String.join(". ", days) + ".";
    }

    private static String block(AgendaBlockResponse block) {
        return block.title()
                + (block.untimed() ? " (sem horário)" : " " + block.start() + "-" + block.end())
                + (block.continuesNext() ? " (continua amanhã)" : "")
                + (block.fromPrevious() ? " (vem de ontem)" : "")
                + (block.series() ? " (série)" : "")
                + (block.done() ? " (feito)" : "");
    }

    /** What is left of the day after its blocks: "; livre 6h20" or "; Não cabe: passa 1h30", then "; choque". */
    private static String room(DayAgendaResponse day) {
        String room = "";
        if (day.overMinutes() > 0) {
            room = "; Não cabe: passa " + hoursAndMinutes(day.overMinutes());
        } else if (day.freeMinutes() != null) {
            room = "; livre " + hoursAndMinutes(day.freeMinutes());
        }
        return room + (day.clash() ? "; choque" : "");
    }

    private static String hoursAndMinutes(int minutes) {
        return "%dh%02d".formatted(minutes / 60, minutes % 60);
    }

    private static String habitsLine(List<HabitResponse> habits) {
        return habits.stream()
                .map(h -> h.label() + " " + h.done() + "/" + h.target() + (h.good() ? " (boa)" : ""))
                .collect(Collectors.joining(", "));
    }

    /**
     * Treino in words: the routines, the gyms with their machines, the equivalences, the latest sessions with their
     * rendimento and sets, the força estimada of each line with a session in the last 60 days (sets of up to 10 reps)
     * and each line's records.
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
                + "." + evolution(training.evolution());
    }

    /**
     * Each line's força estimada (up to 10 reps, a session in the last 60 days) with its margin and source set, then
     * each line's record table: " Força estimada: Supino reto com barra: força estimada 40 kg ±7%, de 30 kg × 10 em
     * 03/12. Recordes: Supino reto com barra 6×32,5 kg, 10×30 kg."
     */
    static String evolution(List<EvolutionLineResponse> lines) {
        String strength = lines.stream()
                .filter(line ->
                        line.upToTen().headline() != null && !line.upToTen().stale())
                .map(line -> {
                    StrengthHeadlineResponse h = line.upToTen().headline();
                    return lineName(line) + ": força estimada " + Kg.format(tenth(h.estimateKg())) + " kg ±"
                            + h.marginPercent() + "%, de " + sourceSet(line.bodyweight(), h.kg()) + " × " + h.reps()
                            + " em " + dayAndMonth(h.day());
                })
                .collect(Collectors.joining("; "));
        String records = lines.stream()
                .filter(line -> !line.records().isEmpty())
                .map(line -> lineName(line) + " "
                        + line.records().stream()
                                .map(r -> r.reps() + "×" + recordLoad(line.bodyweight(), r.kg()))
                                .collect(Collectors.joining(", ")))
                .collect(Collectors.joining("; "));
        return (strength.isEmpty() ? "" : " Força estimada (até 10 reps): " + strength + ".")
                + (records.isEmpty() ? "" : " Recordes: " + records + ".");
    }

    private static String lineName(EvolutionLineResponse line) {
        return line.name()
                + (line.machine() == null || line.machine().equalsIgnoreCase(line.name())
                        ? ""
                        : " em " + line.machine())
                + (line.gym() == null ? "" : " (" + line.gym() + ")")
                + (line.unilateral() ? " por lado" : "");
    }

    private static String sourceSet(boolean bodyweight, double kg) {
        if (!bodyweight) {
            return Kg.format(kg) + " kg";
        }
        return kg == 0 ? "peso do corpo" : "corpo + " + Kg.format(kg) + " kg";
    }

    private static String recordLoad(boolean bodyweight, double kg) {
        if (!bodyweight) {
            return Kg.format(kg) + " kg";
        }
        return kg == 0 ? "peso do corpo" : "+" + Kg.format(kg) + " kg";
    }

    private static double tenth(double kg) {
        return Math.round(kg * 10) / 10.0;
    }

    /**
     * Set entries in words: "<exercise> em <machine> <added> kg por lado 3x10", the machine named only when it is not
     * the exercise's own name, "por lado" only for a unilateral set (TRR-03 AC4) and a "+" before the load added to the
     * body.
     */
    static String sets(List<WorkoutSetResponse> sets) {
        return sets.stream()
                .map(set -> set.exercise()
                        + (set.machine().equalsIgnoreCase(set.exercise()) ? "" : " em " + set.machine())
                        + (set.bodyweight() ? " +" : " ") + Kg.format(set.addedKg()) + " kg"
                        + (set.unilateral() ? " por lado" : "") + " "
                        + set.sets() + "x" + set.reps()
                        + (set.warmup() ? " (aquecimento)" : ""))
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
