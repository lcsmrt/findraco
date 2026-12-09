package com.lcs.daruma.mcp.controller;

import com.lcs.bff.BffProperties;
import com.lcs.daruma.mcp.tool.DarumaTool;
import com.lcs.daruma.shared.config.DarumaAuthProperties;
import io.swagger.v3.oas.annotations.Hidden;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The protected-resource metadata of Daruma's MCP endpoint (RFC 9728): which resource this is, who issues its tokens
 * (the account) and which scopes a client may ask for. {@code daruma.sensitive} exists at the issuer but no v0 tool needs it, so it
 * is not advertised: clients request every scope listed. The members are named by the RFC (snake_case), so the body
 * is a map, not a record. Not part of any API document.
 */
@RestController
@Hidden
public class DarumaProtectedResourceMetadataController {

    private final DarumaAuthProperties properties;
    private final BffProperties bff;

    public DarumaProtectedResourceMetadataController(DarumaAuthProperties properties, BffProperties bff) {
        this.properties = properties;
        this.bff = bff;
    }

    @GetMapping(DarumaMcpRoutes.PROTECTED_RESOURCE_METADATA)
    public ResponseEntity<Map<String, Object>> getMetadata() {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("resource", properties.mcpResource().toString());
        metadata.put("authorization_servers", List.of(bff.account().issuer().toString()));
        metadata.put("scopes_supported", List.of(DarumaTool.READ, DarumaTool.WRITE));
        metadata.put("bearer_methods_supported", List.of("header"));
        return ResponseEntity.ok(metadata);
    }
}
