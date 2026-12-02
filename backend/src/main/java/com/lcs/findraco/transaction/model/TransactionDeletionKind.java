package com.lcs.findraco.transaction.model;

/** What a deletion was asked on: one transaction, a scope of a series, or the rows an import created. */
public enum TransactionDeletionKind {
    TRANSACTION,
    SERIES,
    IMPORT
}
