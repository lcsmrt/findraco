package com.lcs.findraco.transaction.response;

/** What a commit did: transactions created, existing ones linked, and rows left out (ignored or already imported). */
public record ImportCommitResponse(int created, int linked, int ignored) {}
