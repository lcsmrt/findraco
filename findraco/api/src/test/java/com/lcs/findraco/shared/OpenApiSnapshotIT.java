package com.lcs.findraco.shared;

import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.support.OpenApiSnapshots;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;

/**
 * The generated API docs are the contract, committed as {@code findraco/api/openapi.json}. A change to them
 * fails here with the diff until the snapshot is regenerated on purpose:
 * {@code ./mvnw verify -Dit.test=OpenApiSnapshotIT -Dopenapi.update=true}.
 */
class OpenApiSnapshotIT extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void theGeneratedDocsMatchTheCommittedSnapshot() throws Exception {
        OpenApiSnapshots.verify(mockMvc, objectMapper, "/v3/api-docs", Path.of("openapi.json"));
    }
}
