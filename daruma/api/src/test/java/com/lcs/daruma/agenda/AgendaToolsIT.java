package com.lcs.daruma.agenda;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lcs.daruma.agenda.exception.AgendaExceptions;
import com.lcs.daruma.agenda.model.EventRef;
import com.lcs.daruma.agenda.service.AgendaService;
import com.lcs.daruma.shared.error.DarumaProblemType;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.support.McpClient;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.JsonNode;

/**
 * Scheduling through Claude: weekly series and single activities, changing one occurrence or a series from a date,
 * the bounds and the habit blocks of one date. The clock is pinned to Friday 2026-12-11 at noon in the default zone.
 */
@Import(AgendaToolsIT.FixedClockConfig.class)
class AgendaToolsIT extends AbstractDarumaIT {

    private static final Instant NOW = Instant.parse("2026-12-11T15:00:00Z");
    private static final List<String> WORKWEEK = List.of("seg", "ter", "qua", "qui", "sex");

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfig {

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @Autowired
    private AgendaService agendaService;

    private McpClient claude(String player) {
        return mcpClient(player, READ_WRITE);
    }

    private Map<String, Object> work(String start, int minutes) {
        Map<String, Object> arguments = new LinkedHashMap<>();
        arguments.put("nome", "Trabalho");
        arguments.put("tipo", "Trabalho");
        arguments.put("inicio", start);
        arguments.put("duracao_min", minutes);
        return arguments;
    }

    private Map<String, Object> workSeries(String from) {
        Map<String, Object> arguments = work("09:00", 540);
        arguments.put("dias_semana", WORKWEEK);
        arguments.put("a_partir_de", from);
        return arguments;
    }

    /** The blocks of the week that holds {@code day}, by date, as "title start-end" (untimed ones as "title"); sleep is left out. */
    private Map<String, List<String>> week(McpClient claude, String day) throws Exception {
        JsonNode week = claude.callJson("ver_semana", Map.of("semana", day)).path("result");
        Map<String, List<String>> blocks = new LinkedHashMap<>();
        for (JsonNode d : week.path("days")) {
            List<String> shown = new ArrayList<>();
            d.path("agenda").path("blocks").forEach(b -> {
                if (!"Sono".equals(b.path("type").asString())) {
                    shown.add(b.path("title").asString()
                            + (b.path("untimed").asBoolean()
                                    ? ""
                                    : " " + b.path("start").asString() + "-"
                                            + b.path("end").asString())
                            + (b.path("series").asBoolean() ? " série" : ""));
                }
            });
            blocks.put(d.path("date").asString(), shown);
        }
        return blocks;
    }

    /** The sleep parts of each day of the week that holds {@code day}, by date, as "start-end". */
    private Map<String, List<String>> sleep(McpClient claude, String day) throws Exception {
        JsonNode week = claude.callJson("ver_semana", Map.of("semana", day)).path("result");
        Map<String, List<String>> parts = new LinkedHashMap<>();
        for (JsonNode d : week.path("days")) {
            List<String> shown = new ArrayList<>();
            d.path("agenda").path("blocks").forEach(b -> {
                if ("Sono".equals(b.path("type").asString())) {
                    shown.add(b.path("start").asString() + "-" + b.path("end").asString());
                }
            });
            parts.put(d.path("date").asString(), shown);
        }
        return parts;
    }

    private long rows(String table, String player) {
        return darumaJdbc
                .sql("SELECT count(*) FROM " + table + " WHERE player_id = :player")
                .param("player", player(player))
                .query(Long.class)
                .single();
    }

    @Test
    void agendarStoresAWeeklySeries() throws Exception {
        String player = "player-agenda-series";
        McpClient claude = claude(player);

        JsonNode reply = claude.callJson("agendar", workSeries("2026-12-09"));

        assertThat(reply.path("narracao").asString())
                .isEqualTo("Agendado \"Trabalho\" (Trabalho) toda semana (seg, ter, qua, qui, sex) às 09:00 por "
                        + "540 min, a partir de 09/12.");
        assertThat(darumaJdbc
                        .sql("SELECT weekdays || ' ' || starts_on || ' ' || coalesce(ends_on::text, 'open') "
                                + "FROM agenda_series WHERE player_id = :player")
                        .param("player", player(player))
                        .query(String.class)
                        .list())
                .containsExactly("62 2026-12-09 open");
        Map<String, List<String>> thisWeek = week(claude, "2026-12-06");
        assertThat(thisWeek.get("2026-12-07")).isEmpty();
        assertThat(thisWeek.get("2026-12-08")).isEmpty();
        assertThat(thisWeek.get("2026-12-09")).containsExactly("Trabalho 09:00-18:00 série");
        assertThat(thisWeek.get("2026-12-11")).containsExactly("Trabalho 09:00-18:00 série");
        assertThat(thisWeek.get("2026-12-12")).isEmpty();
        Map<String, List<String>> nextWeek = week(claude, "2026-12-13");
        assertThat(nextWeek.get("2026-12-13")).isEmpty();
        assertThat(nextWeek.get("2026-12-14")).containsExactly("Trabalho 09:00-18:00 série");
        assertThat(nextWeek.get("2026-12-18")).containsExactly("Trabalho 09:00-18:00 série");
    }

    @Test
    void agendarOnADateStoresASingleActivity() throws Exception {
        String player = "player-agenda-single";
        McpClient claude = claude(player);
        Map<String, Object> dentist = work("14:00", 60);
        dentist.put("nome", "Dentista");
        dentist.put("tipo", "Compromisso");
        dentist.put("dia", "2026-12-14");

        JsonNode reply = claude.callJson("agendar", dentist);

        assertThat(reply.path("narracao").asString())
                .isEqualTo("Agendado \"Dentista\" (Compromisso) em seg 14/12 às 14:00 por 60 min.");
        assertThat(rows("agenda_series", player)).isZero();
        assertThat(rows("agenda_events", player)).isEqualTo(1);
        assertThat(week(claude, "2026-12-13").get("2026-12-14")).containsExactly("Dentista 14:00-15:00");
        assertThat(week(claude, "2026-12-20").get("2026-12-21")).isEmpty();
        assertThat(week(claude, "2026-12-13").get("2026-12-15")).isEmpty();
    }

    @Test
    void editingOneOccurrenceKeepsTheSeries() throws Exception {
        String player = "player-agenda-occurrence";
        McpClient claude = claude(player);
        long series = claude.callJson("agendar", workSeries("2026-12-07"))
                .path("result")
                .path("seriesId")
                .asLong();

        claude.callJson("editar_evento", Map.of("serie", series, "dia", "2026-12-09", "novo_inicio", "10:00"));
        JsonNode cancelled =
                claude.callJson("editar_evento", Map.of("serie", series, "dia", "2026-12-10", "cancelar", true));

        assertThat(cancelled.path("narracao").asString())
                .isEqualTo("Cancelado \"Trabalho\" (Trabalho) em qui 10/12; o resto da série segue.");
        Map<String, List<String>> thisWeek = week(claude, "2026-12-06");
        assertThat(thisWeek.get("2026-12-09")).containsExactly("Trabalho 10:00-19:00 série");
        assertThat(thisWeek.get("2026-12-10")).isEmpty();
        assertThat(thisWeek.get("2026-12-08")).containsExactly("Trabalho 09:00-18:00 série");
        Map<String, List<String>> nextWeek = week(claude, "2026-12-13");
        assertThat(nextWeek.get("2026-12-16")).containsExactly("Trabalho 09:00-18:00 série");
        assertThat(nextWeek.get("2026-12-17")).containsExactly("Trabalho 09:00-18:00 série");
    }

    @Test
    void changingASeriesFromADateKeepsEarlierOccurrences() throws Exception {
        String player = "player-agenda-from";
        McpClient claude = claude(player);
        long series = claude.callJson("agendar", workSeries("2026-12-07"))
                .path("result")
                .path("seriesId")
                .asLong();

        JsonNode changed = claude.callJson(
                "editar_evento", Map.of("serie", series, "a_partir_de", "2026-12-14", "novo_inicio", "10:00"));
        long continued = changed.path("result").path("seriesId").asLong();
        JsonNode ended = claude.callJson("remover_evento", Map.of("serie", continued, "a_partir_de", "2026-12-21"));

        assertThat(ended.path("narracao").asString())
                .isEqualTo("Série \"Trabalho\" (Trabalho) encerrada: a última ocorrência foi em 20/12.");
        Map<String, List<String>> earlier = week(claude, "2026-12-06");
        assertThat(earlier.get("2026-12-09")).containsExactly("Trabalho 09:00-18:00 série");
        Map<String, List<String>> changedWeek = week(claude, "2026-12-13");
        assertThat(changedWeek.get("2026-12-14")).containsExactly("Trabalho 10:00-19:00 série");
        assertThat(changedWeek.get("2026-12-18")).containsExactly("Trabalho 10:00-19:00 série");
        assertThat(week(claude, "2026-12-20").get("2026-12-21")).isEmpty();
        assertThat(week(claude, "2026-12-27").get("2026-12-28")).isEmpty();
        assertThat(week(claude, "2026-12-06").get("2026-12-11")).containsExactly("Trabalho 09:00-18:00 série");
    }

    @Test
    void refusesOutOfBoundsActivities() throws Exception {
        String player = "player-agenda-bounds";
        McpClient claude = claude(player);
        Map<String, Map<String, Object>> refused = new LinkedHashMap<>();
        refused.put("duracao_min", with(work("09:00", 4), "dia", "2026-12-14"));
        refused.put("duracao_min ", with(work("09:00", 961), "dia", "2026-12-14"));
        refused.put("inicio", with(work("09:10", 60), "dia", "2026-12-14"));
        refused.put("nome", with(with(work("09:00", 60), "nome", " "), "dia", "2026-12-14"));
        refused.put("nome ", with(with(work("09:00", 60), "nome", "x".repeat(61)), "dia", "2026-12-14"));

        for (Map.Entry<String, Map<String, Object>> entry : refused.entrySet()) {
            JsonNode result = claude.callTool("agendar", entry.getValue());

            assertThat(errorText(result))
                    .as("refusal of %s", entry.getKey())
                    .contains(entry.getKey().strip());
        }
        assertThat(rows("agenda_events", player)).isZero();
        assertThat(rows("agenda_series", player)).isZero();

        Map<String, Object> shortest = with(work("09:00", 5), "dia", "2026-12-14");
        Map<String, Object> longest = with(work("09:00", 960), "dia", "2026-12-14");
        Map<String, Object> longName = with(with(work("09:00", 60), "nome", "x".repeat(60)), "dia", "2026-12-14");
        Map<String, Object> quarter = with(work("09:15", 60), "dia", "2026-12-14");
        for (Map<String, Object> accepted : List.of(shortest, longest, longName, quarter)) {
            assertThat(claude.callJson("agendar", accepted)
                            .path("result")
                            .path("action")
                            .asString())
                    .isEqualTo("scheduled");
        }
        assertThat(rows("agenda_events", player)).isEqualTo(4);
    }

    @Test
    void aRetriedCallWithTheSameKeyStoresNothingMore() throws Exception {
        String player = "player-agenda-retry";
        McpClient claude = claude(player);
        Map<String, Object> series = with(workSeries("2026-12-09"), "chave", "key-series");
        Map<String, Object> single = with(with(work("10:00", 30), "dia", "2026-12-14"), "chave", "key-single");
        Map<String, Object> reading = new LinkedHashMap<>();
        reading.put("habito", "leitura");
        reading.put("dias_semana", List.of("seg", "qua"));
        reading.put("inicio", "21:00");
        reading.put("chave", "key-reading");
        Map<String, Object> readingOnce = new LinkedHashMap<>();
        readingOnce.put("habito", "leitura");
        readingOnce.put("dia", "2026-12-14");
        readingOnce.put("chave", "key-reading-once");

        for (Map<String, Object> call : List.of(series, single)) {
            JsonNode first = claude.callJson("agendar", call);
            assertThat(claude.callJson("agendar", call)).isEqualTo(first);
        }
        for (Map<String, Object> call : List.of(reading, readingOnce)) {
            JsonNode first = claude.callJson("agendar_habito", call);
            assertThat(claude.callJson("agendar_habito", call)).isEqualTo(first);
        }

        assertThat(rows("agenda_series", player)).isEqualTo(2);
        assertThat(rows("agenda_events", player)).isEqualTo(2);
        claude.callJson("agendar", with(workSeries("2026-12-09"), "chave", "key-other"));
        assertThat(rows("agenda_series", player)).isEqualTo(3);
    }

    @Test
    void acceptsOnlyTheFourTypes() throws Exception {
        String player = "player-agenda-types";
        McpClient claude = claude(player);

        for (String type : List.of("Trabalho", "Compromisso", "Estudo", "Lazer")) {
            JsonNode reply =
                    claude.callJson("agendar", with(with(work("09:00", 60), "tipo", type), "dia", "2026-12-14"));
            assertThat(reply.path("result").path("type").asString()).isEqualTo(type);
        }
        for (String type : List.of("Treino", "Leitura", "Reunião")) {
            JsonNode result =
                    claude.callTool("agendar", with(with(work("09:00", 60), "tipo", type), "dia", "2026-12-14"));
            assertThat(errorText(result)).contains("tipo");
        }

        assertThat(rows("agenda_events", player)).isEqualTo(4);
    }

    @Test
    void changingAHabitBlockForOneDate() throws Exception {
        String player = "player-agenda-habit";
        McpClient claude = claude(player);
        claude.callJson("horario_habito", Map.of("habito", "treino", "inicio", "18:00"));
        claude.callJson(
                "planejar_semana",
                Map.of(
                        "dias",
                        List.of(
                                Map.of("dia", "2026-12-11", "rotina", "A"),
                                Map.of("dia", "2026-12-18", "rotina", "A"))));
        long friday =
                blocksOf(claude, "2026-12-11").get("Treino A").path("eventId").asLong();

        JsonNode reply =
                claude.callJson("editar_evento", Map.of("evento", friday, "novo_inicio", "19:00", "nova_duracao", 45));

        assertThat(reply.path("narracao").asString())
                .isEqualTo("Alterado \"Treino A\" (Treino) em sex 11/12: agora às 19:00 por 45 min.");
        assertThat(week(claude, "2026-12-06").get("2026-12-11")).containsExactly("Treino A 19:00-19:45");
        assertThat(week(claude, "2026-12-13").get("2026-12-18")).containsExactly("Treino A 18:00-19:00");
    }

    /** The blocks of one day of the week that holds it, by title, as ver_semana returns them. */
    private Map<String, JsonNode> blocksOf(McpClient claude, String day) throws Exception {
        JsonNode week = claude.callJson("ver_semana", Map.of("semana", day)).path("result");
        Map<String, JsonNode> blocks = new LinkedHashMap<>();
        for (JsonNode d : week.path("days")) {
            if (day.equals(d.path("date").asString())) {
                d.path("agenda").path("blocks").forEach(b -> {
                    if (!"Sono".equals(b.path("type").asString())) {
                        blocks.put(b.path("title").asString(), b);
                    }
                });
            }
        }
        return blocks;
    }

    private static Map<String, Object> plan(String day, String routine) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("dia", day);
        entry.put("rotina", routine);
        return entry;
    }

    @Test
    void verSemanaListsEachBlock() throws Exception {
        String player = "player-agenda-read";
        McpClient claude = claude(player);
        claude.callJson("agendar", workSeries("2026-12-07"));
        Map<String, Object> dentist = work("14:00", 60);
        dentist.put("nome", "Dentista");
        dentist.put("tipo", "Compromisso");
        dentist.put("dia", "2026-12-11");
        claude.callJson("agendar", dentist);

        JsonNode reply = claude.callJson("ver_semana", Map.of("semana", "2026-12-06"));

        Map<String, JsonNode> friday = blocksOf(claude, "2026-12-11");
        assertThat(friday.keySet()).containsExactly("Trabalho", "Dentista");
        assertThat(friday.get("Trabalho").path("type").asString()).isEqualTo("Trabalho");
        assertThat(friday.get("Trabalho").path("start").asString()).isEqualTo("09:00");
        assertThat(friday.get("Trabalho").path("end").asString()).isEqualTo("18:00");
        assertThat(friday.get("Trabalho").path("series").asBoolean()).isTrue();
        assertThat(friday.get("Dentista").path("type").asString()).isEqualTo("Compromisso");
        assertThat(friday.get("Dentista").path("start").asString()).isEqualTo("14:00");
        assertThat(friday.get("Dentista").path("end").asString()).isEqualTo("15:00");
        assertThat(friday.get("Dentista").path("series").asBoolean()).isFalse();
        assertThat(reply.path("narracao").asString())
                .contains(
                        "Agenda: dom 06/12: Sono 00:00-07:00. seg 07/12: Sono 00:00-07:00, Trabalho 09:00-18:00 (série). ")
                .contains("sex 11/12: Sono 00:00-07:00, Trabalho 09:00-18:00 (série), Dentista 14:00-15:00; "
                        + "livre 6h00; choque.");
    }

    @Test
    void verSemanaNarratesWhatDoesNotFit() throws Exception {
        McpClient claude = claude("player-agenda-over");
        Map<String, Object> allDay = work("07:00", 960);
        allDay.put("dia", "2026-12-12");
        Map<String, Object> evening = work("23:00", 60);
        evening.put("nome", "Estudo");
        evening.put("tipo", "Estudo");
        evening.put("dia", "2026-12-12");
        claude.callJson("agendar", allDay);
        claude.callJson("agendar", evening);
        claude.callJson("agendar_habito", Map.of("habito", "leitura", "dia", "2026-12-12"));

        String narration = claude.callJson("ver_semana", Map.of("semana", "2026-12-06"))
                .path("narracao")
                .asString();

        // Saturday holds Sono 7 h, Trabalho 16 h and Estudo 1 h: the 30-minute reading without a time does not fit.
        assertThat(narration)
                .contains(
                        "sáb 12/12: Sono 00:00-07:00, Trabalho 07:00-23:00, Estudo 23:00-24:00, Leitura (sem horário); "
                                + "Não cabe: passa 0h30.");
    }

    @Test
    void planejarSemanaKeepsTwoWorkoutsOnADay() throws Exception {
        String player = "player-agenda-two";
        McpClient claude = claude(player);

        JsonNode reply = claude.callJson(
                "planejar_semana", Map.of("dias", List.of(plan("2026-12-11", "A"), plan("2026-12-11", "B"))));

        assertThat(reply.path("narracao").asString()).isEqualTo("Plano salvo: sex 11/12 rotina A, sex 11/12 rotina B.");
        Map<String, JsonNode> friday = blocksOf(claude, "2026-12-11");
        assertThat(friday.keySet()).containsExactly("Treino A", "Treino B");
        assertThat(friday.get("Treino A").path("eventId").asLong())
                .isNotEqualTo(friday.get("Treino B").path("eventId").asLong());
        claude.callJson("planejar_semana", Map.of("dias", List.of(plan("2026-12-11", null))));
        assertThat(blocksOf(claude, "2026-12-11")).isEmpty();
    }

    @Test
    void moverHabitoAppliesTheSameRefusals() throws Exception {
        String player = "player-agenda-mover";
        McpClient claude = claude(player);
        String refusal = "Esse bloco não pode ser movido para esse dia.";
        claude.callJson(
                "planejar_semana",
                Map.of("dias", List.of(plan("2026-12-10", "C"), plan("2026-12-11", "A"), plan("2026-12-11", "B"))));
        Map<String, JsonNode> friday = blocksOf(claude, "2026-12-11");
        long past =
                blocksOf(claude, "2026-12-10").get("Treino C").path("eventId").asLong();
        long first = friday.get("Treino A").path("eventId").asLong();
        long second = friday.get("Treino B").path("eventId").asLong();

        JsonNode moved = claude.callJson("mover_habito", Map.of("evento", second, "para", "2026-12-12"));
        claude.callJson(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Supino reto com barra", "peso_base_kg", 20))));
        claude.callJson(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        45,
                        "esforco",
                        7,
                        "dia",
                        "2026-12-11",
                        "series",
                        List.of(Map.of(
                                "exercicio", "Supino reto com barra", "carga_kg", 10, "series", 3, "repeticoes", 8))));

        assertThat(moved.path("narracao").asString())
                .isEqualTo("Treino B movido de sex 11/12 para sáb 12/12, no mesmo horário.");
        assertThat(blocksOf(claude, "2026-12-12")).containsOnlyKeys("Treino B");
        assertThat(errorText(claude.callTool("mover_habito", Map.of("evento", past, "para", "2026-12-12"))))
                .isEqualTo(refusal);
        assertThat(errorText(claude.callTool("mover_habito", Map.of("evento", first, "para", "2026-12-12"))))
                .isEqualTo(refusal);
        assertThat(errorText(claude.callTool("mover_habito", Map.of("evento", second, "para", "2026-12-13"))))
                .isEqualTo(refusal);
        assertThat(blocksOf(claude, "2026-12-10")).containsOnlyKeys("Treino C");
        assertThat(blocksOf(claude, "2026-12-11")).containsOnlyKeys("Treino A");
        assertThat(blocksOf(claude, "2026-12-12")).containsOnlyKeys("Treino B");
    }

    @Test
    void agendarHabitoSchedulesReading() throws Exception {
        String player = "player-agenda-reading";
        McpClient claude = claude(player);
        claude.callJson("horario_habito", Map.of("habito", "leitura", "inicio", "22:00"));
        Map<String, Object> weekly = new LinkedHashMap<>();
        weekly.put("habito", "leitura");
        weekly.put("dias_semana", List.of("seg", "qua"));
        weekly.put("a_partir_de", "2026-12-07");
        JsonNode series = claude.callJson("agendar_habito", weekly);
        claude.callJson("agendar_habito", Map.of("habito", "leitura", "dia", "2026-12-12"));

        assertThat(series.path("narracao").asString())
                .isEqualTo("Agendado \"Leitura\" (Leitura) toda semana (seg, qua), a partir de 07/12.");
        Map<String, List<String>> thisWeek = week(claude, "2026-12-06");
        assertThat(thisWeek.get("2026-12-07")).containsExactly("Leitura 22:00-22:30 série");
        assertThat(thisWeek.get("2026-12-08")).isEmpty();
        assertThat(thisWeek.get("2026-12-09")).containsExactly("Leitura 22:00-22:30 série");
        assertThat(thisWeek.get("2026-12-12")).containsExactly("Leitura 22:00-22:30");
        assertThat(week(claude, "2026-12-13").get("2026-12-14")).containsExactly("Leitura 22:00-22:30 série");
        assertThat(errorText(claude.callTool("agendar_habito", Map.of("habito", "treino", "dia", "2026-12-12"))))
                .contains("habito");
        long single =
                blocksOf(claude, "2026-12-12").get("Leitura").path("eventId").asLong();
        claude.callJson("mover_habito", Map.of("evento", single, "para", "2026-12-11"));
        assertThat(blocksOf(claude, "2026-12-11")).containsOnlyKeys("Leitura");
    }

    private Map<String, Object> sleepArguments(String at, int minutes) {
        Map<String, Object> arguments = new LinkedHashMap<>();
        arguments.put("dormir", at);
        arguments.put("duracao_min", minutes);
        return arguments;
    }

    @Test
    void horarioSonoSeriesChangesEveryNightFromItsStart() throws Exception {
        McpClient claude = claude("player-sleep-series");
        Map<String, Object> arguments = sleepArguments("22:30", 480);
        arguments.put("dias_semana", WORKWEEK);
        arguments.put("a_partir_de", "2026-12-09");

        JsonNode reply = claude.callJson("horario_sono", arguments);

        assertThat(reply.path("narracao").asString())
                .isEqualTo("Agendado \"Sono\" (Sono) toda semana (seg, ter, qua, qui, sex) às 22:30 por 480 min, "
                        + "a partir de 09/12.");
        Map<String, List<String>> week = sleep(claude, "2026-12-06");
        // The nights of Monday and Tuesday come before the series and keep the derived sleep (07:00 less 7 hours).
        assertThat(week.get("2026-12-06")).containsExactly("00:00-07:00");
        assertThat(week.get("2026-12-07")).containsExactly("00:00-07:00");
        assertThat(week.get("2026-12-08")).containsExactly("00:00-07:00");
        // Wednesday's night is the series' first: 22:30 to 06:30, split at midnight.
        assertThat(week.get("2026-12-09")).containsExactly("00:00-07:00", "22:30-24:00");
        assertThat(week.get("2026-12-10")).containsExactly("00:00-06:30", "22:30-24:00");
        assertThat(week.get("2026-12-11")).containsExactly("00:00-06:30", "22:30-24:00");
        // Saturday is not a weekday of the series: its night is the derived one, starting after midnight.
        assertThat(week.get("2026-12-12")).containsExactly("00:00-06:30");
        assertThat(sleep(claude, "2026-12-13").get("2026-12-13")).containsExactly("00:00-07:00");
        assertThat(sleep(claude, "2026-12-13").get("2026-12-14")).containsExactly("00:00-07:00", "22:30-24:00");
    }

    @Test
    void aLaterSleepChangeWinsFromItsOwnStartEvenWhenItStartsEarlier() throws Exception {
        McpClient claude = claude("player-sleep-two-series");
        Map<String, Object> first = sleepArguments("23:00", 480);
        first.put("dias_semana", WORKWEEK);
        first.put("a_partir_de", "2026-12-20");
        claude.callJson("horario_sono", first);
        Map<String, Object> second = sleepArguments("22:00", 480);
        second.put("dias_semana", WORKWEEK);
        second.put("a_partir_de", "2026-12-15");
        claude.callJson("horario_sono", second);

        Map<String, List<String>> before = sleep(claude, "2026-12-13");
        Map<String, List<String>> after = sleep(claude, "2026-12-20");

        // The change set last wins from its own start, 15/12: the night of the 16th and the nights after the first
        // series' start (the 22nd) both read 22:00, none reads 23:00.
        assertThat(before.get("2026-12-14")).containsExactly("00:00-07:00");
        assertThat(before.get("2026-12-16")).containsExactly("00:00-06:00", "22:00-24:00");
        assertThat(after.get("2026-12-22")).containsExactly("00:00-06:00", "22:00-24:00");
        assertThat(after.get("2026-12-23")).containsExactly("00:00-06:00", "22:00-24:00");
    }

    @Test
    void horarioSonoOnOneDayChangesOnlyThatNight() throws Exception {
        McpClient claude = claude("player-sleep-single");
        Map<String, Object> arguments = sleepArguments("23:00", 360);
        arguments.put("dia", "2026-12-10");

        JsonNode reply = claude.callJson("horario_sono", arguments);

        assertThat(reply.path("narracao").asString())
                .isEqualTo("Agendado \"Sono\" (Sono) em qui 10/12 às 23:00 por 360 min.");
        Map<String, List<String>> week = sleep(claude, "2026-12-06");
        assertThat(week.get("2026-12-09")).containsExactly("00:00-07:00");
        assertThat(week.get("2026-12-10")).containsExactly("00:00-07:00", "23:00-24:00");
        assertThat(week.get("2026-12-11")).containsExactly("00:00-05:00");
        assertThat(week.get("2026-12-12")).containsExactly("00:00-07:00");
        assertThat(rows("agenda_series", "player-sleep-single")).isZero();
        assertThat(rows("agenda_events", "player-sleep-single")).isEqualTo(1);
    }

    @Test
    void removerSonoDropsOneNightOnly() throws Exception {
        McpClient claude = claude("player-sleep-remove");

        JsonNode reply = claude.callJson("remover_sono", Map.of("dia", "2026-12-10"));

        assertThat(reply.path("narracao").asString())
                .isEqualTo("Removido \"Sono\" (Sono) da noite de qui 10/12; as outras noites seguem.");
        Map<String, List<String>> week = sleep(claude, "2026-12-06");
        // Thursday's night is gone: Friday has no sleep; the nights before and after are as they were.
        assertThat(week.get("2026-12-10")).containsExactly("00:00-07:00");
        assertThat(week.get("2026-12-11")).isEmpty();
        assertThat(week.get("2026-12-12")).containsExactly("00:00-07:00");
        assertThat(week.get("2026-12-09")).containsExactly("00:00-07:00");
    }

    @Test
    void removingTheSleepSeriesIsRefused() throws Exception {
        String player = "player-sleep-series-kept";
        McpClient claude = claude(player);
        Map<String, Object> arguments = sleepArguments("23:00", 420);
        arguments.put("dias_semana", List.of("dom", "seg", "ter", "qua", "qui", "sex", "sab"));
        arguments.put("a_partir_de", "2026-12-06");
        long series = claude.callJson("horario_sono", arguments)
                .path("result")
                .path("seriesId")
                .asLong();
        Map<String, List<String>> before = sleep(claude, "2026-12-06");
        String refusal = "O sono não se remove nem se edita como evento: use horario_sono para mudar o horário e "
                + "remover_sono para tirar uma noite.";

        assertThat(errorText(claude.callTool("remover_evento", Map.of("serie", series, "dia", "2026-12-10"))))
                .isEqualTo(refusal);
        assertThat(errorText(claude.callTool("remover_evento", Map.of("serie", series, "a_partir_de", "2026-12-08"))))
                .isEqualTo(refusal);
        assertThat(errorText(claude.callTool(
                        "editar_evento", Map.of("serie", series, "dia", "2026-12-10", "cancelar", true))))
                .isEqualTo(refusal);
        assertThat(sleep(claude, "2026-12-06")).isEqualTo(before);
        assertThat(rows("agenda_series", player)).isEqualTo(1);
        assertThatThrownBy(() -> agendaService.remove(
                        new PlayerRef(ISSUER, player), new EventRef(null, series, null), LocalDate.parse("2026-12-08")))
                .isInstanceOfSatisfying(AgendaExceptions.SleepSeriesRequiredException.class, e -> {
                    assertThat(e.type()).isEqualTo(DarumaProblemType.SLEEP_SERIES_REQUIRED);
                    assertThat(e.status()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
                });
    }

    @Test
    void aRecordedNightKeepsThePlannedSleep() throws Exception {
        McpClient claude = claude("player-sleep-recorded");
        Map<String, Object> arguments = sleepArguments("23:00", 420);
        arguments.put("dias_semana", List.of("dom", "seg", "ter", "qua", "qui", "sex", "sab"));
        arguments.put("a_partir_de", "2026-12-06");
        claude.callJson("horario_sono", arguments);
        Map<String, List<String>> planned = sleep(claude, "2026-12-06");

        claude.callJson("registrar_noite", Map.of("noite", "2026-12-09", "dormiu", "03:00", "acordou", "06:00"));

        assertThat(planned.get("2026-12-10")).containsExactly("00:00-06:00", "23:00-24:00");
        assertThat(sleep(claude, "2026-12-06")).isEqualTo(planned);
    }

    private static Map<String, Object> with(Map<String, Object> arguments, String name, Object value) {
        Map<String, Object> changed = new LinkedHashMap<>(arguments);
        changed.put(name, value);
        return changed;
    }
}
