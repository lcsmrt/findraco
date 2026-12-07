package com.lcs.daruma.profile.request;

import com.lcs.daruma.profile.model.Sex;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** What the player tells about themselves: only what is sent changes. */
public record UpdateProfileRequest(
        @Nullable LocalDate birthDate, @Nullable Sex sex) {}
