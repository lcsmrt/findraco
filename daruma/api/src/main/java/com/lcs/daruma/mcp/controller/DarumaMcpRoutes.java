package com.lcs.daruma.mcp.controller;

/**
 * The MCP server's routes, outside {@code /api}. The backend serves them under {@code /daruma}; the PWA's nginx maps
 * the public {@code /mcp} and {@code /.well-known/oauth-protected-resource} paths to these.
 */
public final class DarumaMcpRoutes {

    public static final String MCP = "/daruma/mcp";
    public static final String PROTECTED_RESOURCE_METADATA = "/daruma/.well-known/oauth-protected-resource";

    /** The path a client asks on Daruma's own host, which nginx maps to {@link #PROTECTED_RESOURCE_METADATA}. */
    public static final String PUBLIC_METADATA_FOR_MCP = "/.well-known/oauth-protected-resource/mcp";

    private DarumaMcpRoutes() {}
}
