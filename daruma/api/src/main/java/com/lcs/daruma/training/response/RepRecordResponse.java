package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.RepRecord;
import java.time.LocalDate;

/** The heaviest load for a number of reps, as told (the added load for a bodyweight exercise), and its first day. */
public record RepRecordResponse(int reps, double kg, LocalDate day) {

    public static RepRecordResponse of(RepRecord record) {
        return new RepRecordResponse(record.reps(), record.kg(), record.day());
    }
}
