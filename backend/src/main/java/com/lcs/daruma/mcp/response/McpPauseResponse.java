package com.lcs.daruma.mcp.response;

import com.lcs.daruma.pause.response.PauseResponse;

/** What a tool answers after planning a pause: the pause and a narration built from a fixed template. */
public record McpPauseResponse(PauseResponse pausa, String narracao) {}
