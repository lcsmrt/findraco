package com.lcs.daruma.mcp.response;

import com.lcs.daruma.score.response.CharacterResponse;

/** What a tool answers when it reads the character: the character and a narration built from a fixed template. */
public record McpCharacterResponse(CharacterResponse character, String narracao) {}
