package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.pause.response.CancelPauseResponse;
import com.lcs.daruma.pause.response.PauseResponse;
import com.lcs.daruma.score.response.CharacterResponse;
import com.lcs.daruma.score.response.OpenNightResponse;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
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

    /** A recorded night: which night, what was recorded, the XP it moved and the character afterwards. */
    public static String recorded(LocalDate night, NightResult result, int xpGained, CharacterResponse character) {
        return "Noite de " + dayAndMonth(night) + " registrada: " + wording(result) + ". " + xp(xpGained) + ". "
                + character(character);
    }

    /** A withdrawn folga, and the character afterwards. */
    public static String folgaRemoved(LocalDate night, CharacterResponse character) {
        return "Folga de " + dayAndMonth(night) + " desmarcada. " + character(character);
    }

    /** A planned pause: its nights, counted inclusively. */
    public static String pausePlanned(PauseResponse pause) {
        return "Pausa planejada: de " + dayAndMonth(pause.firstNight()) + " a " + dayAndMonth(pause.lastNight()) + " ("
                + nights(pause) + ").";
    }

    /** A cancelled pause: gone when it had not started, ended on the current night when it had. */
    public static String pauseCancelled(CancelPauseResponse cancelled) {
        if (cancelled.removed()) {
            return "Pausa de " + dayAndMonth(cancelled.firstNight()) + " a " + dayAndMonth(cancelled.lastNight())
                    + " cancelada.";
        }
        return "Pausa encerrada na noite de " + dayAndMonth(cancelled.lastNight()) + ".";
    }

    /** Every pause with its id, which {@code cancelar_pausa} takes. */
    public static String pauses(List<PauseResponse> pauses) {
        if (pauses.isEmpty()) {
            return "Nenhuma pausa planejada.";
        }
        return "Pausas: "
                + pauses.stream()
                        .map(pause -> dayAndMonth(pause.firstNight()) + " a " + dayAndMonth(pause.lastNight()) + " ("
                                + nights(pause) + ", id " + pause.id() + ")")
                        .collect(Collectors.joining("; "))
                + ".";
    }

    private static String nights(PauseResponse pause) {
        long count = pause.firstNight().until(pause.lastNight(), ChronoUnit.DAYS) + 1;
        return count + (count == 1 ? " noite" : " noites");
    }

    private static String wording(NightResult result) {
        return switch (result) {
            case FIZ -> "fiz";
            case FALHEI -> "falhei";
            case FOLGA -> "folga";
            case REMOVIDA -> "removida";
        };
    }

    private static String xp(int gained) {
        if (gained == 0) {
            return "sem XP novo";
        }
        return (gained > 0 ? "+" : "") + gained + " XP";
    }

    private static String dayAndMonth(LocalDate date) {
        return "%02d/%02d".formatted(date.getDayOfMonth(), date.getMonthValue());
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
