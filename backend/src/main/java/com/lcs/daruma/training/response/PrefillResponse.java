package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.PrefillPlanner;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What a machine's rows start from: one row per set, the hint when the load is left empty and the next load of each
 * routine that lists the exercise (none for a chain, a hint or a new machine).
 */
public record PrefillResponse(
        PrefillPlanner.Kind kind,
        List<PrefillSetResponse> sets,
        @Nullable String hint,
        List<SuggestionResponse> suggestions) {

    public static PrefillResponse of(PrefillPlanner.Prefill prefill) {
        return new PrefillResponse(
                prefill.kind(),
                rows(prefill.sets()),
                prefill.hint(),
                prefill.suggestions().stream()
                        .map(s -> new SuggestionResponse(s.routine(), rows(s.sets()), s.line()))
                        .toList());
    }

    private static List<PrefillSetResponse> rows(List<PrefillPlanner.PrefillSet> sets) {
        return sets.stream()
                .map(set -> new PrefillSetResponse(set.addedKg(), set.reps(), set.unilateral()))
                .toList();
    }
}
