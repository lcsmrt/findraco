package com.lcs.findraco.shared.ratelimit;

/** Every limit the API enforces; each has its rule under {@code app.rate-limit.<name>}. */
public enum RateLimit {
    IMPORT_USER,
    MCP_USER
}
