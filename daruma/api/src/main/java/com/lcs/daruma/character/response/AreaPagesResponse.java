package com.lcs.daruma.character.response;

import com.lcs.daruma.reading.model.KnowledgeArea;

/** Pages read in one area of knowledge. */
public record AreaPagesResponse(KnowledgeArea area, String name, int pages) {}
