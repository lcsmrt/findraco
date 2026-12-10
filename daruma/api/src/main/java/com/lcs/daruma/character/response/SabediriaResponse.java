package com.lcs.daruma.character.response;

import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Sabedoria: pages in total and per area (the areas with pages, most first) and books finished, all time; the level
 * ranks the pages of the last year, and {@code nextPages} are the pages in a year that reach the next division.
 */
public record SabediriaResponse(
        int totalPages,
        int pagesYear,
        List<AreaPagesResponse> byArea,
        int booksFinished,
        LevelResponse level,
        @Nullable Integer nextPages) {}
