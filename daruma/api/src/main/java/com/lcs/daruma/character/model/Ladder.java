package com.lcs.daruma.character.model;

import java.util.List;
import java.util.OptionalDouble;

/** The one ladder: a 0-100 position becomes one of 32 steps (8 tiers by 4 divisions). Tier starts are a parameter. */
public final class Ladder {

    public static final List<String> TIERS = List.of(
            "Iniciante", "Praticante", "Intermediário", "Experiente", "Avançado", "Mestre", "Grão-mestre", "Lenda");

    /** Index 0 is the lowest division. */
    static final List<String> DIVISIONS = List.of("IV", "III", "II", "I");

    static final int STEPS = 32;

    private Ladder() {}

    public static Level level(double position, List<Double> tierStarts) {
        double clamped = Math.min(100, Math.max(0, position));
        int tier = 0;
        while (tier + 1 < tierStarts.size() && tierStarts.get(tier + 1) <= clamped) {
            tier++;
        }
        double quarter = width(tier, tierStarts) / DIVISIONS.size();
        int division = Math.min(DIVISIONS.size() - 1, (int) Math.floor((clamped - tierStarts.get(tier)) / quarter));
        return new Level(clamped, tier * DIVISIONS.size() + division);
    }

    /** The position at which the next step starts; empty at the top. */
    public static OptionalDouble nextStart(Level level, List<Double> tierStarts) {
        return level.step() >= STEPS - 1
                ? OptionalDouble.empty()
                : OptionalDouble.of(stepStart(level.step() + 1, tierStarts));
    }

    public static double stepStart(int step, List<Double> tierStarts) {
        int tier = step / DIVISIONS.size();
        return tierStarts.get(tier) + (step % DIVISIONS.size()) * width(tier, tierStarts) / DIVISIONS.size();
    }

    private static double width(int tier, List<Double> tierStarts) {
        double end = tier + 1 < tierStarts.size() ? tierStarts.get(tier + 1) : 100;
        return end - tierStarts.get(tier);
    }
}
