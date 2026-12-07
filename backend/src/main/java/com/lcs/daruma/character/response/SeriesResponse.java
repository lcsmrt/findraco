package com.lcs.daruma.character.response;

import java.util.List;

/** The value of each attribute at the end of each of the last 12 months, oldest first; none where it had no value. */
public record SeriesResponse(List<String> months, List<Double> vigor, List<Double> forca, List<Double> resistencia) {}
