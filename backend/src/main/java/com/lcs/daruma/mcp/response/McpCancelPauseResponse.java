package com.lcs.daruma.mcp.response;

import com.lcs.daruma.pause.response.CancelPauseResponse;

/** What a tool answers after cancelling a pause, and a narration built from a fixed template. */
public record McpCancelPauseResponse(CancelPauseResponse pausa, String narracao) {}
