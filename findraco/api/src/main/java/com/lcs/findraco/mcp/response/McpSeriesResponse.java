package com.lcs.findraco.mcp.response;

import com.lcs.findraco.transaction.model.RecurrenceMode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A series just created as Claude reads it: what it is, its first and last occurrence (no last date for an open-ended
 * one, which keeps generating), how many occurrences exist now and the items each one carries.
 */
public record McpSeriesResponse(
        String plan,
        String description,
        BigDecimal amount,
        RecurrenceMode mode,
        LocalDate firstDate,
        @Nullable LocalDate lastDate,
        int count,
        List<McpItemResponse> items) {}
