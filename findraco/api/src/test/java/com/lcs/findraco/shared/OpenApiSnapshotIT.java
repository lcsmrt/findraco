package com.lcs.findraco.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.support.OpenApiSnapshots;
import com.lcs.findraco.user.controller.UserRoutes;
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

    /**
     * Signing in, signing up, passwords and the e-mail belong to the account: findraco serves none of them (its user
     * routes read the profile and set its language and time zone).
     */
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
        assertThat(routes)
                .noneMatch(route -> CREDENTIAL_ROUTE.matcher(route).find())
                .doesNotContain("POST " + UserRoutes.USER, "PUT " + UserRoutes.USER);
    }

    private static final Pattern CREDENTIAL_ROUTE =
            Pattern.compile("(?i)(/auth/|log-?in|sign-?in|sign-?up|register|password)");
}
