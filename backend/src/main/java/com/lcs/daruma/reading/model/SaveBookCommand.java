package com.lcs.daruma.reading.model;

import org.jspecify.annotations.Nullable;

/**
 * A book as told: with an {@code id} it updates that book, without it creates one. {@code area} is a knowledge area by
 * code or Portuguese name; a book needs a genre or a difficulty (1 to 5).
 */
public record SaveBookCommand(
        @Nullable Long id,
        String title,
        String author,
        int totalPages,
        String area,
        @Nullable String genre,
        @Nullable Integer difficulty) {}
