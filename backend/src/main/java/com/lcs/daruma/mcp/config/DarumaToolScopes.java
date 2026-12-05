package com.lcs.daruma.mcp.config;

import com.lcs.daruma.mcp.tool.DarumaTool;
import com.lcs.daruma.mcp.tool.DarumaToolSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** The scope each tool needs, taken from the same table that declares the tools. */
public record DarumaToolScopes(Map<String, String> byTool) {

    public static DarumaToolScopes of(List<DarumaToolSet> sets) {
        return new DarumaToolScopes(sets.stream()
                .flatMap(set -> set.tools().stream())
                .collect(Collectors.toUnmodifiableMap(DarumaTool::name, DarumaTool::scope)));
    }

    public Optional<String> scopeOf(String tool) {
        return Optional.ofNullable(byTool.get(tool));
    }

    /** The scopes a token must hold to be offered every tool: what the challenge asks a client to request. */
    public static final String ALL = String.join(" ", DarumaTool.READ, DarumaTool.WRITE);
}
