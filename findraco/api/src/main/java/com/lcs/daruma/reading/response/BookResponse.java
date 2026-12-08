package com.lcs.daruma.reading.response;

import org.jspecify.annotations.Nullable;

/** A book of the player: its id (to record readings), its area and what classifies it. */
public record BookResponse(
        long id,
        String title,
        String author,
        int totalPages,
        String area,
        @Nullable String genre,
        @Nullable Integer difficulty) {}
