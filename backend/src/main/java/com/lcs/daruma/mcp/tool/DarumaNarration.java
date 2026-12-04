package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.score.response.CharacterResponse;
import com.lcs.daruma.score.response.OpenNightResponse;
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
