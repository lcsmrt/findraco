package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.training.model.DayPlanEntry;
import com.lcs.daruma.training.model.EquipmentEntry;
import com.lcs.daruma.training.model.RoutineEntry;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import com.lcs.daruma.training.response.WeekPlanResponse;
import com.lcs.daruma.training.service.TrainingConfigService;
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
            + "\"equipamentos\":{\"type\":\"array\",\"maxItems\":40,\"description\":\"O peso base de cada barra ou "
            + "máquina; substitui os pesos que a academia já tinha.\",\"items\":{\"type\":\"object\",\"properties\":{"
            + "\"exercicio\":" + EXERCISE.formatted(CATALOG_HINT) + ","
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
            + "outros dias mantêm o plano. Sem rotina (null), o dia fica sem treino planejado.\","
            + "\"items\":{\"type\":\"object\",\"properties\":{"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"AAAA-MM-DD.\"},"
            + "\"rotina\":{\"type\":[\"string\",\"null\"],\"maxLength\":8,\"description\":\"O código da rotina.\"}},"
            + "\"required\":[\"dia\"],\"additionalProperties\":false}}},\"required\":[\"dias\"],"
            + "\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final TrainingConfigService config;

    public TrainingTools(DarumaToolRunner runner, TrainingConfigService config) {
        this.runner = runner;
        this.config = config;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "cadastrar_academia",
                        DarumaTool.WRITE,
                        "Cadastrar academia",
                        "Cadastra uma academia com o peso base de cada barra ou máquina (a barra do supino de 20 kg, "
                                + "por exemplo). Cadastrar de novo a mesma academia substitui os pesos. O peso base "
                                + "entra no peso total de cada série, para comparar a progressão entre academias.",
                        false,
                        GYM_SCHEMA,
                        arguments -> runner.run("cadastrar_academia", player -> {
                            GymResponse gym = config.saveGym(
                                    player,
                                    DarumaToolArguments.requiredString(arguments, "nome"),
                                    DarumaToolArguments.objects(arguments, "equipamentos").stream()
                                            .map(item -> new EquipmentEntry(
                                                    DarumaToolArguments.requiredString(item, "exercicio"),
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
                        "Planeja qual rotina cai em cada dia. Só os dias citados mudam; um dia sem rotina fica sem "
                                + "treino planejado.",
                        false,
                        PLAN_SCHEMA,
                        arguments -> runner.run("planejar_semana", player -> {
                            WeekPlanResponse plan = config.planWeek(
                                    player,
                                    DarumaToolArguments.objects(arguments, "dias").stream()
                                            .map(TrainingTools::day)
                                            .toList());
                            return new McpNarratedResponse<>(plan, DarumaNarration.weekPlan(plan));
                        })));
    }

    private static DayPlanEntry day(Map<String, Object> item) {
        return new DayPlanEntry(
                DarumaToolArguments.requiredDate(item, "dia"), DarumaToolArguments.string(item, "rotina"));
    }
}
