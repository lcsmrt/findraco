package com.lcs.findraco.transaction.service;

/**
 * How many transactions, items and recurrence definitions point at one category; {@code items} counts the items of
 * transactions and of series alike.
 */
public record CategoryReferenceCounts(long transactions, long items, long recurrenceDefinitions) {}
