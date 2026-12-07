package com.lcs.daruma.account.response;

import java.util.List;
import java.util.Map;

/**
 * Everything Daruma holds about the player: the v0 night facts (corrections included) and, table by table, every
 * v1 fact and configuration row as stored. Each fact row carries the zone it was recorded in and, for the fact
 * tables, the rules version.
 */
public record ExportResponse(List<ExportFactResponse> facts, Map<String, List<Map<String, Object>>> records) {}
