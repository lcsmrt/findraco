package com.lcs.daruma.character.model;

import com.lcs.daruma.reading.model.KnowledgeArea;
import java.util.Map;

/** Wisdom is data only: pages in total and per area, and books finished. */
public record Sabedoria(int totalPages, Map<KnowledgeArea, Integer> pagesByArea, int booksFinished) {}
