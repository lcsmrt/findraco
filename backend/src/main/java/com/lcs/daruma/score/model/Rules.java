package com.lcs.daruma.score.model;

/**
 * The game's rules, global and versioned: they change for balance and realism, never per player. A change of any
 * value ships with a new {@code version}, and every score is recomputed from the facts under the rules in force.
 */
// SPEC_DEVIATION: design.md lists a closeDaysAfterWeek value; the week closes in NightClock, the one place that
// knows the deadline, so the rules hold no second copy of it.
// Reason: two sources for the same boundary could disagree.
public record Rules(
        int version,
        int xpPerFiz,
        int returnBonus,
        int returnWindowNights,
        int weeklyBonus,
        int weeklyGoal,
        int hpPerFailure,
        int hpWindowNights,
        int levelCostStep) {

    public static final Rules CURRENT = new Rules(1, 10, 10, 2, 30, 5, 15, 7, 50);

    /** Total XP at which {@code level} is reached: {@code levelCostStep / 2 * level * (level - 1)}, 25 x L x (L - 1) now. */
    public int xpToReach(int level) {
        return levelCostStep * level * (level - 1) / 2;
    }
}
