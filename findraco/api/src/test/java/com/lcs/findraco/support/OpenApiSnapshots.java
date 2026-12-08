package com.lcs.findraco.support;

import static org.assertj.core.api.Assertions.fail;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Compares a generated API document with its committed snapshot, or rewrites the snapshot when the build runs with
 * {@code -Dopenapi.update=true}. Shared by the snapshot test of each product's document.
 */
public final class OpenApiSnapshots {

    private static final String UPDATE = "openapi.update";
    private static final int CONTEXT = 3;

    private static final ObjectMapper PRETTY =
            JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

    private OpenApiSnapshots() {}

    /** Fails with the diff when {@code endpoint}'s document differs from {@code snapshot} (relative to findraco/api/). */
    public static void verify(MockMvc mockMvc, ObjectMapper objectMapper, String endpoint, Path snapshot)
            throws Exception {
        String generated = normalise(objectMapper.readTree(
                mockMvc.perform(get(endpoint)).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8)));

        if (Boolean.getBoolean(UPDATE)) {
            Files.writeString(snapshot, generated, StandardCharsets.UTF_8);
            return;
        }
        String committed = Files.exists(snapshot) ? Files.readString(snapshot, StandardCharsets.UTF_8) : "";
        if (!committed.equals(generated)) {
            fail("The API contract changed. If intended, regenerate findraco/api/" + snapshot + " with "
                    + "-Dopenapi.update=true and commit it.\n" + diff(snapshot, endpoint, committed, generated));
        }
    }

    /**
     * Sorted keys, no server URL (it depends on the host that asks) and no app version (it changes with
     * every release, not with the contract).
     */
    private static String normalise(JsonNode docs) throws IOException {
        Object tree = sorted(docs);
        if (tree instanceof Map<?, ?> root) {
            root.remove("servers");
            if (root.get("info") instanceof Map<?, ?> info) {
                info.remove("version");
            }
        }
        return PRETTY.writeValueAsString(tree) + "\n";
    }

    private static Object sorted(JsonNode node) {
        if (node.isObject()) {
            Map<String, Object> map = new TreeMap<>();
            node.properties().forEach(entry -> map.put(entry.getKey(), sorted(entry.getValue())));
            return map;
        }
        if (node.isArray()) {
            List<Object> list = new ArrayList<>();
            node.forEach(element -> list.add(sorted(element)));
            return list;
        }
        return node;
    }

    /** The changed lines with a few lines of context around them, marked - (committed) and + (generated). */
    private static String diff(Path snapshot, String endpoint, String committed, String generated) {
        List<String> before = committed.lines().toList();
        List<String> after = generated.lines().toList();
        int prefix = 0;
        while (prefix < before.size()
                && prefix < after.size()
                && before.get(prefix).equals(after.get(prefix))) {
            prefix++;
        }
        int suffix = 0;
        while (suffix < before.size() - prefix
                && suffix < after.size() - prefix
                && before.get(before.size() - 1 - suffix).equals(after.get(after.size() - 1 - suffix))) {
            suffix++;
        }
        StringBuilder out = new StringBuilder("--- findraco/api/" + snapshot + "\n+++ " + endpoint + "\n");
        out.append("@@ line ").append(prefix + 1).append(" @@\n");
        for (int i = Math.max(0, prefix - CONTEXT); i < prefix; i++) {
            out.append("  ").append(before.get(i)).append('\n');
        }
        for (int i = prefix; i < before.size() - suffix; i++) {
            out.append("- ").append(before.get(i)).append('\n');
        }
        for (int i = prefix; i < after.size() - suffix; i++) {
            out.append("+ ").append(after.get(i)).append('\n');
        }
        for (int i = after.size() - suffix; i < Math.min(after.size(), after.size() - suffix + CONTEXT); i++) {
            out.append("  ").append(after.get(i)).append('\n');
        }
        return out.toString();
    }
}
