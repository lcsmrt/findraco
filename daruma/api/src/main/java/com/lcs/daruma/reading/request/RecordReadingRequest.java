package com.lcs.daruma.reading.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * Records the pages read of a book on a day (the game day without {@code day}). Sending the same {@code key} again
 * corrects that reading; without it the server names the reading and answers the key.
 */
public record RecordReadingRequest(
        long bookId,
        @Min(1) @Max(2000) int pages,
        @Nullable LocalDate day,
        @Nullable @Size(max = 64) String key) {}
