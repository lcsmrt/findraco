package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.training.model.DayPlanEntry;
import com.lcs.daruma.training.model.EquipmentEntry;
import com.lcs.daruma.training.model.RecordWorkoutCommand;
import com.lcs.daruma.training.model.RoutineEntry;
import com.lcs.daruma.training.model.WorkoutSetEntry;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import com.lcs.daruma.training.response.WeekPlanResponse;
import com.lcs.daruma.training.response.WorkoutRecordedResponse;
import com.lcs.daruma.training.service.TrainingConfigService;
import com.lcs.daruma.training.service.WorkoutService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** The training tools: the gyms, the routines and the week plan, and the workouts. */
@Component
public class TrainingTools implements DarumaToolSet {

    private static final String EXERCISE =
            "{\"type\":\"string\",\"minLength\":1,\"maxLength\":60,\"description\":\"%s\"}";
    private static final String CATALOG_HINT =
            "Um exercício do catálogo (veja ver_catalogo), pelo código ou pelo nome " + "em português.";

    private static final String GYM_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"nome\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":60,\"description\":\"O nome da academia.\"},"
            + "\"equipamentos\":{\"type\":\"array\",\"maxItems\":40,\"description\":\"As máquinas e barras da "
            + "academia, cada uma com seu peso base. Cria a máquina ou atualiza a que tem o mesmo nome; nunca remove "
            + "uma máquina.\",\"items\":{\"type\":\"object\",\"properties\":{"
            + "\"exercicio\":" + EXERCISE.formatted(CATALOG_HINT) + ","
            + "\"maquina\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":60,\"description\":\"O nome da "
            + "máquina nesta academia (\\\"Flexora azul\\\"). Sem nome, vale o nome do exercício.\"},"
            + "\"peso_base_kg\":{\"type\":\"number\",\"minimum\":0,\"maximum\":500,\"description\":\"O peso da barra "
            + "ou da máquina vazia, em kg.\"}},\"required\":[\"exercicio\",\"peso_base_kg\"],"
            + "\"additionalProperties\":false}}},\"required\":[\"nome\",\"equipamentos\"],"
            + "\"additionalProperties\":false}";

    private static final String ROUTINE_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"codigo\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":8,\"description\":\"A letra da rotina "
            + "(A, B, C...). Uma rotina com o mesmo código é substituída.\"},"
            + "\"nome\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":60,\"description\":\"O nome da rotina.\"},"
            + "\"exercicios\":{\"type\":\"array\",\"maxItems\":40,\"items\":{\"type\":\"object\",\"properties\":{"
            + "\"exercicio\":" + EXERCISE.formatted(CATALOG_HINT) + ","
            + "\"series\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":20},"
            + "\"repeticoes\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":100}},"
            + "\"required\":[\"exercicio\",\"series\",\"repeticoes\"],\"additionalProperties\":false}}},"
            + "\"required\":[\"codigo\",\"nome\",\"exercicios\"],\"additionalProperties\":false}";

    private static final String PLAN_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"dias\":{\"type\":\"array\",\"minItems\":1,\"maxItems\":31,\"description\":\"Os dias a planejar; os "
            + "outros dias mantêm o plano. Um dia pode aparecer mais de uma vez, e cada rotina vira um treino do "
            + "dia. Sem rotina (null), o dia fica sem treino planejado.\","
            + "\"items\":{\"type\":\"object\",\"properties\":{"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"AAAA-MM-DD.\"},"
            + "\"rotina\":{\"type\":[\"string\",\"null\"],\"maxLength\":8,\"description\":\"O código da rotina.\"}},"
            + "\"required\":[\"dia\"],\"additionalProperties\":false}}},\"required\":[\"dias\"],"
            + "\"additionalProperties\":false}";

    private static final String WORKOUT_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"academia\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":60,\"description\":\"O nome de uma "
            + "academia cadastrada.\"},"
            + "\"minutos\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":600,\"description\":\"A duração do "
            + "treino.\"},"
            + "\"esforco\":{\"type\":\"integer\",\"minimum\":0,\"maximum\":10,\"description\":\"O esforço percebido "
            + "da sessão, de 0 a 10.\"},"
            + "\"series\":{\"type\":\"array\",\"maxItems\":60,\"description\":\"O que foi feito; pode incluir "
            + "exercícios fora da rotina.\",\"items\":{\"type\":\"object\",\"properties\":{"
            + "\"exercicio\":" + EXERCISE.formatted(CATALOG_HINT) + ","
            + "\"maquina\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":60,\"description\":\"O nome da "
            + "máquina da academia onde a série foi feita. Sem ele, vale a máquina usada por último ali para o "
            + "exercício.\"},"
            + "\"carga_kg\":{\"type\":\"number\",\"minimum\":0,\"maximum\":500,\"description\":\"A carga por "
            + "halter nos exercícios de halter; nos de barra ou máquina, o que foi colocado além do peso base (a "
            + "barra ou a máquina vazia, que o sistema soma).\"},"
            + "\"unilateral\":{\"type\":\"boolean\",\"description\":\"true quando a série foi feita um lado de "
            + "cada vez: carga e repetições valem por lado. Sem ele, vale o padrão do exercício (por lado nos de halter).\"},"
            + "\"aquecimento\":{\"type\":\"boolean\",\"description\":\"true quando a série foi de aquecimento: "
            + "fica registrada, mas não conta para força, recordes nem sugestão de carga. Sem ele, é série de "
            + "trabalho.\"},"
            + "\"series\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":20},"
            + "\"repeticoes\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":100}},"
            + "\"required\":[\"exercicio\",\"carga_kg\",\"series\",\"repeticoes\"],"
            + "\"additionalProperties\":false}},"
            + "\"rotina\":{\"type\":\"string\",\"maxLength\":8,\"description\":\"O código da rotina seguida.\"},"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"AAAA-MM-DD; sem ele vale o dia de "
            + "jogo de hoje.\"},"
            + "\"sessao\":{\"type\":\"string\",\"maxLength\":64,\"description\":\"A chave de uma sessão já "
            + "registrada, para corrigi-la: a nova versão passa a valer.\"},"
            + "\"chave\":{\"type\":\"string\",\"maxLength\":64,\"description\":\"UUID novo para cada pedido do "
            + "usuário; repita o mesmo se for tentar de novo o mesmo pedido.\"}},"
            + "\"required\":[\"academia\",\"minutos\",\"esforco\",\"series\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final TrainingConfigService config;
    private final WorkoutService workouts;

    public TrainingTools(DarumaToolRunner runner, TrainingConfigService config, WorkoutService workouts) {
        this.runner = runner;
        this.config = config;
        this.workouts = workouts;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "cadastrar_academia",
                        DarumaTool.WRITE,
                        "Cadastrar academia",
                        "Cadastra uma academia com suas máquinas e o peso base de cada uma (a barra do supino de 20 kg, "
                                + "por exemplo); duas máquinas do mesmo exercício têm nomes diferentes. Cadastrar de "
                                + "novo a mesma academia cria as máquinas novas e atualiza as de mesmo nome; nunca "
                                + "remove uma. O peso base entra no peso total de cada série, para comparar a "
                                + "progressão entre academias.",
                        false,
                        GYM_SCHEMA,
                        arguments -> runner.run("cadastrar_academia", player -> {
                            GymResponse gym = config.saveGym(
                                    player,
                                    DarumaToolArguments.requiredString(arguments, "nome"),
                                    DarumaToolArguments.objects(arguments, "equipamentos").stream()
                                            .map(item -> new EquipmentEntry(
                                                    DarumaToolArguments.requiredString(item, "exercicio"),
                                                    DarumaToolArguments.string(item, "maquina"),
                                                    DarumaToolArguments.requiredDecimal(item, "peso_base_kg")))
                                            .toList());
                            return new McpNarratedResponse<>(gym, DarumaNarration.gym(gym));
                        })),
                new DarumaTool(
                        "definir_rotina",
                        DarumaTool.WRITE,
                        "Definir rotina",
                        "Define uma rotina de treino (A, B, C...) com seus exercícios, séries e repetições alvo. "
                                + "Definir de novo o mesmo código substitui a rotina.",
                        false,
                        ROUTINE_SCHEMA,
                        arguments -> runner.run("definir_rotina", player -> {
                            RoutineResponse routine = config.saveRoutine(
                                    player,
                                    DarumaToolArguments.requiredString(arguments, "codigo"),
                                    DarumaToolArguments.requiredString(arguments, "nome"),
                                    DarumaToolArguments.objects(arguments, "exercicios").stream()
                                            .map(item -> new RoutineEntry(
                                                    DarumaToolArguments.requiredString(item, "exercicio"),
                                                    DarumaToolArguments.requiredInteger(item, "series", 1, 20),
                                                    DarumaToolArguments.requiredInteger(item, "repeticoes", 1, 100)))
                                            .toList());
                            return new McpNarratedResponse<>(routine, DarumaNarration.routine(routine));
                        })),
                new DarumaTool(
                        "planejar_semana",
                        DarumaTool.WRITE,
                        "Planejar semana",
                        "Planeja qual rotina cai em cada dia. Só os dias citados mudam; um dia pode ter mais de um "
                                + "treino (cite o dia de novo com outra rotina) e um dia sem rotina fica sem treino "
                                + "planejado.",
                        false,
                        PLAN_SCHEMA,
                        arguments -> runner.run("planejar_semana", player -> {
                            WeekPlanResponse plan = config.planWeek(
                                    player,
                                    DarumaToolArguments.objects(arguments, "dias").stream()
                                            .map(TrainingTools::day)
                                            .toList());
                            return new McpNarratedResponse<>(plan, DarumaNarration.weekPlan(plan));
                        })),
                new DarumaTool(
                        "registrar_treino",
                        DarumaTool.WRITE,
                        "Registrar treino",
                        "Registra um treino: a academia, a duração, o esforço (0 a 10) e as séries feitas, cada uma "
                                + "com a carga colocada. O total de cada série soma a carga ao peso base atual da "
                                + "máquina: corrigir o peso base corrige também as séries antigas dela. Cada série "
                                + "fica na sua máquina, então trocar de academia não distorce a progressão. Uma série sem "
                                + "'maquina' vai para a máquina usada por último naquela academia para o exercício; "
                                + "um nome que a academia não tem recusa o treino. A resposta traz a chave da "
                                + "sessão; mandá-la de novo em 'sessao' corrige a sessão.",
                        false,
                        WORKOUT_SCHEMA,
                        arguments -> runner.run("registrar_treino", player -> {
                            WorkoutRecordedResponse workout = workouts.record(
                                    player,
                                    new RecordWorkoutCommand(
                                            DarumaToolArguments.string(arguments, "sessao"),
                                            DarumaToolArguments.date(arguments, "dia"),
                                            DarumaToolArguments.requiredString(arguments, "academia"),
                                            DarumaToolArguments.string(arguments, "rotina"),
                                            DarumaToolArguments.requiredInteger(arguments, "minutos", 1, 600),
                                            DarumaToolArguments.requiredInteger(arguments, "esforco", 0, 10),
                                            DarumaToolArguments.objects(arguments, "series").stream()
                                                    .map(item -> new WorkoutSetEntry(
                                                            DarumaToolArguments.requiredString(item, "exercicio"),
                                                            null,
                                                            DarumaToolArguments.string(item, "maquina"),
                                                            DarumaToolArguments.requiredDecimal(item, "carga_kg"),
                                                            DarumaToolArguments.requiredInteger(item, "series", 1, 20),
                                                            DarumaToolArguments.requiredInteger(
                                                                    item, "repeticoes", 1, 100),
                                                            DarumaToolArguments.booleanOrNull(item, "unilateral"),
                                                            DarumaToolArguments.booleanOrNull(item, "aquecimento")))
                                                    .toList(),
                                            DarumaToolArguments.key(arguments),
                                            null,
                                            NightSource.MCP));
                            return new McpNarratedResponse<>(workout, DarumaNarration.workout(workout));
                        })));
    }

    private static DayPlanEntry day(Map<String, Object> item) {
        return new DayPlanEntry(
                DarumaToolArguments.requiredDate(item, "dia"), DarumaToolArguments.string(item, "rotina"));
    }
}
