package com.lcs.daruma.character.model;

import java.util.Locale;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * What an agenda activity is: the four types a player schedules through Claude, the two habits the agenda places by
 * themselves (a planned workout, a scheduled reading) and sleep, a block of its own that is never moved.
 */
public enum AgendaKind {
    TRABALHO("Trabalho", null),
    COMPROMISSO("Compromisso", null),
    ESTUDO("Estudo", null),
    LAZER("Lazer", null),
    TREINO("Treino", Habit.TRAINING),
    LEITURA("Leitura", Habit.READING),
    SONO("Sono", Habit.SLEEP);

    private final String label;
    private final Habit habit;

    AgendaKind(String label, Habit habit) {
        this.label = label;
        this.habit = habit;
    }

    /** The name as a screen shows it: "Trabalho". */
    public String label() {
        return label;
    }

    /** The habit this kind stands for; empty for the four types a player schedules. */
    public Optional<Habit> habit() {
        return Optional.ofNullable(habit);
    }

    /** A planned habit the player can move to another day: the workout and the reading, never sleep. */
    public boolean isHabit() {
        return habit != null && this != SONO;
    }

    /** What a block is called: its own title, else the kind's name with the routine ("Treino B"). */
    public String titled(@Nullable String title, @Nullable String routineCode) {
        if (title != null) {
            return title;
        }
        return routineCode == null ? label : label + " " + routineCode;
    }

    /** The value stored in the {@code kind} column. */
    public String column() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static AgendaKind ofColumn(String column) {
        return valueOf(column.toUpperCase(Locale.ROOT));
    }

    /** The kind of a habit's block; sleep has none. */
    public static Optional<AgendaKind> of(Habit habit) {
        return switch (habit) {
            case TRAINING -> Optional.of(TREINO);
            case READING -> Optional.of(LEITURA);
            case SLEEP -> Optional.empty();
        };
    }
}
