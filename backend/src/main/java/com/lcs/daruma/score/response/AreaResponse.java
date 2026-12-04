package com.lcs.daruma.score.response;

/** An area of life on the screen; {@code scored} is false for one that shows no points yet (Finanças in v0). */
public record AreaResponse(String area, String label, boolean scored) {}
