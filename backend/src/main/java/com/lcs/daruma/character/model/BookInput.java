package com.lcs.daruma.character.model;

import com.lcs.daruma.reading.model.KnowledgeArea;

public record BookInput(long id, String title, KnowledgeArea area, int totalPages) {}
