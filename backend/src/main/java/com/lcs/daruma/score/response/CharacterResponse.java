package com.lcs.daruma.score.response;

import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.score.model.CharacterSheet;
import com.lcs.daruma.score.model.Score;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * The character and the week, everything the screen and a tool reply need and nothing the client has to compute.
 * {@code defaultNight} is the night a bare record would hit and {@code defaultNightResult} what it already says.
 */
public record CharacterResponse(
        int rulesVersion,
        int level,
        int xp,
        int xpIntoLevel,
        int xpForNextLevel,
        int hp,
        FocusResponse focus,
        List<AreaResponse> areas,
        WeekResponse week,
        List<OpenNightResponse> openNights,
        LocalDate defaultNight,
        @Nullable NightResult defaultNightResult) {

    public static CharacterResponse from(CharacterSheet sheet) {
        Score score = sheet.score();
        return new CharacterResponse(
                sheet.rulesVersion(),
                score.level(),
                score.xp(),
                score.xpIntoLevel(),
                score.xpForNextLevel(),
                score.hp(),
                new FocusResponse("sono", "corpo"),
                List.of(new AreaResponse("corpo", "Corpo", true), new AreaResponse("financas", "Finanças", false)),
                new WeekResponse(
                        score.week().start(),
                        score.week().nights().stream()
                                .map(night -> new WeekNightResponse(night.night(), night.state()))
                                .toList(),
                        score.week().done(),
                        score.week().goal()),
                score.openNights().stream()
                        .map(open -> new OpenNightResponse(
                                open.night(), open.deadline().toOffsetDateTime()))
                        .toList(),
                sheet.defaultNight(),
                sheet.defaultNightResult());
    }
}
