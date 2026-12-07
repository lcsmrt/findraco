package com.lcs.daruma.character.response;

import java.util.List;

/** Sabedoria is data only: pages in total and per area (the areas with pages, most first), books finished. */
public record SabediriaResponse(int totalPages, List<AreaPagesResponse> byArea, int booksFinished) {}
