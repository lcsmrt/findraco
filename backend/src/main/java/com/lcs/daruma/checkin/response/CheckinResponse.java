package com.lcs.daruma.checkin.response;

import com.lcs.daruma.character.model.CheckinInput;
import java.time.LocalDate;

/** The check-in stored for a game day. */
public record CheckinResponse(LocalDate day, int sleepQuality, int stress, int fatigue, int soreness) {

    public static CheckinResponse of(CheckinInput checkin) {
        return new CheckinResponse(
                checkin.day(), checkin.sleepQuality(), checkin.stress(), checkin.fatigue(), checkin.soreness());
    }
}
