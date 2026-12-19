package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.StrengthView;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A line's strength under one rep filter: the points (oldest first), the headline ({@code stale} when no session of the
 * last 60 days backs it), the change from the first point and how many sets the filter left out.
 */
public record EvolutionViewResponse(
        List<StrengthPointResponse> points,
        @Nullable StrengthHeadlineResponse headline,
        boolean stale,
        @Nullable Double changeKg,
        int hiddenSets) {

    public static EvolutionViewResponse of(StrengthView view) {
        return new EvolutionViewResponse(
                view.points().stream().map(StrengthPointResponse::of).toList(),
                view.headline().map(StrengthHeadlineResponse::of).orElse(null),
                view.stale(),
                view.changeKg().isPresent() ? view.changeKg().getAsDouble() : null,
                view.hiddenSets());
    }
}
