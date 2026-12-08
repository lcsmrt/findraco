package com.lcs.daruma.character.model;

import java.util.List;
import java.util.Optional;

/** The companion's mood; the first rule that matches wins. */
public final class Companion {

    private static final double STRESSED_FROM = 60;
    private static final double TIRED_BELOW = 40;
    private static final double HAPPY_FROM = 70;

    private Companion() {}

    public static Mood mood(Status status, List<Condition> conditions, List<Achievement> recentAchievements) {
        boolean privado = has(conditions, ConditionCode.PRIVADO_DE_SONO);
        boolean energiaLow =
                status.energia().value().isPresent() && status.energia().value().getAsDouble() < TIRED_BELOW;
        if (!recentAchievements.isEmpty()) {
            return Mood.ORGULHOSO;
        }
        if (energiaLow || privado) {
            return Mood.CANSADO;
        }
        if (status.estresse().isPresent() && status.estresse().getAsDouble() >= STRESSED_FROM) {
            return Mood.ESTRESSADO;
        }
        if (has(conditions, ConditionCode.DESCANSADO)) {
            return Mood.DESCANSADO;
        }
        boolean energiaHigh =
                status.energia().value().isPresent() && status.energia().value().getAsDouble() >= HAPPY_FROM;
        boolean debuff = conditions.stream().anyMatch(c -> c.kind() == ConditionKind.DEBUFF);
        return energiaHigh && !debuff ? Mood.FELIZ : Mood.NORMAL;
    }

    /** Why the companion is in its mood, in a few words; none for the normal mood. */
    public static Optional<String> reason(Mood mood, Status status, List<Achievement> recentAchievements) {
        return switch (mood) {
            case ORGULHOSO -> recentAchievements.stream().map(Achievement::text).findFirst();
            case CANSADO ->
                status.energia().value().isPresent() && status.energia().value().getAsDouble() < TIRED_BELOW
                        ? Optional.of(energia(status))
                        : Optional.of("Privado de sono");
            case ESTRESSADO ->
                Optional.of("Estresse " + Math.round(status.estresse().orElse(0)));
            case DESCANSADO -> Optional.of("Descansado");
            case FELIZ -> Optional.of(energia(status));
            case NORMAL -> Optional.empty();
        };
    }

    private static String energia(Status status) {
        return "Energia " + Math.round(status.energia().value().orElse(0));
    }

    private static boolean has(List<Condition> conditions, ConditionCode code) {
        return conditions.stream().anyMatch(c -> c.code() == code);
    }
}
