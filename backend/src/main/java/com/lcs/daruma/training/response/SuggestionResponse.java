package com.lcs.daruma.training.response;

import java.util.List;

/** The next load a routine proposes for a machine: its code, the rows to prefill and the line that says why. */
public record SuggestionResponse(String routine, List<PrefillSetResponse> sets, String line) {}
