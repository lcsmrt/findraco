package com.lcs.daruma.account.response;

import java.util.List;

/** Everything Daruma holds about the player: every fact (corrections included). */
public record ExportResponse(List<ExportFactResponse> facts) {}
