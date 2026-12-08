package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.PrefillPlanner;

/** A machine of the chosen gym with the rows its set list starts from. */
public record MachinePlanResponse(long id, String name, double baseKg, PrefillResponse prefill) {

    public static MachinePlanResponse of(PrefillPlanner.MachinePlan plan) {
        return new MachinePlanResponse(
                plan.machine().id(),
                plan.machine().name(),
                plan.machine().baseKg(),
                PrefillResponse.of(plan.prefill()));
    }
}
