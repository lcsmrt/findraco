package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.Achievement;
import com.lcs.daruma.character.model.AchievementKind;
import java.time.LocalDate;

/** Something to be proud of from the last two days. */
public record AchievementResponse(AchievementKind kind, String text, LocalDate date) {

    public static AchievementResponse of(Achievement achievement) {
        return new AchievementResponse(achievement.kind(), achievement.text(), achievement.date());
    }
}
