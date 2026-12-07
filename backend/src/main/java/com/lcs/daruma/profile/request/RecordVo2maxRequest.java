package com.lcs.daruma.profile.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * A VO2max measurement: {@code source} is {@code lab}, {@code watch} or {@code cooper}. Lab and watch send the
 * {@code value} in ml/kg/min; a Cooper run sends {@code cooperDistanceMeters} (500 to 5000) and the system converts
 * it. Without {@code day} it is the game's today.
 */
public record RecordVo2maxRequest(
        @NotNull @Size(max = 6) @Pattern(regexp = "lab|watch|cooper")
        String source,

        @Nullable Double value,
        @Nullable @Min(500) @Max(5000) Integer cooperDistanceMeters,
        @Nullable LocalDate day) {}
