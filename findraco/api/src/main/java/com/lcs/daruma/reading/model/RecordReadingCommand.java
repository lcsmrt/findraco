package com.lcs.daruma.reading.model;

import com.lcs.daruma.night.model.NightSource;
import java.time.LocalDate;
import java.time.ZoneId;
import org.jspecify.annotations.Nullable;

/**
 * Pages read of a book on a day. {@code key} names the record: sending it again corrects that reading (the newest is
 * effective); without it the server names the reading and answers the key.
 */
public record RecordReadingCommand(
        long bookId,
        int pages,
        @Nullable LocalDate day,
        @Nullable String key,
        @Nullable ZoneId zone,
        NightSource source) {}
