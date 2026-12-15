package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.PersonalRecord;
import com.lcs.daruma.character.model.RecordKind;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * A personal best with the day it happened; a heaviest set carries its load in {@code value} and its {@code reps}, and
 * {@code bodyweight} when that load is what was added to the body.
 */
public record RecordResponse(
        RecordKind kind,
        String label,
        double value,
        String unit,
        @Nullable Integer reps,
        boolean bodyweight,
        LocalDate date) {

    public static RecordResponse of(PersonalRecord record) {
        if (record.kind() == RecordKind.HEAVIEST_SET) {
            String name = record.machine() == null ? record.exercise().displayName() : record.machine();
            String gym = record.gym() == null ? "" : " (" + record.gym() + ")";
            String side = record.unilateral() ? " · unilateral" : "";
            return new RecordResponse(
                    record.kind(),
                    name + gym + side,
                    record.value(),
                    "kg",
                    record.reps(),
                    record.exercise() != null && record.exercise().bodyweight(),
                    record.date());
        }
        boolean run = record.kind() == RecordKind.GOOD_NIGHT_RUN;
        return new RecordResponse(
                record.kind(),
                run ? "Boas noites seguidas" : "Páginas em um dia",
                record.value(),
                run ? "noites" : "páginas",
                null,
                false,
                record.date());
    }
}
