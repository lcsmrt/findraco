package com.lcs.findraco.mcp.response;

import com.lcs.findraco.transaction.response.TransactionItemResponse;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

/** One line of a transaction's breakdown as Claude reads it. */
public record McpItemResponse(
        String description,
        BigDecimal amount,
        Integer quantity,
        @Nullable String category) {

    public static McpItemResponse from(TransactionItemResponse item) {
        return new McpItemResponse(
                item.description(),
                item.amount(),
                item.quantity(),
                item.category() == null ? null : item.category().description());
    }
}
