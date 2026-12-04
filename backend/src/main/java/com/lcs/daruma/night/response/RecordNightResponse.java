package com.lcs.daruma.night.response;

import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.score.model.CharacterSheet;
import com.lcs.daruma.score.response.CharacterResponse;
import java.time.LocalDate;

/** The outcome of recording a night: what was stored, the XP it earned and the character afterwards. */
public record RecordNightResponse(LocalDate night, NightResult result, int xpGained, CharacterResponse character) {

    public static RecordNightResponse from(LocalDate night, NightResult result, int xpGained, CharacterSheet sheet) {
        return new RecordNightResponse(night, result, xpGained, CharacterResponse.from(sheet));
    }
}
