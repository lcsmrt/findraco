package com.lcs.daruma.mcp.tool;

import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.util.Map;

/**
 * One Daruma tool: its name, the scope a token needs to call it, its description and input schema, and what it runs.
 * The same table feeds the server and the scope filter, so a tool cannot be declared without a scope.
 */
public record DarumaTool(
        String name,
        String scope,
        String title,
        String description,
        boolean readOnly,
        String inputSchema,
        Handler handler) {

    /** Scope of a tool that only reads. */
    public static final String READ = "daruma.read";

    /** Scope of a tool that records or changes something. */
    public static final String WRITE = "daruma.write";

    /** The input schema of a tool without arguments. */
    public static final String NO_ARGUMENTS = "{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}";

    @FunctionalInterface
    public interface Handler {
        CallToolResult handle(Map<String, Object> arguments);
    }
}
