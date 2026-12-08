package com.lcs.daruma.profile.response;

import com.lcs.daruma.profile.model.Profile;
import com.lcs.daruma.profile.model.Sex;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** The profile as stored: the companion ({@code cat} or {@code dog}) and what the rulers need. */
public record ProfileResponse(
        @Nullable LocalDate birthDate, @Nullable Sex sex, String companion) {

    public static ProfileResponse of(Profile profile) {
        return new ProfileResponse(
                profile.birthDate(), profile.sex(), profile.animal().column());
    }
}
