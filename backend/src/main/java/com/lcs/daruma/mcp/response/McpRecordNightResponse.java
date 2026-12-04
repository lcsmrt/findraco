package com.lcs.daruma.mcp.response;

import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.score.response.CharacterResponse;
import java.time.LocalDate;

/**
 * What a tool answers after recording or withdrawing a night: the night, the result, the XP gained, the character
 * (level, HP, the week's progress and the nights still waiting for a record) and a narration from a fixed template.
 */
public record McpRecordNightResponse(
        LocalDate night, NightResult result, int xpGained, CharacterResponse character, String narracao) {}
