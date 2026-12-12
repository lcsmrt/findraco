package com.lcs.daruma.agenda;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.agenda.service.AgendaService;
import com.lcs.daruma.character.model.AgendaOccurrence;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.support.McpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * The agenda keeps every change it goes through, and a day's plan is rebuilt from them as it stood at 00:00 of that
 * day in the player's zone. The clock is a settable one, so each write is made at a moment the test names.
 */
@Import(AgendaHistoryIT.SettableClockConfig.class)
class AgendaHistoryIT extends AbstractDarumaIT {

    private static final ZoneId ZONE = PlayerZones.DEFAULT;

    /** A clock the test moves between writes. */
    static final class SettableClock extends Clock {

        private volatile Instant now = Instant.parse("2026-12-10T15:00:00Z");

        void set(String instant) {
            now = Instant.parse(instant);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class SettableClockConfig {

        @Bean
        @Primary
        SettableClock settableClock() {
            return new SettableClock();
        }
    }

    @Autowired
    private SettableClock clock;

    @Autowired
    private AgendaService agendaService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RequestMappingHandlerMapping routes;

    @BeforeEach
    void thursdayNoon() {
        clock.set("2026-12-10T15:00:00Z");
    }

    private Map<String, Object> appointment(String name, String start, String day) {
        Map<String, Object> arguments = new LinkedHashMap<>();
        arguments.put("nome", name);
        arguments.put("tipo", "Compromisso");
        arguments.put("inicio", start);
        arguments.put("duracao_min", 60);
        arguments.put("dia", day);
        return arguments;
    }

    /** The changes kept for the player, oldest first, as "entity kind" plus their moment and rows. */
    private List<JsonNode> changes(String player) throws Exception {
        List<String> rows = darumaJdbc
                .sql("SELECT json_build_object('entity', entity, 'key', entity_key, 'at', at, "
                        + "'before', before, 'after', after)::text FROM agenda_changes "
                        + "WHERE player_id = :player ORDER BY id")
                .param("player", player(player))
                .query(String.class)
                .list();
        List<JsonNode> changes = new ArrayList<>();
        for (String row : rows) {
            changes.add(objectMapper.readTree(row));
        }
        return changes;
    }

    private long eventNamed(String player, String title) {
        return darumaJdbc
                .sql("SELECT id FROM agenda_events WHERE player_id = :player AND title = :title")
                .param("player", player(player))
                .param("title", title)
                .query(Long.class)
                .single();
    }

    private static String kind(JsonNode change) {
        boolean before = !change.path("before").isNull();
        boolean after = !change.path("after").isNull();
        return change.path("entity").asString() + " " + (!before ? "create" : after ? "update" : "delete");
    }

    private static Instant at(JsonNode change) {
        return java.time.OffsetDateTime.parse(change.path("at").asString()).toInstant();
    }

    @Test
    void everyChangeIsKept() throws Exception {
        String player = "player-history-all";
        McpClient claude = mcpClient(player, READ_WRITE);

        clock.set("2026-12-10T15:01:00Z");
        claude.callJson("agendar", appointment("Dentista", "14:00", "2026-12-14"));
        long dentist = eventNamed(player, "Dentista");
        clock.set("2026-12-10T15:02:00Z");
        claude.callJson("editar_evento", Map.of("evento", dentist, "novo_inicio", "15:00"));
        clock.set("2026-12-10T15:03:00Z");
        Map<String, Object> work = new LinkedHashMap<>(appointment("Trabalho", "09:00", "2026-12-14"));
        work.remove("dia");
        work.put("dias_semana", List.of("seg", "ter", "qua", "qui", "sex"));
        work.put("a_partir_de", "2026-12-07");
        work.put("tipo", "Trabalho");
        long series =
                claude.callJson("agendar", work).path("result").path("seriesId").asLong();
        clock.set("2026-12-10T15:04:00Z");
        claude.callJson("editar_evento", Map.of("serie", series, "dia", "2026-12-15", "cancelar", true));
        clock.set("2026-12-10T15:05:00Z");
        claude.callJson("editar_evento", Map.of("serie", series, "dia", "2026-12-16", "novo_inicio", "10:00"));
        clock.set("2026-12-10T15:06:00Z");
        claude.callJson("planejar_semana", Map.of("dias", List.of(Map.of("dia", "2026-12-11", "rotina", "B"))));
        long workout = darumaJdbc
                .sql("SELECT id FROM agenda_events WHERE player_id = :player AND kind = 'treino'")
                .param("player", player(player))
                .query(Long.class)
                .single();
        clock.set("2026-12-10T15:07:00Z");
        claude.callJson("mover_habito", Map.of("evento", workout, "para", "2026-12-12"));
        clock.set("2026-12-10T15:08:00Z");
        claude.callJson("remover_evento", Map.of("evento", dentist));
        clock.set("2026-12-10T15:09:00Z");
        long continued = claude.callJson(
                        "editar_evento", Map.of("serie", series, "a_partir_de", "2026-12-21", "novo_inicio", "11:00"))
                .path("result")
                .path("seriesId")
                .asLong();
        clock.set("2026-12-10T15:10:00Z");
        claude.callJson("remover_evento", Map.of("serie", continued, "a_partir_de", "2026-12-28"));
        clock.set("2026-12-10T15:11:00Z");
        claude.callJson("remover_evento", Map.of("serie", continued, "a_partir_de", "2026-12-21"));
        clock.set("2026-12-10T15:12:00Z");
        claude.callJson("horario_habito", Map.of("habito", "treino", "inicio", "18:00"));
        clock.set("2026-12-10T15:13:00Z");
        claude.callJson("horario_habito", Map.of("habito", "treino", "inicio", "19:00"));

        List<JsonNode> kept = changes(player);

        assertThat(kept.stream().map(AgendaHistoryIT::kind).toList())
                .containsExactly(
                        "event create", // Dentista scheduled
                        "event update", // its time edited
                        "series create", // Trabalho series
                        "event create", // one occurrence cancelled
                        "event create", // one occurrence retimed
                        "event create", // the workout planned
                        "event update", // the workout moved to Saturday
                        "event delete", // Dentista removed
                        "series update", // Trabalho ended the day before the 21st
                        "series create", // and continued from the 21st
                        "series update", // the continuation ended on the 27th
                        "series delete", // and then removed entirely
                        "habit_time create",
                        "habit_time update");
        List<Instant> expected = new ArrayList<>();
        for (int minute = 1; minute <= 13; minute++) {
            expected.add(Instant.parse("2026-12-10T15:%02d:00Z".formatted(minute)));
        }
        // 14 changes at 13 moments: the continued series is two changes made in the same call.
        assertThat(kept.stream().map(AgendaHistoryIT::at).distinct().toList()).containsExactlyElementsOf(expected);
        assertThat(kept.get(0).path("before").isNull()).isTrue();
        assertThat(kept.get(0).path("after").path("start_time").asString()).isEqualTo("14:00:00");
        assertThat(kept.get(1).path("before").path("start_time").asString()).isEqualTo("14:00:00");
        assertThat(kept.get(1).path("after").path("start_time").asString()).isEqualTo("15:00:00");
        assertThat(kept.get(3).path("after").path("cancelled").asBoolean()).isTrue();
        assertThat(kept.get(6).path("before").path("day").asString()).isEqualTo("2026-12-11");
        assertThat(kept.get(6).path("after").path("day").asString()).isEqualTo("2026-12-12");
        assertThat(kept.get(7).path("before").path("id").asLong()).isEqualTo(dentist);
        assertThat(kept.get(7).path("after").isNull()).isTrue();
        assertThat(kept.get(8).path("after").path("ends_on").asString()).isEqualTo("2026-12-20");
        assertThat(kept.get(11).path("before").path("id").asLong()).isEqualTo(continued);
        assertThat(kept.get(13).path("before").path("start_time").asString()).isEqualTo("18:00:00");
        assertThat(kept.get(13).path("after").path("start_time").asString()).isEqualTo("19:00:00");
    }

    @Test
    void aDaysPlanIsAsItStoodAtMidnight() throws Exception {
        String player = "player-history-midnight";
        McpClient claude = mcpClient(player, READ_WRITE);
        LocalDate friday = LocalDate.parse("2026-12-11");
        // 23:00 on Thursday in São Paulo is already Friday in UTC: the plan of Friday begins at 03:00Z.
        clock.set("2026-12-11T02:00:00Z");
        claude.callJson("agendar", appointment("Consulta", "18:30", "2026-12-11"));
        long consult = eventNamed(player, "Consulta");
        // Friday 10:00 in São Paulo: after the day began.
        clock.set("2026-12-11T13:00:00Z");
        claude.callJson("editar_evento", Map.of("evento", consult, "novo_inicio", "19:30"));
        clock.set("2026-12-11T14:00:00Z");

        List<AgendaOccurrence> plan = agendaService.planOn(player(player), friday, ZONE);

        assertThat(plan)
                .extracting(AgendaOccurrence::title, AgendaOccurrence::start)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Consulta", LocalTime.of(18, 30)));
        assertThat(liveStart(claude, "Consulta")).isEqualTo("19:30");
    }

    @Test
    void aHabitTimedWorkoutKeepsTheHabitTimeItHadWhenTheDayBegan() throws Exception {
        String player = "player-history-habit";
        McpClient claude = mcpClient(player, READ_WRITE);
        LocalDate friday = LocalDate.parse("2026-12-11");
        clock.set("2026-12-10T15:00:00Z");
        claude.callJson("horario_habito", Map.of("habito", "treino", "inicio", "18:30"));
        clock.set("2026-12-10T15:01:00Z");
        claude.callJson("planejar_semana", Map.of("dias", List.of(Map.of("dia", "2026-12-11", "rotina", "B"))));
        // Friday 10:00 in São Paulo, after the day began: the habit time moves to 19:30.
        clock.set("2026-12-11T13:00:00Z");
        claude.callJson("horario_habito", Map.of("habito", "treino", "inicio", "19:30"));
        clock.set("2026-12-11T14:00:00Z");

        List<AgendaOccurrence> plan = agendaService.planOn(player(player), friday, ZONE);

        assertThat(plan)
                .extracting(AgendaOccurrence::routineCode, AgendaOccurrence::start)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("B", LocalTime.of(18, 30)));
        assertThat(liveStart(claude, "Treino B")).isEqualTo("19:30");
    }

    @Test
    void editingAPastDayKeepsItsPlan() throws Exception {
        String player = "player-history-past";
        McpClient claude = mcpClient(player, READ_WRITE);
        LocalDate friday = LocalDate.parse("2026-12-11");
        clock.set("2026-12-10T15:00:00Z");
        claude.callJson("agendar", appointment("Consulta", "18:30", "2026-12-11"));
        long consult = eventNamed(player, "Consulta");
        // Monday the 14th: Friday is a past day.
        clock.set("2026-12-14T15:00:00Z");

        JsonNode edited = claude.callJson("editar_evento", Map.of("evento", consult, "novo_inicio", "20:00"));

        assertThat(edited.path("result").path("action").asString()).isEqualTo("edited");
        assertThat(liveStart(claude, "Consulta")).isEqualTo("20:00");
        assertThat(agendaService.planOn(player(player), friday, ZONE))
                .extracting(AgendaOccurrence::start)
                .containsExactly(LocalTime.of(18, 30));
    }

    @Test
    void theHistoryHasNoRouteOrTool() throws Exception {
        String snapshot = Files.readString(Path.of("daruma-openapi.json"));
        List<String> paths = routes.getHandlerMethods().keySet().stream()
                .map(RequestMappingInfo::toString)
                .toList();
        List<String> tools = mcpClient("player-history-tools", READ_WRITE)
                .listTools()
                .valueStream()
                .map(tool -> tool.path("name").asString())
                .toList();

        assertThat(objectMapper.readTree(snapshot).path("paths").propertyNames())
                .noneMatch(path -> path.contains("histor") || path.contains("change"));
        assertThat(paths).noneMatch(path -> path.contains("histor") || path.contains("agenda_changes"));
        assertThat(tools).noneMatch(tool -> tool.contains("histor") || tool.contains("mudanca"));
    }

    /** The start time the live agenda shows for the block, in the week of Friday 2026-12-11. */
    private String liveStart(McpClient claude, String title) throws Exception {
        JsonNode week =
                claude.callJson("ver_semana", Map.of("semana", "2026-12-06")).path("result");
        List<String> found = new ArrayList<>();
        for (JsonNode day : week.path("days")) {
            day.path("agenda").path("blocks").forEach(block -> {
                if (title.equals(block.path("title").asString())) {
                    found.add(block.path("start").asString());
                }
            });
        }
        assertThat(found).hasSize(1);
        return found.getFirst();
    }
}
