package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.PersonalRecord;
import com.lcs.daruma.character.model.RecordKind;
import java.time.LocalDate;

/** A personal best with the day it happened. */
public record RecordResponse(RecordKind kind, String label, double value, String unit, LocalDate date) {

    public static RecordResponse of(PersonalRecord record) {
        if (record.kind() == RecordKind.E1RM) {
            String name = record.machine() == null ? record.exercise().displayName() : record.machine();
            String gym = record.gym() == null ? "" : " (" + record.gym() + ")";
            String side = record.unilateral() ? " · unilateral" : "";
            return new RecordResponse(record.kind(), name + gym + side, record.value(), "kg", record.date());
        }
        boolean run = record.kind() == RecordKind.GOOD_NIGHT_RUN;
        return new RecordResponse(
                record.kind(),
                run ? "Boas noites seguidas" : "Páginas em um dia",
                record.value(),
                run ? "noites" : "páginas",
                record.date());
    }
}
