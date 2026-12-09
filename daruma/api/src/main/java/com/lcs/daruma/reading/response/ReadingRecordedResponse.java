package com.lcs.daruma.reading.response;

import java.time.LocalDate;

/** A reading stored: its key (send it again to correct the reading), the day, the book and the pages. */
public record ReadingRecordedResponse(String key, LocalDate day, long bookId, String title, int pages) {}
