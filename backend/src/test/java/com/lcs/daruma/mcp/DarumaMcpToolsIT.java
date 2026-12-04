package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lcs.daruma.night.exception.NightExceptions;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.service.NightService;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.findraco.support.McpClient;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;

/** What Claude can do with the night tools, and what it reads back. */
class DarumaMcpToolsIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-tools";
    private static final ZoneId SAO_PAULO = PlayerZones.DEFAULT;
    private static final String FOLGA_LATE = "Folga só pode ser desmarcada até 23h30 da própria noite.";
    private static final String NO_FOLGA = "Essa noite não tem folga marcada.";

    @Autowired
    private Clock clock;

    @Autowired
    private NightService nightService;

    private McpClient claude() {
        return mcpClient(PLAYER, READ_WRITE);
    }

    private LocalDate currentNight() {
        return new NightClock(clock.instant(), SAO_PAULO).currentNight();
    }

    private static Instant at(String localDateTime) {
        return LocalDateTime.parse(localDateTime).atZone(SAO_PAULO).toInstant();
    }

    @Test
    void registrarNoiteReturnsScoreAndTemplateNarration() throws Exception {
        JsonNode reply = claude().callJson("registrar_noite", Map.of("resultado", "fiz"));

        assertThat(reply.path("result").asString()).isEqualTo("FIZ");
        assertThat(reply.path("xpGained").asInt()).isEqualTo(10);
        JsonNode character = reply.path("character");
        assertThat(character.path("level").asInt()).isEqualTo(1);
        assertThat(character.path("xp").asInt()).isEqualTo(10);
        assertThat(character.path("hp").asInt()).isEqualTo(100);
        assertThat(character.path("week").path("goal").asInt()).isEqualTo(5);
        LocalDate night = LocalDate.parse(reply.path("night").asString());
        String narration = reply.path("narracao").asString();
        assertThat(narration)
                .startsWith("Noite de %02d/%02d registrada: fiz. +10 XP. Nível 1 · 10 XP (10/50 para o próximo nível) "
                        .formatted(night.getDayOfMonth(), night.getMonthValue()))
                .contains("HP 100 · " + character.path("week").path("done").asInt() + "/5 nesta semana");
        assertThat(count("night_facts WHERE source = 'mcp'")).isOne();
    }

    @Test
    void aRetriedCallWithTheSameKeyReturnsTheSameResult() throws Exception {
        Map<String, Object> arguments = Map.of("resultado", "falhei", "chave", "0b6f0c1e-4f0e-4c5e-9d34-6f3c2d0f6a11");

        JsonNode first = claude().callJson("registrar_noite", arguments);
        JsonNode retry = claude().callJson("registrar_noite", arguments);

        assertThat(retry).isEqualTo(first);
        assertThat(count("night_facts")).isOne();
    }

    @Test
    void refusalsReachClaudeAsTheSpecsMessage() throws Exception {
        McpClient claude = claude();
        LocalDate future = currentNight().plusDays(3);

        JsonNode notStarted =
                claude.callTool("registrar_noite", Map.of("resultado", "fiz", "noite", future.toString()));
        JsonNode badResult = claude.callTool("registrar_noite", Map.of("resultado", "talvez"));
        JsonNode badDate = claude.callTool("registrar_noite", Map.of("resultado", "fiz", "noite", "ontem"));
        JsonNode closed = claude.callTool(
                "registrar_noite",
                Map.of("resultado", "fiz", "noite", currentNight().minusDays(30).toString()));

        assertThat(errorText(notStarted)).isEqualTo("Essa noite ainda não começou.");
        // The server checks the tool's schema itself before the tool runs: the enum names what is accepted.
        assertThat(errorText(badResult)).contains("resultado", "fiz", "falhei", "folga");
        assertThat(errorText(badDate)).isEqualTo("Data inválida: use AAAA-MM-DD.");
        assertThat(errorText(closed)).isEqualTo("O prazo dessa noite acabou.");
        assertThat(count("night_facts")).isZero();
    }

    @Test
    void futureFolgaIsAcceptedAndRemovableUntilItsDeadline() throws Exception {
        McpClient claude = claude();
        LocalDate future = currentNight().plusDays(2);

        JsonNode marked = claude.callJson("registrar_noite", Map.of("resultado", "folga", "noite", future.toString()));
        assertThat(marked.path("result").asString()).isEqualTo("FOLGA");

        JsonNode removed = claude.callJson("remover_folga", Map.of("noite", future.toString()));
        assertThat(removed.path("result").asString()).isEqualTo("REMOVIDA");
        assertThat(removed.path("narracao").asString()).startsWith("Folga de ");
        assertThat(darumaJdbc
                        .sql("SELECT result FROM night_facts ORDER BY id")
                        .query(String.class)
                        .list())
                .containsExactly("folga", "removida");

        // Nothing left to remove, and the week's folga is free again.
        assertThat(errorText(claude.callTool("remover_folga", Map.of("noite", future.toString()))))
                .isEqualTo(NO_FOLGA);
        assertThat(claude.callJson("registrar_noite", Map.of("resultado", "folga", "noite", future.toString()))
                        .path("result")
                        .asString())
                .isEqualTo("FOLGA");

        // A folga whose night is over can no longer be withdrawn.
        LocalDate past = currentNight().minusDays(3);
        long id = player(PLAYER);
        fact(id, past, "folga", Instant.now(), SAO_PAULO.getId());
        assertThat(errorText(claude.callTool("remover_folga", Map.of("noite", past.toString()))))
                .isEqualTo(FOLGA_LATE);
        assertThat(count("night_facts WHERE night = '" + past + "'")).isOne();
    }

    @Test
    void aFolgaCanBeRemovedUntilExactly2330OfItsNight() {
        PlayerRef ref = new PlayerRef(ISSUER, PLAYER);
        LocalDate monday = LocalDate.of(2026, 11, 23);
        nightService.record(
                ref,
                new com.lcs.daruma.night.model.RecordNightCommand(
                        monday, NightResult.FOLGA, null, SAO_PAULO, NightSource.MCP),
                at("2026-11-23T21:00:00"));

        assertThatThrownBy(() -> nightService.removeFolga(ref, monday, NightSource.MCP, at("2026-11-23T23:30:01")))
                .isInstanceOf(NightExceptions.FolgaNotRemovableException.class)
                .hasMessage(FOLGA_LATE);
        nightService.removeFolga(ref, monday, NightSource.MCP, at("2026-11-23T23:30:00"));

        assertThat(count("night_facts WHERE result = 'removida'")).isOne();
    }

    @Test
    void replyListsOpenUnrecordedNightsAndDeadline() throws Exception {
        McpClient claude = claude();

        JsonNode character = claude.callJson("ver_personagem", Map.of());
        JsonNode recorded = claude.callJson("registrar_noite", Map.of("resultado", "fiz"));

        for (JsonNode reply : List.of(character, recorded)) {
            JsonNode open = reply.path("character").path("openNights");
            String narration = reply.path("narracao").asString();
            assertThat(open).isNotEmpty();
            assertThat(narration)
                    .containsPattern("\\d+ noites? sem registro \\([^)]+\\) · prazo seg \\d{2}/\\d{2} 23h59");
            assertThat(listedNights(narration))
                    .as("the narration lists every open night of the structured result")
                    .isEqualTo(open.size());
        }
        // The night just recorded is no longer waiting for a record.
        String recordedNight = recorded.path("night").asString();
        assertThat(recorded.path("character")
                        .path("openNights")
                        .valueStream()
                        .map(night -> night.path("night").asString()))
                .doesNotContain(recordedNight);
        assertThat(character.path("character").path("openNights").size())
                .isEqualTo(recorded.path("character").path("openNights").size() + 1);
    }

    /** The nights a narration says are waiting: the sum of the counts of its groups. */
    private static int listedNights(String narration) {
        Matcher groups = Pattern.compile("(\\d+) noites? sem registro").matcher(narration);
        int total = 0;
        while (groups.find()) {
            total += Integer.parseInt(groups.group(1));
        }
        return total;
    }
}
