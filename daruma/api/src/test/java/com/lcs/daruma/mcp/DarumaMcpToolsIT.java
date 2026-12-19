package com.lcs.daruma.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.Equivalence;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.repository.MachineRepository;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;

/** The tools Claude reads and writes with: what they list, what they answer and what the narration says. */
class DarumaMcpToolsIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-tools";

    private static final List<String> WRITE_TOOLS = List.of(
            "registrar_noite",
            "registrar_checkin",
            "registrar_treino",
            "registrar_leitura",
            "registrar_peso",
            "registrar_vo2max",
            "usar_folga",
            "focar_habito",
            "responder_pergunta",
            "remover_registro",
            "configurar_perfil",
            "configurar_metas",
            "cadastrar_academia",
            "definir_rotina",
            "planejar_semana",
            "cadastrar_livro",
            "agendar",
            "editar_evento",
            "remover_evento",
            "agendar_habito",
            "mover_habito",
            "horario_habito",
            "horario_sono",
            "remover_sono");

    private static final List<String> READ_TOOLS =
            List.of("ver_personagem", "ver_ficha", "ver_semana", "ver_treino", "ver_catalogo");

    @Autowired
    private MachineRepository machines;

    private JsonNode call(String tool, Map<String, Object> arguments) throws Exception {
        return mcpClient(PLAYER, READ_WRITE).callJson(tool, arguments);
    }

    private JsonNode home() throws Exception {
        return call("ver_personagem", Map.of()).path("result");
    }

    private void gym() throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Supino reto com barra", "peso_base_kg", 20))));
    }

    @Test
    void registrarCheckinStoresEightMinusQualidadeSono() throws Exception {
        call("registrar_checkin", Map.of("qualidade_sono", 6, "estresse", 2, "fadiga", 3, "dor", 1));

        assertThat(darumaJdbc
                        .sql("SELECT sleep_quality FROM checkin_facts")
                        .query(Integer.class)
                        .list())
                .containsExactly(2);
    }

    @Test
    void registrarCheckinDescribesAndNarratesQualityHighIsGood() throws Exception {
        JsonNode tool = mcpClient(PLAYER, READ_WRITE)
                .listTools()
                .valueStream()
                .filter(candidate -> candidate.path("name").asString().equals("registrar_checkin"))
                .findFirst()
                .orElseThrow();
        JsonNode reply = call(
                "registrar_checkin",
                Map.of("qualidade_sono", 6, "estresse", 2, "fadiga", 3, "dor", 1, "dia", "2026-11-20"));

        assertThat(tool.path("inputSchema")
                        .path("properties")
                        .path("qualidade_sono")
                        .path("description")
                        .asString())
                .isEqualTo("Qualidade do sono: 1 péssima a 7 muito bem.");
        assertThat(reply.path("narracao").asString())
                .isEqualTo("Check-in de 20/11 registrado: qualidade do sono 6 de 7 (7 é muito bem), estresse 2, "
                        + "fadiga 3, dor 1 (7 é o máximo).");
    }

    @Test
    void registrarNoiteTakesOnlyTheTimes() throws Exception {
        JsonNode schema = mcpClient(PLAYER, READ_WRITE)
                .listTools()
                .valueStream()
                .filter(candidate -> candidate.path("name").asString().equals("registrar_noite"))
                .findFirst()
                .orElseThrow()
                .path("inputSchema");

        JsonNode reply = call("registrar_noite", Map.of("noite", "2026-01-10", "dormiu", "23:40", "acordou", "07:10"));

        assertThat(schema.path("properties").propertyNames())
                .containsExactlyInAnyOrder("dormiu", "acordou", "noite", "chave");
        assertThat(schema.path("required").valueStream().map(JsonNode::asString))
                .containsExactlyInAnyOrder("dormiu", "acordou");
        assertThat(reply.path("result").path("durationMinutes").asInt()).isEqualTo(450);
        assertThat(count("sleep_facts WHERE wake_feeling IS NULL")).isOne();
    }

    @Test
    void toolListHoldsTheV1Tools() throws Exception {
        JsonNode tools = mcpClient(PLAYER, READ_WRITE).listTools();

        List<String> writes = tools.valueStream()
                .filter(tool -> !tool.path("annotations").path("readOnlyHint").asBoolean())
                .map(tool -> tool.path("name").asString())
                .toList();
        List<String> reads = tools.valueStream()
                .filter(tool -> tool.path("annotations").path("readOnlyHint").asBoolean())
                .map(tool -> tool.path("name").asString())
                .toList();
        assertThat(writes).containsExactlyInAnyOrderElementsOf(WRITE_TOOLS);
        assertThat(reads).containsExactlyInAnyOrderElementsOf(READ_TOOLS);
    }

    @Test
    void writeToolsReturnStructuredResultAndTemplateNarration() throws Exception {
        LocalDate today = gameToday();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        // A good Sono week two weeks back earns the folga that usar_folga spends.
        for (int offset = 0; offset < 5; offset++) {
            call(
                    "registrar_noite",
                    Map.of(
                            "noite",
                            weekStart.minusWeeks(2).plusDays(offset).toString(),
                            "dormiu",
                            "23:00",
                            "acordou",
                            "06:30"));
        }
        gym();
        long book = call(
                        "cadastrar_livro",
                        Map.of(
                                "titulo",
                                "Meditações",
                                "autor",
                                "Marco Aurélio",
                                "paginas",
                                320,
                                "area",
                                "filosofia",
                                "genero",
                                "Estoicismo"))
                .path("result")
                .path("id")
                .asLong();
        Map<String, Map<String, Object>> calls = new LinkedHashMap<>();
        calls.put(
                "registrar_noite",
                Map.of(
                        "dormiu",
                        "23:00",
                        "acordou",
                        "06:30",
                        "noite",
                        today.minusDays(1).toString()));
        calls.put("registrar_checkin", Map.of("qualidade_sono", 3, "estresse", 2, "fadiga", 3, "dor", 1));
        calls.put(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        45,
                        "esforco",
                        7,
                        "series",
                        List.of(Map.of(
                                "exercicio", "Supino reto com barra", "carga_kg", 10, "series", 3, "repeticoes", 8))));
        calls.put("registrar_leitura", Map.of("livro", book, "paginas", 12));
        calls.put("registrar_peso", Map.of("kg", 80));
        calls.put("registrar_vo2max", Map.of("fonte", "relogio", "valor", 44.5));
        calls.put("usar_folga", Map.of("habito", "sono", "dia", today.toString()));
        calls.put("remover_registro", Map.of("tipo", "peso", "chave", today.toString()));
        calls.put("configurar_perfil", Map.of("nascimento", "1990-05-03", "sexo", "M", "animal", "cachorro"));
        calls.put("configurar_metas", Map.of("treinos_semana", 4));
        calls.put(
                "definir_rotina",
                Map.of(
                        "codigo",
                        "A",
                        "nome",
                        "Peito",
                        "exercicios",
                        List.of(Map.of("exercicio", "Supino reto com barra", "series", 4, "repeticoes", 8))));
        calls.put("planejar_semana", Map.of("dias", List.of(Map.of("dia", today.toString(), "rotina", "A"))));

        Map<String, JsonNode> replies = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, Object>> entry : calls.entrySet()) {
            JsonNode reply = call(entry.getKey(), entry.getValue());

            assertThat(reply.path("result").isObject())
                    .as("result of %s", entry.getKey())
                    .isTrue();
            assertThat(reply.path("narracao").asString())
                    .as("narration of %s", entry.getKey())
                    .isNotBlank();
            replies.put(entry.getKey(), reply);
        }
        String dayAndMonth = "%02d/%02d".formatted(today.getDayOfMonth(), today.getMonthValue());
        assertThat(replies.get("registrar_peso").path("narracao").asString())
                .isEqualTo("Peso de " + dayAndMonth + " registrado: 80,0 kg.");
        assertThat(replies.get("usar_folga").path("narracao").asString())
                .isEqualTo("Folga de sono usada em " + dayAndMonth
                        + ": o dia conta para a meta de sono. Restam 0 folgas de sono.");
        assertThat(replies.get("usar_folga").path("result").path("folgasLeft").asInt())
                .isZero();
        String weekStartDayAndMonth = "%02d/%02d".formatted(weekStart.getDayOfMonth(), weekStart.getMonthValue());
        String weekday = List.of("seg", "ter", "qua", "qui", "sex", "sáb", "dom")
                .get(today.getDayOfWeek().getValue() - 1);
        assertThat(replies.get("configurar_perfil").path("narracao").asString())
                .isEqualTo("Perfil atualizado: nascimento 1990-05-03, sexo M, companheiro cachorro.");
        assertThat(replies.get("configurar_metas").path("narracao").asString())
                .isEqualTo("Metas valendo desde " + weekStartDayAndMonth
                        + ": 4 treinos e 5 dias de leitura por semana; despertar: sem horário de despertar.");
        assertThat(replies.get("definir_rotina").path("narracao").asString())
                .isEqualTo("Rotina A (Peito) salva: Supino reto com barra 4x8.");
        assertThat(replies.get("planejar_semana").path("narracao").asString())
                .isEqualTo("Plano salvo: " + weekday + " " + dayAndMonth + " rotina A.");
        assertThat(replies.get("remover_registro").path("narracao").asString())
                .isEqualTo("Registro removido: peso " + today
                        + ". Nada foi apagado; registrar de novo com a mesma chave devolve o registro.");
    }

    private void trainToday() throws Exception {
        gym();
        call(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        45,
                        "esforco",
                        7,
                        "series",
                        List.of(Map.of(
                                "exercicio", "Supino reto com barra", "carga_kg", 10, "series", 3, "repeticoes", 8))));
    }

    @Test
    void verPersonagemNarratesEachHabitsStageAndScore() throws Exception {
        trainToday();

        String unfocused = call("ver_personagem", Map.of()).path("narracao").asString();
        call("focar_habito", Map.of("habito", "treino"));
        String focused = call("ver_personagem", Map.of()).path("narracao").asString();

        assertThat(unfocused)
                .contains("Hábitos: Sono Novo, 0 pontos, faltam 10 para Em formação; "
                        + "Treino Novo, 1 ponto, faltam 9 para Em formação; "
                        + "Leitura Novo, 0 pontos, faltam 10 para Em formação.")
                .contains("Nenhum hábito em foco.");
        assertThat(focused)
                .contains("Hábitos: Treino (foco) Novo, 1 ponto, faltam 9 para Em formação; "
                        + "Sono Novo, 0 pontos, faltam 10 para Em formação; "
                        + "Leitura Novo, 0 pontos, faltam 10 para Em formação.")
                .doesNotContain("Nenhum hábito em foco.");
    }

    private static String dayAndMonth(LocalDate day) {
        return "%02d/%02d".formatted(day.getDayOfMonth(), day.getMonthValue());
    }

    private void recordNightTwoDaysAgo() throws Exception {
        call(
                "registrar_noite",
                Map.of(
                        "dormiu",
                        "23:00",
                        "acordou",
                        "06:30",
                        "noite",
                        gameToday().minusDays(2).toString()));
    }

    @Test
    void verPersonagemListsTheOpenQuestions() throws Exception {
        recordNightTwoDaysAgo();
        String night = dayAndMonth(gameToday().minusDays(1));

        JsonNode reply = call("ver_personagem", Map.of());

        assertThat(reply.path("result")
                        .path("questions")
                        .valueStream()
                        .map(q -> q.path("habit").asString()))
                .containsExactly("sleep");
        assertThat(reply.path("result").path("questions").get(0).path("day").asString())
                .isEqualTo(gameToday().minusDays(1).toString());
        assertThat(reply.path("narracao").asString())
                .contains("Perguntas abertas: Sono da noite de " + night + ".")
                .doesNotContain("Nenhuma pergunta aberta.");
    }

    @Test
    void responderPerguntaClosesTheQuestion() throws Exception {
        recordNightTwoDaysAgo();
        String yesterday = gameToday().minusDays(1).toString();
        String night = dayAndMonth(gameToday().minusDays(1));

        JsonNode answered = call("responder_pergunta", Map.of("habito", "sono", "dia", yesterday));
        JsonNode next = call("ver_personagem", Map.of());
        JsonNode again = mcpClient(PLAYER, READ_WRITE)
                .callTool("responder_pergunta", Map.of("habito", "sono", "dia", yesterday));

        assertThat(answered.path("narracao").asString()).isEqualTo("Pergunta de sono de " + night + " fechada.");
        assertThat(next.path("result").path("questions")).isEmpty();
        assertThat(next.path("narracao").asString()).contains("Nenhuma pergunta aberta.");
        assertThat(errorText(again)).isEqualTo("Não há pergunta aberta para esse dia.");
    }

    @Test
    void focarHabitoAddsRefusesAndRemoves() throws Exception {
        JsonNode added = call("focar_habito", Map.of("habito", "treino", "acao", "adicionar"));
        JsonNode refused = mcpClient(PLAYER, READ_WRITE).callTool("focar_habito", Map.of("habito", "leitura"));
        JsonNode removed = call("focar_habito", Map.of("habito", "treino", "acao", "remover"));

        assertThat(added.path("narracao").asString()).isEqualTo("Foco: Treino.");
        assertThat(added.path("result").path("foci").get(0).asString()).isEqualTo("training");
        assertThat(errorText(refused)).isEqualTo("Seu foco atual ainda não está Estável.");
        assertThat(removed.path("narracao").asString()).isEqualTo("Nenhum hábito em foco.");
        assertThat(removed.path("result").path("foci")).isEmpty();
        assertThat(count("focus_facts")).isEqualTo(2);
    }

    @Test
    void narrationNeverMentionsSaude() throws Exception {
        LocalDate lastWeekStart = gameToday()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
                .minusWeeks(1);
        for (int offset = 0; offset < 4; offset++) {
            call(
                    "registrar_noite",
                    Map.of("noite", lastWeekStart.plusDays(offset).toString(), "dormiu", "01:00", "acordou", "05:00"));
        }

        String home = call("ver_personagem", Map.of()).path("narracao").asString();
        String week = call("ver_semana", Map.of()).path("narracao").asString();

        assertThat(home).isNotBlank().doesNotContain("Saúde");
        assertThat(week).contains("Resumo").doesNotContain("Saúde");
    }

    @Test
    void removalMakesRecordAbsentAndKeepsRows() throws Exception {
        gym();
        call(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        120,
                        "esforco",
                        10,
                        "sessao",
                        "s-1",
                        "series",
                        List.of(Map.of(
                                "exercicio", "Supino reto com barra", "carga_kg", 10, "series", 3, "repeticoes", 8))));
        JsonNode before = home();
        // 120 min at effort 10 is a load of 1200: Fadiga 80, shown, and one session toward the habit.
        assertThat(before.path("fadiga").path("value").asInt()).isEqualTo(80);
        assertThat(before.path("today").path("workouts").asInt()).isEqualTo(1);
        assertThat(before.path("habits").path(1).path("done").asInt()).isEqualTo(1);

        JsonNode removed = call("remover_registro", Map.of("tipo", "treino", "chave", "s-1"));
        JsonNode after = home();

        assertThat(removed.path("result").path("key").asString()).isEqualTo("s-1");
        assertThat(after.path("fadiga").isNull()).isTrue();
        assertThat(after.path("today").path("workouts").asInt()).isZero();
        assertThat(after.path("habits").path(1).path("done").asInt()).isZero();
        assertThat(count("workout_sessions")).isEqualTo(1);
        assertThat(count("workout_sets")).isEqualTo(1);
        assertThat(count("record_removals")).isEqualTo(1);
        JsonNode unknown =
                mcpClient(PLAYER, READ_WRITE).callTool("remover_registro", Map.of("tipo", "treino", "chave", "nope"));
        assertThat(errorText(unknown)).isEqualTo("Registro não encontrado.");
        assertThat(count("record_removals")).isEqualTo(1);
    }

    @Test
    void correctionAfterRemovalIsEffectiveAgain() throws Exception {
        long book = call(
                        "cadastrar_livro",
                        Map.of(
                                "titulo",
                                "Meditações",
                                "autor",
                                "Marco Aurélio",
                                "paginas",
                                320,
                                "area",
                                "filosofia",
                                "genero",
                                "Estoicismo"))
                .path("result")
                .path("id")
                .asLong();
        Map<String, Object> reading = Map.of("livro", book, "paginas", 12, "chave", "r-1");
        call("registrar_leitura", reading);
        assertThat(home().path("today").path("pages").asInt()).isEqualTo(12);

        call("remover_registro", Map.of("tipo", "leitura", "chave", "r-1"));
        assertThat(home().path("today").path("pages").asInt()).isZero();
        call("registrar_leitura", reading);

        assertThat(home().path("today").path("pages").asInt()).isEqualTo(12);
        assertThat(count("record_removals")).isEqualTo(1);
        assertThat(count("reading_facts")).isEqualTo(2);
    }

    @Test
    void verTreinoListsMachinesAndEquivalences() throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bernal",
                        "equipamentos",
                        List.of(
                                Map.of("exercicio", "Cadeira extensora", "peso_base_kg", 0),
                                Map.of("exercicio", "Cadeira flexora", "maquina", "Mesa flexora", "peso_base_kg", 5))));
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Cadeira extensora", "peso_base_kg", 10))));
        List<Long> extensoras = darumaJdbc
                .sql("SELECT m.id FROM machines m JOIN gyms g ON g.id = m.gym_id "
                        + "WHERE m.exercise = 'CADEIRA_EXTENSORA' ORDER BY g.name")
                .query(Long.class)
                .list();
        machines.upsertEquivalence(
                new Equivalence(extensoras.get(0), 20, 10, extensoras.get(1), 15, 10), Instant.now());

        JsonNode reply = call("ver_treino", Map.of());

        JsonNode bernal = reply.path("result")
                .path("gyms")
                .valueStream()
                .filter(g -> "Bernal".equals(g.path("name").asString()))
                .findFirst()
                .orElseThrow();
        assertThat(bernal.path("machines")
                        .valueStream()
                        .map(m -> m.path("name").asString() + " "
                                + m.path("baseKg").asDouble()))
                .containsExactlyInAnyOrder("Cadeira extensora 0.0", "Mesa flexora 5.0");
        JsonNode equivalence = reply.path("result").path("equivalences").get(0);
        assertThat(equivalence.path("exercise").asString()).isEqualTo("Cadeira extensora");
        assertThat(equivalence.path("gymA").asString()).isEqualTo("Bernal");
        assertThat(equivalence.path("loadA").asDouble()).isEqualTo(20.0);
        assertThat(equivalence.path("gymB").asString()).isEqualTo("Bulk");
        assertThat(equivalence.path("loadB").asDouble()).isEqualTo(15.0);
        assertThat(reply.path("narracao").asString())
                .contains("Bernal (Cadeira extensora base 0 kg, Cadeira flexora Mesa flexora base 5 kg)")
                .contains("Bulk (Cadeira extensora base 10 kg)")
                .contains("Cadeira extensora: 20 kg x10 em Cadeira extensora (Bernal) ≈ 15 kg x10 em Cadeira extensora "
                        + "(Bulk)");
    }

    private void tableGym() throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bernal Mesas",
                        "equipamentos",
                        List.of(
                                Map.of("exercicio", "Mesa flexora", "maquina", "Mesa azul", "peso_base_kg", 10),
                                Map.of("exercicio", "Mesa flexora", "maquina", "Mesa preta", "peso_base_kg", 5))));
    }

    private Map<String, Object> tableSet(String machine, boolean unilateral, String key) {
        Map<String, Object> set = new java.util.HashMap<>();
        set.put("exercicio", "Mesa flexora");
        set.put("carga_kg", 20);
        set.put("series", 3);
        set.put("repeticoes", 10);
        if (machine != null) {
            set.put("maquina", machine);
        }
        if (unilateral) {
            set.put("unilateral", true);
        }
        return Map.of("academia", "Bernal Mesas", "minutos", 45, "esforco", 7, "series", List.of(set), "chave", key);
    }

    private List<Map<String, Object>> tableSets() {
        return darumaJdbc
                .sql(
                        "SELECT m.name AS machine, w.unilateral FROM workout_sets w JOIN machines m ON m.id = w.machine_id "
                                + "JOIN gyms g ON g.id = m.gym_id WHERE g.name = 'Bernal Mesas' ORDER BY w.id")
                .query()
                .listOfRows();
    }

    @Test
    void registrarTreinoDescribesTheLoadConvention() throws Exception {
        JsonNode set = mcpClient(PLAYER, READ_WRITE)
                .listTools()
                .valueStream()
                .filter(candidate -> candidate.path("name").asString().equals("registrar_treino"))
                .findFirst()
                .orElseThrow();
        JsonNode properties = set.path("inputSchema")
                .path("properties")
                .path("series")
                .path("items")
                .path("properties");

        assertThat(properties.path("carga_kg").path("description").asString())
                .startsWith("A carga por halter nos exercícios de halter; nos de barra ou máquina, o que foi "
                        + "colocado além do peso base");
        assertThat(properties.path("maquina").path("maxLength").asInt()).isEqualTo(60);
        assertThat(properties.path("unilateral").path("type").asString()).isEqualTo("boolean");
        assertThat(set.path("description").asString())
                .contains("sem 'maquina' vai para a máquina usada por último naquela academia");
    }

    @Test
    void registrarTreinoAttachesTheNamedMachine() throws Exception {
        tableGym();

        JsonNode reply = call("registrar_treino", tableSet("mesa PRETA", false, "chave-maquina-nomeada"));

        assertThat(tableSets()).hasSize(1);
        assertThat(tableSets().getFirst().get("machine")).isEqualTo("Mesa preta");
        assertThat(reply.path("narracao").asString()).contains("em Mesa preta");
    }

    @Test
    void unknownMachineNameRefusesNamingTheGymMachines() throws Exception {
        tableGym();
        long before = count("workout_sessions");

        JsonNode reply = mcpClient(PLAYER, READ_WRITE)
                .callTool("registrar_treino", tableSet("Mesa verde", false, "chave-maquina-errada"));

        assertThat(errorText(reply))
                .isEqualTo("Máquina não encontrada: Mesa verde. Em Bernal Mesas, Mesa flexora tem: Mesa azul, "
                        + "Mesa preta.");
        assertThat(count("workout_sessions")).isEqualTo(before);
    }

    @Test
    void registrarTreinoStoresUnilateral() throws Exception {
        tableGym();

        JsonNode reply = call("registrar_treino", tableSet("Mesa azul", true, "chave-unilateral"));

        assertThat(tableSets()).hasSize(1);
        assertThat(tableSets().getFirst().get("unilateral")).isEqualTo(true);
        assertThat(reply.path("narracao").asString()).contains("por lado");
    }

    private List<String> sideOf(String exercise) {
        return darumaJdbc
                .sql("SELECT unilateral::text FROM workout_sets WHERE exercise = :exercise")
                .param("exercise", exercise)
                .query(String.class)
                .list();
    }

    private Map<String, Object> bernalSet(String exercise, Boolean unilateral, String key) {
        Map<String, Object> set = new java.util.HashMap<>();
        set.put("exercicio", exercise);
        set.put("carga_kg", 10);
        set.put("series", 3);
        set.put("repeticoes", 10);
        if (unilateral != null) {
            set.put("unilateral", unilateral);
        }
        return Map.of("academia", "Bernal Mesas", "minutos", 45, "esforco", 7, "series", List.of(set), "chave", key);
    }

    @Test
    void aSetWithoutASideTakesTheExerciseDefault() throws Exception {
        tableGym();

        call("registrar_treino", bernalSet("Rosca alternada", null, "chave-rosca"));
        call("registrar_treino", bernalSet("Puxada frontal", null, "chave-puxada"));

        assertThat(sideOf("ROSCA_ALTERNADA")).containsExactly("true");
        assertThat(sideOf("PUXADA_FRONTAL")).containsExactly("false");
    }

    @Test
    void aSentSideOverridesTheDefault() throws Exception {
        tableGym();

        call("registrar_treino", bernalSet("Elevação lateral", false, "chave-elevacao"));

        assertThat(sideOf("ELEVACAO_LATERAL")).containsExactly("false");
    }

    @Test
    void theCatalogSaysWhichExercisesArePerSide() throws Exception {
        JsonNode reply = mcpClient(PLAYER, READ_WRITE).callJson("ver_catalogo", Map.of());

        assertThat(reply.path("result")
                        .path("exercises")
                        .valueStream()
                        .filter(e -> "Elevação lateral".equals(e.path("name").asString()))
                        .findFirst()
                        .orElseThrow()
                        .path("perSide")
                        .asBoolean())
                .isTrue();
        assertThat(reply.path("result")
                        .path("exercises")
                        .valueStream()
                        .filter(e -> "Puxada frontal".equals(e.path("name").asString()))
                        .findFirst()
                        .orElseThrow()
                        .path("perSide")
                        .asBoolean())
                .isFalse();
    }

    @Test
    void verCatalogoListsTheNewExercises() throws Exception {
        JsonNode reply = mcpClient(PLAYER, READ_WRITE).callJson("ver_catalogo", Map.of());

        JsonNode hammer = reply.path("result")
                .path("exercises")
                .valueStream()
                .filter(e -> "Rosca martelo".equals(e.path("name").asString()))
                .findFirst()
                .orElseThrow();
        assertThat(hammer.path("muscleGroupLabel").asString()).isEqualTo("Bíceps");
        assertThat(hammer.path("rulerLift").asBoolean()).isFalse();
        assertThat(reply.path("result")
                        .path("exercises")
                        .valueStream()
                        .map(e -> e.path("name").asString()))
                .contains("Supino reto com barra", "Rosca direta", "Rosca martelo");
        assertThat(reply.path("narracao").asString()).contains("Rosca martelo (Halter)");
    }

    @Test
    void verFichaNarratesRatiosAndRecordsWithoutEstimatedKg() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        gym();
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bernal",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Panturrilha em pé", "peso_base_kg", 0))));
        call(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        60,
                        "esforco",
                        7,
                        "dia",
                        day.toString(),
                        "series",
                        List.of(Map.of(
                                "exercicio", "Supino reto com barra", "carga_kg", 5, "series", 3, "repeticoes", 10))));
        call(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bernal",
                        "minutos",
                        45,
                        "esforco",
                        7,
                        "dia",
                        day.toString(),
                        "series",
                        List.of(Map.of(
                                "exercicio", "Panturrilha em pé", "carga_kg", 60, "series", 2, "repeticoes", 12))));
        call(
                "configurar_perfil",
                Map.of("nascimento", gameToday().minusYears(28).toString(), "sexo", "M"));
        call("registrar_peso", Map.of("kg", 62, "dia", day.toString()));

        String narration = call("ver_ficha", Map.of()).path("narracao").asString();

        // The estimates 33,3 kg (25 x 10) and 84 kg (60 x 12) are never said.
        assertThat(narration)
                .contains(
                        "Supino reto com barra Iniciante III, ×0,54 do peso, estimado de 25 kg × 10; 27,5 kg × 10 → Iniciante II")
                .doesNotContain("Panturrilha em pé (Bernal) 60 kg × 12")
                .doesNotContain("33,3")
                .doesNotContain("84");
    }

    @Test
    void verFichaNamesEachAttributesTierDivisionAndNextStep() throws Exception {
        LocalDate day = gameToday().minusDays(3);
        gym();
        call(
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        60,
                        "esforco",
                        7,
                        "dia",
                        day.toString(),
                        "series",
                        List.of(Map.of(
                                "exercicio", "Supino reto com barra", "carga_kg", 45, "series", 3, "repeticoes", 5))));
        call(
                "configurar_perfil",
                Map.of("nascimento", gameToday().minusYears(30).toString(), "sexo", "M"));
        call("registrar_peso", Map.of("kg", 80, "dia", day.toString()));

        String narration = call("ver_ficha", Map.of()).path("narracao").asString();

        assertThat(narration)
                .contains("Força Praticante III (acima de ~31% de quem treina; próximo: Praticante II)")
                .contains(
                        "Supino reto com barra Praticante III, ×0,95 do peso, estimado de 65 kg × 5; 70 kg × 5 → Praticante II")
                .contains("Vigor sem nível: registre 7 noites (0/7)")
                .contains(
                        "Escada: Iniciante, Praticante, Intermediário, Experiente, Avançado, Mestre, Grão-mestre, Lenda, cada um de IV a I.")
                .doesNotContain("Faltam peso");
    }

    @Test
    void catalogListsExercisesGroupsRulerLiftsAndAreas() throws Exception {
        JsonNode reply = mcpClient(PLAYER, READ_WRITE).callJson("ver_catalogo", Map.of());

        JsonNode result = reply.path("result");
        assertThat(result.path("exercises")).hasSize(Exercise.values().length);
        JsonNode bench = result.path("exercises")
                .valueStream()
                .filter(e -> "Supino reto com barra".equals(e.path("name").asString()))
                .findFirst()
                .orElseThrow();
        assertThat(bench.path("muscleGroupLabel").asString()).isEqualTo("Peito");
        assertThat(bench.path("equipmentLabel").asString()).isEqualTo("Barra livre");
        assertThat(bench.path("rulerLift").asBoolean()).isTrue();
        assertThat(result.path("rulerLifts").valueStream().map(JsonNode::asString))
                .containsExactlyInAnyOrder(
                        "Agachamento livre",
                        "Supino reto com barra",
                        "Levantamento terra",
                        "Desenvolvimento com barra",
                        "Remada curvada com barra",
                        "Barra fixa");
        assertThat(result.path("areas")).hasSize(12);
        assertThat(result.path("areas").valueStream().map(a -> a.path("name").asString()))
                .contains("Filosofia", "Economia e negócios");
        assertThat(reply.path("narracao").asString())
                .contains("Peito: Supino reto com barra (Barra livre)")
                .contains("Régua de Força: Agachamento livre, Supino reto com barra");
        assertThat(count("players")).isZero();
    }
}
