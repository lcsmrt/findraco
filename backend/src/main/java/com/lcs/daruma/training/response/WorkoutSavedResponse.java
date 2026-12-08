package com.lcs.daruma.training.response;

import java.util.List;

/** A workout saved from the app and the equivalences it offers to store. */
public record WorkoutSavedResponse(WorkoutRecordedResponse session, List<EquivalenceProposalResponse> proposals) {}
