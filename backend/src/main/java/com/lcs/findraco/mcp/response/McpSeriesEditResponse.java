package com.lcs.findraco.mcp.response;

import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * An edit that reached more than one occurrence of a series: the occurrence it was asked about as it stands now, how
 * many occurrences took the change, and the ones it left as they were (confirmed or marked with a kind), which the
 * note names so the caller does not read the occurrence as changed when it was skipped.
 */
public record McpSeriesEditResponse(
        String plan,
        McpTransactionResponse transaction,
        int changed,
        List<Long> skippedIds,
        @Nullable String note) {}
