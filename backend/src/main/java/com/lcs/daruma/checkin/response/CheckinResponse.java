package com.lcs.daruma.checkin.response;

import com.lcs.daruma.character.model.CheckinInput;
import com.lcs.daruma.checkin.model.SleepQualityScale;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

/** The check-in stored for a game day; {@code sleepQuality} is told (1 péssima to 7 muito bem), the others 1 nenhum to 7 máximo. */
public record CheckinResponse(
        LocalDate day,

        @Schema(description = "Qualidade do sono: 1 péssima a 7 muito bem.")
        int sleepQuality,

        int stress,
        int fatigue,
        int soreness) {

    public static CheckinResponse of(CheckinInput checkin) {
        return new CheckinResponse(
                checkin.day(),
                SleepQualityScale.toTold(checkin.sleepQuality()),
                checkin.stress(),
                checkin.fatigue(),
                checkin.soreness());
    }
}
