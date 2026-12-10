package com.lcs.daruma.character.model;

import com.lcs.daruma.reading.model.KnowledgeArea;
import java.util.Map;
import java.util.OptionalInt;

/**
 * Wisdom: pages in total and per area and books finished (all time), and the level of the pages of the last year.
 * {@code nextPages} are the pages in a year that reach the next division.
 */
public record Sabedoria(
        int totalPages,
        int pagesYear,
        Map<KnowledgeArea, Integer> pagesByArea,
        int booksFinished,
        Level level,
        OptionalInt nextPages) {}
