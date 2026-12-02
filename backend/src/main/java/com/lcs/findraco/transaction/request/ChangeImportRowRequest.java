package com.lcs.findraco.transaction.request;

import com.lcs.findraco.transaction.model.ImportAction;
import com.lcs.findraco.transaction.model.TransactionKind;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What a member chooses for a row of the review: the whole editable state of the row, so an absent {@code categoryId}
 * or {@code kind} means none.
 *
 * @param linkTransactionId the transaction a LINK row confirms; one of the row's candidates.
 */
public record ChangeImportRowRequest(
        @NotNull(message = "Action cannot be null.") ImportAction action,

        @NotBlank(message = "Description cannot be blank.")
        @Size(max = 255, message = "Description cannot exceed 255 characters.")
        String description,

        @Nullable Long categoryId,
        @Nullable TransactionKind kind,

        @NotNull(message = "People cannot be null.")
        @Size(min = 1, max = 50, message = "A row is attributed to between 1 and 50 people.")
        @Valid
        List<ImportPersonRequest> people,

        @Nullable Long linkTransactionId) {}
