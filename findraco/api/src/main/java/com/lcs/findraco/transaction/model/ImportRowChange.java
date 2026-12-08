package com.lcs.findraco.transaction.model;

import com.lcs.findraco.category.model.Category;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What a member sets on a row of the review: the whole editable state of the row, so an absent category means no
 * category.
 *
 * @param people who the row's expense is attributed to; members or contacts, never both in one entry.
 * @param linkTarget the transaction a LINK row confirms; null on any other action.
 */
public record ImportRowChange(
        ImportAction action,
        String description,
        @Nullable Category category,
        @Nullable TransactionKind kind,
        List<Share> people,
        @Nullable Transaction linkTarget) {}
