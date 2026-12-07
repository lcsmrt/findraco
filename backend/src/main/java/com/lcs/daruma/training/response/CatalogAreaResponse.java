package com.lcs.daruma.training.response;

import com.lcs.daruma.reading.model.KnowledgeArea;

/** An area of knowledge a book can belong to. */
public record CatalogAreaResponse(KnowledgeArea code, String name) {}
