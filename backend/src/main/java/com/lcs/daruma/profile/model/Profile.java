package com.lcs.daruma.profile.model;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** Who the player is for the rulers (birth date, sex, either may be missing) and the companion they chose. */
public record Profile(
        @Nullable LocalDate birthDate, @Nullable Sex sex, Animal animal) {}
