package com.lcs.daruma.character.response;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The level of each attribute at the end of each of the last 12 months, oldest first; none where it had no level. */
public record SeriesResponse(
        List<String> months,
        List<@Nullable SeriesPointResponse> vigor,
        List<@Nullable SeriesPointResponse> forca,
        List<@Nullable SeriesPointResponse> resistencia,
        List<@Nullable SeriesPointResponse> sabedoria) {}
