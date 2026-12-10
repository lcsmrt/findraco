package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.Level;
import org.jspecify.annotations.Nullable;

/**
 * A step of the one ladder: its name ("Praticante III"), tier and division, the step 1-32 and the position 0-100 it
 * came from. {@code next} is the name of the step above, null at Lenda I.
 */
public record LevelResponse(
        String name,
        String tier,
        String division,
        int step,
        double position,
        @Nullable String next) {

    public static LevelResponse of(Level level) {
        return new LevelResponse(
                level.name(),
                level.tier(),
                level.division(),
                level.step() + 1,
                level.position(),
                level.next().orElse(null));
    }
}
