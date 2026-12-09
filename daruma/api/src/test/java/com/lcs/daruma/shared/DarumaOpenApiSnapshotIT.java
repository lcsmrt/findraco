package com.lcs.daruma.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.lcs.daruma.support.AbstractIntegrationTest;
import com.lcs.daruma.support.OpenApiSnapshots;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Daruma's API document is committed as {@code daruma/api/daruma-openapi.json}. Regenerate it on purpose with
 * {@code ./mvnw verify -Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true}.
 */
class DarumaOpenApiSnapshotIT extends AbstractIntegrationTest {

    private static final Pattern CREDENTIAL_ROUTE =
            Pattern.compile("(?i)(/auth/|log-?in|sign-?in|sign-?up|password|/session)");

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void theGeneratedDarumaDocsMatchTheCommittedSnapshot() throws Exception {
        OpenApiSnapshots.verify(mockMvc, objectMapper, "/v3/api-docs", Path.of("daruma-openapi.json"));
    }

    /** The account signs the player in: Daruma has no sign-in, sign-up, password or session route of its own. */
    @Test
    void contractHasNoCredentialRoutes() throws Exception {
        JsonNode paths = objectMapper
                .readTree(mockMvc.perform(get("/v3/api-docs"))
                        .andReturn()
                        .getResponse()
                        .getContentAsString())
                .path("paths");

        List<String> routes = new ArrayList<>();
        paths.properties()
                .forEach(path -> path.getValue()
                        .properties()
                        .forEach(operation ->
                                routes.add(operation.getKey().toUpperCase(Locale.ROOT) + " " + path.getKey())));

        assertThat(routes).isNotEmpty();
        assertThat(routes).noneMatch(route -> CREDENTIAL_ROUTE.matcher(route).find());
    }
}
