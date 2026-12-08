package com.lcs.daruma.checkin.response;

import com.lcs.daruma.character.model.CheckinInput;
import com.lcs.daruma.checkin.model.SleepQualityScale;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * The check-in stored for a game day; {@code sleepQuality} is told (1 péssima to 7 muito bem), the others 1 nenhum to 7
 * máximo. {@code fadiga} and {@code estresse} (0-100) are the player's current values once the character service
 * answered, whether or not Início shows them; {@code estresse} is absent without a recent check-in.
 */
public record CheckinResponse(
        LocalDate day,

        @Schema(description = "Qualidade do sono: 1 péssima a 7 muito bem.")
        int sleepQuality,

        int stress,
        int fatigue,
        int soreness,
        @Nullable Integer fadiga,
        @Nullable Integer estresse) {

    public static CheckinResponse of(CheckinInput checkin) {
        return new CheckinResponse(
                checkin.day(),
                SleepQualityScale.toTold(checkin.sleepQuality()),
                checkin.stress(),
                checkin.fatigue(),
                checkin.soreness(),
                null,
                null);
    }

    /** The same answer with the status the check-in leaves. */
    public CheckinResponse withStatus(int newFadiga, @Nullable Integer newEstresse) {
        return new CheckinResponse(day, sleepQuality, stress, fatigue, soreness, newFadiga, newEstresse);
    }
}
