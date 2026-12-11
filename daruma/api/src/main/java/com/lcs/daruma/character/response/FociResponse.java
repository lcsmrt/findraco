package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.Habit;
import java.util.List;
import java.util.Locale;

/** The habits in focus after a choice or a release, as codes ({@code sleep}, {@code training}, {@code reading}). */
public record FociResponse(List<String> foci) {

    public static FociResponse of(List<Habit> foci) {
        return new FociResponse(foci.stream()
                .map(habit -> habit.name().toLowerCase(Locale.ROOT))
                .toList());
    }
}
