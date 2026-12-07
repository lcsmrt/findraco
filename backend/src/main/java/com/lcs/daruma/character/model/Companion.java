package com.lcs.daruma.character.model;

import java.util.List;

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

    private static boolean has(List<Condition> conditions, ConditionCode code) {
        return conditions.stream().anyMatch(c -> c.code() == code);
    }
}
