package com.lcs.daruma.profile.response;

import com.lcs.daruma.profile.model.Sex;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** Everything the profile screen edits: who the player is, the targets in force and the latest measurements. */
public record ProfileDetailResponse(
        @Nullable LocalDate birthDate,
        @Nullable Sex sex,
        String companion,
        TargetsInForceResponse targets,
        @Nullable WeightResponse weight,
        @Nullable Vo2maxResponse vo2max) {}
