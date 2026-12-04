package com.lcs.daruma.mcp.response;

import com.lcs.daruma.pause.response.PauseResponse;
import java.util.List;

/** The planned pauses of the player and a narration built from a fixed template. */
public record McpPausesResponse(List<PauseResponse> pausas, String narracao) {}
