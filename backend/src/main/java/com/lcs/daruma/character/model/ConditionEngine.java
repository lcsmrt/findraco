package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.MuscleGroup;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Buffs and debuffs, each with its origin, effect, end and the way out. Dor muscular comes from what Lucas reports and
 * trains, so it is the only one that asks "still?"; Privado de sono, Sobrecarregado and Descansado follow measured
 * sleep and load and show their exit instead.
 *
 * <p>A condition set by the nights up to a day applies from that day on; "the night of a day" is the night dated the
 * day before, except today, which also counts a night recorded with today's date.
 */
public final class ConditionEngine {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");

    private final LocalDate today;
    private final Map<LocalDate, NightScore> nights;
    private final Map<LocalDate, CheckinInput> checkins;
    private final Rules rules;
    private final Map<MuscleGroup, List<Episode>> soreness = new EnumMap<>(MuscleGroup.class);
    private final TreeMap<LocalDate, Boolean> privadoAfterNight = new TreeMap<>();
    private final Map<LocalDate, Boolean> sobrecarregado = new TreeMap<>();
    private final Set<AnswerKey> answered = new HashSet<>();

    private record AnswerKey(LocalDate day, MuscleGroup group) {}

    private record Episode(LocalDate start, LocalDate end, int effort, int sets, LocalDate sessionDay) {}

    private ConditionEngine(
            LocalDate today,
            Map<LocalDate, NightScore> nights,
            FadigaSeries fadiga,
            Collection<WorkoutInput> sessions,
            Map<LocalDate, CheckinInput> checkins,
            Collection<AnswerInput> answers,
            Rules rules) {
        this.today = today;
        this.nights = nights;
        this.checkins = checkins;
        this.rules = rules;
        answers.forEach(answer -> answered.add(new AnswerKey(answer.day(), answer.muscleGroup())));
        buildSoreness(sessions, answers);
        buildPrivado();
        buildSobrecarregado(fadiga);
    }

    public static ConditionEngine of(
            LocalDate today,
            Map<LocalDate, NightScore> nights,
            FadigaSeries fadiga,
            Collection<WorkoutInput> sessions,
            Collection<CheckinInput> checkins,
            Collection<AnswerInput> answers,
            Rules rules) {
        return new ConditionEngine(today, nights, fadiga, sessions, StatusEngine.byDay(checkins), answers, rules);
    }

    /** The conditions active today. */
    public List<Condition> active() {
        return activeOn(today);
    }

    public List<Condition> activeOn(LocalDate day) {
        List<Condition> active = new ArrayList<>();
        for (Map.Entry<MuscleGroup, List<Episode>> group : soreness.entrySet()) {
            for (Episode episode : group.getValue()) {
                if (!day.isBefore(episode.start()) && !day.isAfter(episode.end())) {
                    active.add(dor(group.getKey(), episode));
                }
            }
        }
        if (privadoOn(day)) {
            active.add(new Condition(
                    ConditionCode.PRIVADO_DE_SONO,
                    ConditionCode.PRIVADO_DE_SONO.label(),
                    null,
                    ConditionKind.DEBUFF,
                    "Duas noites seguidas com menos de 6 h de sono.",
                    "O treino rende 10% menos.",
                    null,
                    "Sai com " + rules.conditions().privadoExitGoodNights() + " boas noites seguidas."));
        }
        if (sobrecarregadoOn(day)) {
            active.add(new Condition(
                    ConditionCode.SOBRECARREGADO,
                    ConditionCode.SOBRECARREGADO.label(),
                    null,
                    ConditionKind.DEBUFF,
                    "Fadiga em " + (int) rules.conditions().sobrecarregadoFadiga() + " ou mais em "
                            + rules.conditions().sobrecarregadoDays() + " dos últimos "
                            + rules.conditions().sobrecarregadoWindow() + " dias.",
                    "A Fadiga alta faz o treino render menos.",
                    null,
                    "Sai com " + rules.conditions().sobrecarregadoExitDays() + " dias seguidos com Fadiga abaixo de "
                            + (int) rules.conditions().sobrecarregadoExitBelow() + "."));
        }
        LocalDate descansadoUntil = descansadoLastHold(day);
        if (descansadoUntil != null) {
            active.add(new Condition(
                    ConditionCode.DESCANSADO,
                    ConditionCode.DESCANSADO.label(),
                    null,
                    ConditionKind.BUFF,
                    rules.conditions().descansadoGoodNights() + " das últimas "
                            + rules.conditions().descansadoWindow() + " noites foram boas.",
                    "O treino rende 10% mais.",
                    descansadoUntil.equals(day)
                            ? null
                            : descansadoUntil.plusDays(rules.conditions().descansadoGraceDays()),
                    "Dura enquanto " + rules.conditions().descansadoGoodNights() + " de "
                            + rules.conditions().descansadoWindow() + " noites forem boas, e mais "
                            + rules.conditions().descansadoGraceDays() + " dias."));
        }
        return active;
    }

    /** "Still?" questions of {@code day}: each Dor muscular that started before it and has no answer that day. */
    public List<StillQuestion> stillQuestions(LocalDate day) {
        List<StillQuestion> questions = new ArrayList<>();
        for (Condition condition : activeOn(day)) {
            if (condition.code() != ConditionCode.DOR_MUSCULAR) {
                continue;
            }
            boolean startedBefore = soreness.get(condition.muscleGroup()).stream()
                    .anyMatch(e -> !day.isBefore(e.start()) && !day.isAfter(e.end()) && day.isAfter(e.start()));
            if (startedBefore && !answered.contains(new AnswerKey(day, condition.muscleGroup()))) {
                questions.add(new StillQuestion(
                        ConditionCode.DOR_MUSCULAR,
                        condition.muscleGroup(),
                        "Ainda com dor em " + condition.muscleGroup().label().toLowerCase(java.util.Locale.ROOT)
                                + "?"));
            }
        }
        return questions;
    }

    public boolean privadoOn(LocalDate day) {
        var entry = privadoAfterNight.floorEntry(lastNight(day));
        return entry != null && entry.getValue();
    }

    public boolean sobrecarregadoOn(LocalDate day) {
        return sobrecarregado.getOrDefault(day, false);
    }

    public boolean descansadoOn(LocalDate day) {
        return descansadoLastHold(day) != null;
    }

    private LocalDate lastNight(LocalDate day) {
        return day.equals(today) ? StatusEngine.lastNightKnownOn(day, nights) : day.minusDays(1);
    }

    private Condition dor(MuscleGroup group, Episode episode) {
        String label = group.label().toLowerCase(java.util.Locale.ROOT);
        return new Condition(
                ConditionCode.DOR_MUSCULAR,
                ConditionCode.DOR_MUSCULAR.label(),
                group,
                ConditionKind.DEBUFF,
                "Treino de " + episode.sessionDay().format(DAY) + " com esforço " + episode.effort() + " e "
                        + episode.sets() + " séries de " + label + ".",
                "Evite treinar " + label + " pesado até " + RelativeDay.of(episode.end(), today) + ".",
                episode.end(),
                "Passa " + RelativeDay.in(episode.end(), today)
                        + ", ou quando você disser no check-in que a dor passou.");
    }

    private record HardSession(WorkoutInput session, int sets) {}

    private void buildSoreness(Collection<WorkoutInput> sessions, Collection<AnswerInput> answers) {
        Rules.Conditions r = rules.conditions();
        Map<MuscleGroup, List<HardSession>> hard = new EnumMap<>(MuscleGroup.class);
        for (WorkoutInput session : sessions) {
            if (session.effort() < r.dorMinEffort()) {
                continue;
            }
            Map<MuscleGroup, Integer> sets = new EnumMap<>(MuscleGroup.class);
            session.sets().forEach(set -> sets.merge(set.exercise().muscleGroup(), set.sets(), Integer::sum));
            sets.forEach((group, count) -> {
                if (count >= r.dorMinSets()) {
                    hard.computeIfAbsent(group, g -> new ArrayList<>()).add(new HardSession(session, count));
                }
            });
        }
        hard.forEach((group, list) -> {
            list.sort(java.util.Comparator.comparing(h -> h.session().day()));
            soreness.put(group, episodes(group, list, answers));
        });
    }

    private List<Episode> episodes(MuscleGroup group, List<HardSession> sessions, Collection<AnswerInput> answers) {
        Rules.Conditions r = rules.conditions();
        List<Episode> episodes = new ArrayList<>();
        int index = 0;
        while (index < sessions.size()) {
            HardSession first = sessions.get(index);
            LocalDate start = first.session().day();
            LocalDate end = start.plusDays(r.dorExtraDays());
            index++;
            while (index < sessions.size()
                    && !sessions.get(index).session().day().isAfter(end)) {
                end = later(end, sessions.get(index).session().day().plusDays(r.dorExtraDays()));
                index++;
            }
            end = settle(group, start, end, answers);
            episodes.add(new Episode(start, end, first.session().effort(), first.sets(), start));
        }
        return episodes;
    }

    /** The last day of an episode: "não" ends it the day before the answer; soreness 5 on its last day adds a day. */
    private LocalDate settle(MuscleGroup group, LocalDate start, LocalDate firstEnd, Collection<AnswerInput> answers) {
        LocalDate end = firstEnd;
        while (true) {
            LocalDate stop = noAnswerBetween(group, start, end, answers);
            if (stop != null) {
                return stop.minusDays(1);
            }
            CheckinInput lastDay = checkins.get(end);
            if (lastDay == null || lastDay.soreness() < rules.conditions().dorExtendSoreness()) {
                return end;
            }
            end = end.plusDays(1);
        }
    }

    private static LocalDate noAnswerBetween(
            MuscleGroup group, LocalDate start, LocalDate end, Collection<AnswerInput> answers) {
        LocalDate earliest = null;
        for (AnswerInput answer : answers) {
            boolean ends = !answer.still()
                    && answer.condition() == ConditionCode.DOR_MUSCULAR
                    && answer.muscleGroup() == group
                    && answer.day().isAfter(start)
                    && !answer.day().isAfter(end);
            if (ends && (earliest == null || answer.day().isBefore(earliest))) {
                earliest = answer.day();
            }
        }
        return earliest;
    }

    private static LocalDate later(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    private void buildPrivado() {
        Rules.Conditions r = rules.conditions();
        boolean active = false;
        NightScore previous = null;
        for (NightScore night : new TreeMap<>(nights).values()) {
            boolean adjacent = previous != null
                    && previous.night().night().plusDays(1).equals(night.night().night());
            if (!active && adjacent && isShort(previous, r) && isShort(night, r)) {
                active = true;
            } else if (active && adjacent && previous.good() && night.good()) {
                active = false;
            }
            privadoAfterNight.put(night.night().night(), active);
            previous = night;
        }
    }

    private static boolean isShort(NightScore night, Rules.Conditions r) {
        return night.durationMinutes() < r.privadoMinutes();
    }

    private void buildSobrecarregado(FadigaSeries fadiga) {
        Rules.Conditions r = rules.conditions();
        List<LocalDate> days = new ArrayList<>(new TreeMap<>(fadiga.after()).keySet());
        boolean active = false;
        for (LocalDate day : days) {
            if (active) {
                active = !lowFor(fadiga, day, r);
            } else {
                active = fadiga.on(day) >= r.sobrecarregadoFadiga()
                        && highDays(fadiga, day, r) >= r.sobrecarregadoDays();
            }
            sobrecarregado.put(day, active);
        }
    }

    private static boolean lowFor(FadigaSeries fadiga, LocalDate day, Rules.Conditions r) {
        for (int back = 0; back < r.sobrecarregadoExitDays(); back++) {
            LocalDate d = day.minusDays(back);
            if (!fadiga.has(d) || fadiga.on(d) >= r.sobrecarregadoExitBelow()) {
                return false;
            }
        }
        return true;
    }

    private static int highDays(FadigaSeries fadiga, LocalDate day, Rules.Conditions r) {
        int count = 0;
        for (int back = 0; back < r.sobrecarregadoWindow(); back++) {
            LocalDate d = day.minusDays(back);
            if (fadiga.has(d) && fadiga.on(d) >= r.sobrecarregadoFadiga()) {
                count++;
            }
        }
        return count;
    }

    /** The latest day, from {@code day - 2} to {@code day}, on which at least 6 of the last 7 nights were good. */
    private LocalDate descansadoLastHold(LocalDate day) {
        for (int back = 0; back <= rules.conditions().descansadoGraceDays(); back++) {
            LocalDate candidate = day.minusDays(back);
            if (goodNightsInWindow(lastNight(candidate)) >= rules.conditions().descansadoGoodNights()) {
                return candidate;
            }
        }
        return null;
    }

    private int goodNightsInWindow(LocalDate lastNight) {
        int good = 0;
        for (int back = 0; back < rules.conditions().descansadoWindow(); back++) {
            NightScore night = nights.get(lastNight.minusDays(back));
            if (night != null && night.good()) {
                good++;
            }
        }
        return good;
    }
}
