package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** An effective reading; {@code firstRecorded} is the local time its key was first recorded. */
public record ReadingInput(String key, LocalDate day, long bookId, int pages, LocalDateTime firstRecorded) {}
