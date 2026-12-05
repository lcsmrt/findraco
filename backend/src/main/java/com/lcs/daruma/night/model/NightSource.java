package com.lcs.daruma.night.model;

/** Where a fact came from: Claude's connector or the PWA. Stored as {@code mcp} or {@code pwa}. */
public enum NightSource {
    MCP("mcp"),
    PWA("pwa");

    private final String column;

    NightSource(String column) {
        this.column = column;
    }

    public String column() {
        return column;
    }

    public static NightSource ofColumn(String column) {
        for (NightSource source : values()) {
            if (source.column.equals(column)) {
                return source;
            }
        }
        throw new IllegalStateException("Unknown night source in the database: " + column);
    }
}
