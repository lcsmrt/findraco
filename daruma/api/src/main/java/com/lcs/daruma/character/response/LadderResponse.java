package com.lcs.daruma.character.response;

import java.util.List;

/** The ladder: the tier names, lowest first, and the position each tier starts at. */
public record LadderResponse(List<String> tiers, List<Double> starts) {}
