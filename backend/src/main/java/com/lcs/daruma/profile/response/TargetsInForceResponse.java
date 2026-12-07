package com.lcs.daruma.profile.response;

import com.lcs.daruma.character.model.SettingsInput;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/**
 * The targets in force today: from which day the row applies ({@code null} while the defaults do) and its values;
 * the wake times are {@code HH:mm} texts keyed by weekday.
 */
public record TargetsInForceResponse(
        @Nullable LocalDate effectiveFrom, int trainingPerWeek, int readingDaysPerWeek, Map<DayOfWeek, String> wake) {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    public static TargetsInForceResponse of(SettingsInput row) {
        return new TargetsInForceResponse(
                row.effectiveFrom().equals(LocalDate.MIN) ? null : row.effectiveFrom(),
                row.trainingPerWeek(),
                row.readingDaysPerWeek(),
                row.wake().entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> HH_MM.format(entry.getValue()),
                                (a, b) -> a,
                                () -> new EnumMap<>(DayOfWeek.class))));
    }
}
