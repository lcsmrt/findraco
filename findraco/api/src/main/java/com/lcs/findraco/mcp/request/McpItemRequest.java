package com.lcs.findraco.mcp.request;

import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

/**
 * One line of a transaction's breakdown as Claude passes it: the category is a name, resolved against the plan.
 *
 * @param description what the line is, up to 255 characters.
 * @param amount the line's total, positive with at most 2 decimal places.
 * @param category the category's name (see list_categories); the line has none when omitted.
 * @param quantity how many units the amount covers; once when omitted.
 */
public record McpItemRequest(
        @Size(max = 255, message = "Item description cannot exceed 255 characters.")
        String description,

        BigDecimal amount,

        @Nullable @Size(max = 255, message = "Item category cannot exceed 255 characters.")
        String category,

        @Nullable Integer quantity) {}
