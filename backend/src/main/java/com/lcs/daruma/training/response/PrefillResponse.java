package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.PrefillPlanner;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** What a machine's rows start from: one row per set, and the hint when the load is left empty. */
public record PrefillResponse(
        PrefillPlanner.Kind kind,
        List<PrefillSetResponse> sets,
        @Nullable String hint) {

    public static PrefillResponse of(PrefillPlanner.Prefill prefill) {
        return new PrefillResponse(
                prefill.kind(),
                prefill.sets().stream()
                        .map(set -> new PrefillSetResponse(set.addedKg(), set.reps(), set.unilateral()))
                        .toList(),
                prefill.hint());
    }
}
