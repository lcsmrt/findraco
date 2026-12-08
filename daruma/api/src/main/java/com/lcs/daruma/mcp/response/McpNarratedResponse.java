package com.lcs.daruma.mcp.response;

/** What a write tool answers Claude: the structured result of the rule and the template narration to read out. */
public record McpNarratedResponse<T>(T result, String narracao) {}
