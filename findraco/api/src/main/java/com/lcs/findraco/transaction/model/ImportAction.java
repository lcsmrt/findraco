package com.lcs.findraco.transaction.model;

/** What a review does with a bank row once confirmed. */
public enum ImportAction {
    /** Creates a new transaction. */
    IMPORT,
    /** Gives the row's bank reference to an existing transaction, and creates nothing. */
    LINK,
    /** Leaves the row out. */
    IGNORE,
    /** The row's bank reference is already in the plan, or repeats an earlier row of the file; fixed. */
    ALREADY_IMPORTED
}
