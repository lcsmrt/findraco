package com.lcs.daruma.shared;

import com.lcs.daruma.support.AbstractIntegrationTest;
import com.lcs.daruma.support.OpenApiSnapshots;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;

/**
 * Daruma's API document is committed as {@code daruma/api/daruma-openapi.json}. Regenerate it on purpose with
 * {@code ./mvnw verify -Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true}.
 */
class DarumaOpenApiSnapshotIT extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void theGeneratedDarumaDocsMatchTheCommittedSnapshot() throws Exception {
        OpenApiSnapshots.verify(mockMvc, objectMapper, "/v3/api-docs", Path.of("daruma-openapi.json"));
    }
}
