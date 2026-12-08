package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** A date as a sentence says it relative to the game day: "hoje", "amanhã", else "dd/MM". */
public final class RelativeDay {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");

    private RelativeDay() {}

    public static String of(LocalDate date, LocalDate today) {
        if (date.equals(today)) {
            return "hoje";
        }
        return date.equals(today.plusDays(1)) ? "amanhã" : date.format(DAY);
    }

    /** The same with the preposition a date needs after "passa": "hoje", "amanhã", "em dd/MM". */
    public static String in(LocalDate date, LocalDate today) {
        String text = of(date, today);
        return Character.isDigit(text.charAt(0)) ? "em " + text : text;
    }
}
