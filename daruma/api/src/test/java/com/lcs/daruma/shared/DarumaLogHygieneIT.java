package com.lcs.daruma.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.sleep.controller.SleepRoutes;
import com.lcs.daruma.support.AbstractIntegrationTest;
import com.lcs.daruma.support.CapturedLogs;
import com.lcs.daruma.support.DarumaTokens;
import com.lcs.daruma.support.McpClient;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

/** What Daruma writes to the log: routes, statuses and durations, never what a player recorded. */
class DarumaLogHygieneIT extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JWKSource<SecurityContext> jwkSource;

    /**
     * Daruma's facts are the most personal thing the app stores: a record logs route, status, duration and the user
     * id like any request, and nothing of what was recorded.
     */
    @Test
    void darumaRecordLogsNoFactContent() throws Exception {
        String subject = "hygiene-player";
        String key = "hygiene-key-7f3a9c";
        List<String> lines;

        try (CapturedLogs logs = CapturedLogs.all()) {
            mockMvc.perform(post(SleepRoutes.SLEEP)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + DarumaTokens.api(jwkSource, subject))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "night", "2026-01-01",
                                    "slept", "23:17",
                                    "woke", "07:43",
                                    "wakeFeeling", 2,
                                    "idempotencyKey", key))))
                    .andExpect(status().isOk());
            McpClient claude = new McpClient(
                    mockMvc,
                    DarumaTokens.token(jwkSource, subject, DarumaTokens.MCP_AUDIENCE, DarumaTokens.READ_WRITE),
                    "/daruma/mcp");
            claude.callJson(
                    "registrar_noite",
                    Map.of(
                            "noite", "2026-01-02",
                            "dormiu", "22:31",
                            "acordou", "06:14",
                            "como_acordou", 5,
                            "chave", key + "-mcp"));
            lines = logs.lines();
        }

        assertThat(lines)
                .as("the record was logged as a request")
                .anyMatch(line -> line.matches("POST /api/daruma/sleep 200 \\d+ms userId=hygiene-player planId=-"));
        assertThat(lines)
                .noneMatch(line -> line.contains(key))
                .noneMatch(line -> line.contains("23:17"))
                .noneMatch(line -> line.contains("07:43"))
                .noneMatch(line -> line.contains("22:31"))
                .noneMatch(line -> line.contains("06:14"))
                .noneMatch(line -> line.contains("wakeFeeling"))
                .noneMatch(line -> line.contains("registrada"))
                .noneMatch(line -> line.contains("noite boa"))
                .noneMatch(line -> line.contains("2026-01-01"))
                .noneMatch(line -> line.contains("2026-01-02"));
        assertThat(lines)
                .as("the tool call left its one line: tool, player, outcome, duration")
                .anyMatch(line ->
                        line.matches("Daruma tool=registrar_noite player=hygiene-player outcome=ok durationMs=\\d+"));
    }

    /** Loads, pages, titles and names of a training or reading record are as private as a night: none is logged. */
    @Test
    void darumaWorkoutAndReadingLogNoFactContent() throws Exception {
        String subject = "hygiene-trainee";
        McpClient claude = new McpClient(
                mockMvc,
                DarumaTokens.token(jwkSource, subject, DarumaTokens.MCP_AUDIENCE, DarumaTokens.READ_WRITE),
                "/daruma/mcp");
        List<String> lines;

        try (CapturedLogs logs = CapturedLogs.all()) {
            claude.callJson(
                    "cadastrar_academia",
                    Map.of(
                            "nome",
                            "Academia Reservada Zeta",
                            "equipamentos",
                            List.of(Map.of("exercicio", "Supino reto com barra", "peso_base_kg", 20))));
            claude.callJson(
                    "definir_rotina",
                    Map.of(
                            "codigo",
                            "Q",
                            "nome",
                            "Rotina Reservada Omega",
                            "exercicios",
                            List.of(Map.of("exercicio", "Supino reto com barra", "series", 3, "repeticoes", 9))));
            claude.callJson(
                    "registrar_treino",
                    Map.of(
                            "dia",
                            "2026-02-03",
                            "academia",
                            "Academia Reservada Zeta",
                            "minutos",
                            53,
                            "esforco",
                            6,
                            "sessao",
                            "treino-key-hyg-5c2",
                            "series",
                            List.of(Map.of(
                                    "exercicio",
                                    "Supino reto com barra",
                                    "carga_kg",
                                    137.5,
                                    "series",
                                    3,
                                    "repeticoes",
                                    9))));
            long book = claude.callJson(
                            "cadastrar_livro",
                            Map.of(
                                    "titulo",
                                    "Livro Sigiloso Hygiene",
                                    "autor",
                                    "Autora Reservada",
                                    "paginas",
                                    411,
                                    "area",
                                    "filosofia",
                                    "genero",
                                    "Genero Reservado"))
                    .path("result")
                    .path("id")
                    .asLong();
            claude.callJson(
                    "registrar_leitura",
                    Map.of("livro", book, "paginas", 37, "dia", "2026-02-04", "chave", "leitura-key-hyg-8d1"));
            lines = logs.lines();
        }

        assertThat(lines)
                .as("each tool call left its one line")
                .anyMatch(line ->
                        line.matches("Daruma tool=registrar_treino player=hygiene-trainee outcome=ok durationMs=\\d+"))
                .anyMatch(line -> line.matches(
                        "Daruma tool=registrar_leitura player=hygiene-trainee outcome=ok durationMs=\\d+"));
        assertThat(lines)
                .noneMatch(line -> line.contains("Reservada"))
                .noneMatch(line -> line.contains("Sigiloso"))
                .noneMatch(line -> line.contains("Zeta"))
                .noneMatch(line -> line.contains("Omega"))
                .noneMatch(line -> line.contains("treino-key-hyg-5c2"))
                .noneMatch(line -> line.contains("leitura-key-hyg-8d1"))
                .noneMatch(line -> line.contains("137,5") || line.contains("137.5"))
                .noneMatch(line -> line.contains("411"))
                .noneMatch(line -> line.contains("Supino"))
                .noneMatch(line -> line.contains("2026-02-03"))
                .noneMatch(line -> line.contains("2026-02-04"))
                .noneMatch(line -> line.contains("registrado em"))
                .noneMatch(line -> line.contains("páginas"));
    }
}
