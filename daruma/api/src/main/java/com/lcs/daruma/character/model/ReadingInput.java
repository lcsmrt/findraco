package com.lcs.daruma.character.model;

import java.time.LocalDate;

public record ReadingInput(String key, LocalDate day, long bookId, int pages) {}
