package com.lcs.findraco.shared;

import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.support.OpenApiSnapshots;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;

/**
 * Daruma's API document (its own endpoints and the Daruma sign-in) is committed as {@code findraco/api/daruma-openapi.json}.
 * Regenerate it on purpose with {@code ./mvnw verify -Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true}.
 */
class DarumaOpenApiSnapshotIT extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void theGeneratedDarumaDocsMatchTheCommittedSnapshot() throws Exception {
        OpenApiSnapshots.verify(mockMvc, objectMapper, "/v3/api-docs/daruma", Path.of("daruma-openapi.json"));
    }
}
