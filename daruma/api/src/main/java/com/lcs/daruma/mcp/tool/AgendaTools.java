package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.agenda.model.EventRef;
import com.lcs.daruma.agenda.model.MoveCommand;
import com.lcs.daruma.agenda.model.ScheduleCommand;
import com.lcs.daruma.agenda.response.AgendaChangeResponse;
import com.lcs.daruma.agenda.response.HabitTimeResponse;
import com.lcs.daruma.agenda.response.MovedResponse;
import com.lcs.daruma.agenda.service.AgendaMoveService;
import com.lcs.daruma.agenda.service.AgendaService;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * The agenda tools: {@code agendar} (a weekly series or one activity), {@code editar_evento} and {@code
 * remover_evento} (one occurrence, or a series from a date), {@code mover_habito} (a planned habit to another day of
 * the week), {@code horario_habito} (where a habit's block sits) and {@code horario_sono} and {@code remover_sono}
 * (the sleep block).
 */
@Component
public class AgendaTools implements DarumaToolSet {

    private static final Map<String, DayOfWeek> WEEKDAYS = Map.of(
            "dom", DayOfWeek.SUNDAY,
            "seg", DayOfWeek.MONDAY,
            "ter", DayOfWeek.TUESDAY,
            "qua", DayOfWeek.WEDNESDAY,
            "qui", DayOfWeek.THURSDAY,
            "sex", DayOfWeek.FRIDAY,
            "sab", DayOfWeek.SATURDAY,
            "sáb", DayOfWeek.SATURDAY);

    private static final String TIME = "\"type\":\"string\",\"pattern\":\"^([01][0-9]|2[0-3]):[0-5][0-9]$\"";
    private static final String DATE = "\"type\":\"string\",\"format\":\"date\"";

    private static final String KEY =
            "\"chave\":{\"type\":\"string\",\"maxLength\":64,\"description\":\"UUID novo para cada "
                    + "pedido do usuário; repita o mesmo se for tentar de novo o mesmo pedido, assim nada é agendado em "
                    + "dobro.\"}";

    private static final String REF = "\"evento\":{\"type\":\"integer\",\"description\":\"O id do bloco guardado "
            + "(eventId do ver_semana): uma atividade avulsa ou uma ocorrência já alterada.\"},"
            + "\"serie\":{\"type\":\"integer\",\"description\":\"O id da série (seriesId do ver_semana), quando o "
            + "bloco é uma ocorrência dela ainda sem alteração; vale com 'dia'.\"},"
            + "\"dia\":{" + DATE + ",\"description\":\"O dia da ocorrência da série, AAAA-MM-DD.\"},";

    private static final String SCHEDULE_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"nome\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":60,\"description\":\"O nome da "
            + "atividade (\\\"Trabalho\\\", \\\"Dentista\\\").\"},"
            + "\"tipo\":{\"type\":\"string\",\"enum\":[\"Trabalho\",\"Compromisso\",\"Estudo\",\"Lazer\"],"
            + "\"description\":\"O tipo da atividade.\"},"
            + "\"inicio\":{" + TIME + ",\"description\":\"O horário de início, HH:mm, de 15 em 15 minutos.\"},"
            + "\"duracao_min\":{\"type\":\"integer\",\"minimum\":5,\"maximum\":960,\"description\":\"A duração em "
            + "minutos.\"},"
            + "\"dias_semana\":{\"type\":\"array\",\"minItems\":1,\"maxItems\":7,\"items\":{\"type\":\"string\","
            + "\"enum\":[\"dom\",\"seg\",\"ter\",\"qua\",\"qui\",\"sex\",\"sab\"]},\"description\":\"Os dias da "
            + "semana em que se repete, toda semana. Use este ou 'dia'.\"},"
            + "\"a_partir_de\":{" + DATE + ",\"description\":\"Quando a série começa (com 'dias_semana'); sem ele "
            + "vale hoje.\"},"
            + "\"dia\":{" + DATE + ",\"description\":\"A data de uma atividade avulsa, AAAA-MM-DD. Use este ou "
            + "'dias_semana'.\"},"
            + KEY + "},"
            + "\"required\":[\"nome\",\"tipo\",\"inicio\",\"duracao_min\"],\"additionalProperties\":false}";

    private static final String EDIT_SCHEMA = "{\"type\":\"object\",\"properties\":{" + REF
            + "\"novo_inicio\":{" + TIME + ",\"description\":\"O novo horário de início, HH:mm, de 15 em 15 "
            + "minutos.\"},"
            + "\"nova_duracao\":{\"type\":\"integer\",\"minimum\":5,\"maximum\":960,\"description\":\"A nova "
            + "duração em minutos.\"},"
            + "\"cancelar\":{\"type\":\"boolean\",\"description\":\"true para cancelar a ocorrência.\"},"
            + "\"a_partir_de\":{" + DATE + ",\"description\":\"Muda a série inteira a partir desta data (com "
            + "'serie'); as ocorrências anteriores ficam como estavam. Sem ele muda só a ocorrência.\"}},"
            + "\"additionalProperties\":false}";

    private static final String REMOVE_SCHEMA = "{\"type\":\"object\",\"properties\":{" + REF
            + "\"a_partir_de\":{" + DATE + ",\"description\":\"Encerra a série a partir desta data (com 'serie'): "
            + "as ocorrências anteriores ficam. Sem ele remove só a ocorrência.\"}},"
            + "\"additionalProperties\":false}";

    private static final String READING_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"habito\":{\"type\":\"string\",\"enum\":[\"leitura\"],\"description\":\"O hábito a agendar: só a "
            + "leitura (o treino se planeja com planejar_semana).\"},"
            + "\"dias_semana\":{\"type\":\"array\",\"minItems\":1,\"maxItems\":7,\"items\":{\"type\":\"string\","
            + "\"enum\":[\"dom\",\"seg\",\"ter\",\"qua\",\"qui\",\"sex\",\"sab\"]},\"description\":\"Os dias da "
            + "semana em que a leitura se repete. Use este ou 'dia'.\"},"
            + "\"a_partir_de\":{" + DATE + ",\"description\":\"Quando a série começa; sem ele vale hoje.\"},"
            + "\"dia\":{" + DATE + ",\"description\":\"A data de uma leitura só, AAAA-MM-DD.\"},"
            + "\"inicio\":{" + TIME + ",\"description\":\"O horário, HH:mm, de 15 em 15 minutos; sem ele vale o "
            + "horário do hábito (horario_habito) ou fica sem horário.\"},"
            + "\"duracao_min\":{\"type\":\"integer\",\"minimum\":5,\"maximum\":960,\"description\":\"A duração em "
            + "minutos; sem ela vale a do hábito ou 30 min.\"},"
            + KEY + "},"
            + "\"required\":[\"habito\"],\"additionalProperties\":false}";

    private static final String MOVE_SCHEMA = "{\"type\":\"object\",\"properties\":{" + REF
            + "\"para\":{" + DATE + ",\"description\":\"O dia para onde o bloco vai, de hoje até o sábado desta "
            + "semana.\"},"
            + "\"versao\":{\"type\":\"integer\",\"description\":\"A versão do bloco que você leu no ver_semana; uma "
            + "versão antiga recusa o movimento.\"}},"
            + "\"required\":[\"para\"],\"additionalProperties\":false}";

    private static final String HABIT_TIME_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"habito\":{\"type\":\"string\",\"enum\":[\"treino\",\"leitura\"],\"description\":\"O hábito.\"},"
            + "\"inicio\":{" + TIME + ",\"description\":\"O horário do bloco, HH:mm, de 15 em 15 minutos.\"},"
            + "\"duracao_min\":{\"type\":\"integer\",\"minimum\":5,\"maximum\":960,\"description\":\"A duração do "
            + "bloco em minutos; sem ela vale a média dos últimos treinos (treino) ou 30 min (leitura).\"}},"
            + "\"required\":[\"habito\",\"inicio\"],\"additionalProperties\":false}";

    private static final String SLEEP_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"dormir\":{" + TIME + ",\"description\":\"A hora de dormir, HH:mm, de 15 em 15 minutos; antes do "
            + "meio-dia vale depois da meia-noite (01:00 é de madrugada).\"},"
            + "\"duracao_min\":{\"type\":\"integer\",\"minimum\":5,\"maximum\":960,\"description\":\"Quanto dura "
            + "o sono, em minutos.\"},"
            + "\"dias_semana\":{\"type\":\"array\",\"minItems\":1,\"maxItems\":7,\"items\":{\"type\":\"string\","
            + "\"enum\":[\"dom\",\"seg\",\"ter\",\"qua\",\"qui\",\"sex\",\"sab\"]},\"description\":\"Os dias da "
            + "semana em que a noite começa, toda semana. Use este ou 'dia'.\"},"
            + "\"a_partir_de\":{" + DATE + ",\"description\":\"Quando a série começa (com 'dias_semana'); sem ele "
            + "vale hoje.\"},"
            + "\"dia\":{" + DATE + ",\"description\":\"A noite de uma vez só: o dia em que ela começa, "
            + "AAAA-MM-DD. Use este ou 'dias_semana'.\"}},"
            + "\"required\":[\"dormir\",\"duracao_min\"],\"additionalProperties\":false}";

    private static final String REMOVE_SLEEP_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"dia\":{" + DATE + ",\"description\":\"A noite a tirar: o dia em que ela começa, AAAA-MM-DD.\"}},"
            + "\"required\":[\"dia\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final AgendaService agenda;
    private final AgendaMoveService moves;

    public AgendaTools(DarumaToolRunner runner, AgendaService agenda, AgendaMoveService moves) {
        this.runner = runner;
        this.agenda = agenda;
        this.moves = moves;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "agendar",
                        DarumaTool.WRITE,
                        "Agendar atividade",
                        "Põe uma atividade na agenda: com 'dias_semana' é uma série que se repete toda semana (o "
                                + "trabalho de seg a sex), com 'dia' é uma atividade só naquela data. Tem nome, tipo "
                                + "(Trabalho, Compromisso, Estudo ou Lazer), início em passos de 15 minutos e duração "
                                + "de 5 a 960 minutos.",
                        false,
                        SCHEDULE_SCHEMA,
                        arguments -> runner.run("agendar", player -> {
                            AgendaChangeResponse change = agenda.schedule(
                                    player,
                                    new ScheduleCommand(
                                            DarumaToolArguments.requiredString(arguments, "nome"),
                                            DarumaToolArguments.requiredString(arguments, "tipo"),
                                            DarumaToolArguments.requiredTime(arguments, "inicio"),
                                            DarumaToolArguments.requiredInteger(
                                                    arguments, "duracao_min", Integer.MIN_VALUE, Integer.MAX_VALUE),
                                            weekdays(arguments),
                                            DarumaToolArguments.date(arguments, "dia"),
                                            DarumaToolArguments.date(arguments, "a_partir_de"),
                                            DarumaToolArguments.key(arguments)));
                            return new McpNarratedResponse<>(change, DarumaNarration.agendaChange(change));
                        })),
                new DarumaTool(
                        "agendar_habito",
                        DarumaTool.WRITE,
                        "Agendar leitura",
                        "Agenda a leitura na agenda: com 'dias_semana' é uma série semanal, com 'dia' é uma "
                                + "leitura só naquela data. A leitura só aparece nos dias em que está agendada. "
                                + "Sem 'inicio' o bloco fica no horário do hábito (horario_habito). Editar, remover "
                                + "e mover funcionam como em qualquer bloco.",
                        false,
                        READING_SCHEMA,
                        arguments -> runner.run("agendar_habito", player -> {
                            String word = DarumaToolArguments.requiredString(arguments, "habito");
                            if (!"leitura".equals(word.toLowerCase(Locale.ROOT))) {
                                throw new DarumaMcpExceptions.InvalidArgumentException(
                                        "habito",
                                        "Só a leitura se agenda aqui: o treino se planeja com planejar_semana.");
                            }
                            AgendaChangeResponse change = agenda.scheduleReading(
                                    player,
                                    weekdays(arguments),
                                    DarumaToolArguments.date(arguments, "dia"),
                                    DarumaToolArguments.date(arguments, "a_partir_de"),
                                    DarumaToolArguments.time(arguments, "inicio"),
                                    DarumaToolArguments.integer(
                                            arguments, "duracao_min", Integer.MIN_VALUE, Integer.MAX_VALUE),
                                    DarumaToolArguments.key(arguments));
                            return new McpNarratedResponse<>(change, DarumaNarration.agendaChange(change));
                        })),
                new DarumaTool(
                        "editar_evento",
                        DarumaTool.WRITE,
                        "Editar evento",
                        "Muda uma atividade da agenda, ou um bloco de hábito (treino, leitura), de um dia só: o "
                                + "horário, a duração ou cancelar a ocorrência; o resto da série segue. Com "
                                + "'a_partir_de' muda a série inteira daquela data em diante e as ocorrências "
                                + "anteriores ficam como estavam. O bloco vem do ver_semana (eventId, ou seriesId "
                                + "com o dia).",
                        false,
                        EDIT_SCHEMA,
                        arguments -> runner.run("editar_evento", player -> {
                            EventRef ref = ref(arguments);
                            LocalDate from = DarumaToolArguments.date(arguments, "a_partir_de");
                            LocalTime start = DarumaToolArguments.time(arguments, "novo_inicio");
                            Integer duration = DarumaToolArguments.integer(
                                    arguments, "nova_duracao", Integer.MIN_VALUE, Integer.MAX_VALUE);
                            boolean cancel = DarumaToolArguments.booleanOrFalse(arguments, "cancelar");
                            AgendaChangeResponse change;
                            if (from != null && cancel) {
                                change = agenda.remove(player, ref, from);
                            } else if (from != null) {
                                change = agenda.editSeriesFrom(player, series(ref), from, start, duration);
                            } else {
                                change = agenda.editOccurrence(player, ref, start, duration, cancel);
                            }
                            return new McpNarratedResponse<>(change, DarumaNarration.agendaChange(change));
                        })),
                new DarumaTool(
                        "remover_evento",
                        DarumaTool.WRITE,
                        "Remover evento",
                        "Tira uma atividade da agenda: uma avulsa some, uma ocorrência de série é cancelada só "
                                + "naquele dia, e com 'a_partir_de' a série acaba naquela data (as ocorrências "
                                + "anteriores ficam). O bloco vem do ver_semana (eventId, ou seriesId com o dia). "
                                + "O sono não se remove por aqui: use remover_sono.",
                        false,
                        REMOVE_SCHEMA,
                        arguments -> runner.run("remover_evento", player -> {
                            AgendaChangeResponse change = agenda.remove(
                                    player, ref(arguments), DarumaToolArguments.date(arguments, "a_partir_de"));
                            return new McpNarratedResponse<>(change, DarumaNarration.agendaChange(change));
                        })),
                new DarumaTool(
                        "horario_sono",
                        DarumaTool.WRITE,
                        "Horário do sono",
                        "Muda o sono planejado: sem isso ele vem da hora de acordar do dia seguinte menos 7 horas. "
                                + "Com 'dias_semana' vale toda semana a partir de 'a_partir_de' (hoje, se faltar); "
                                + "com 'dia' muda só aquela noite, a que começa naquele dia. O sono é um bloco da "
                                + "agenda e nunca se move; registrar uma noite não o altera.",
                        false,
                        SLEEP_SCHEMA,
                        arguments -> runner.run("horario_sono", player -> {
                            AgendaChangeResponse change = agenda.setSleep(
                                    player,
                                    weekdays(arguments),
                                    DarumaToolArguments.date(arguments, "dia"),
                                    DarumaToolArguments.date(arguments, "a_partir_de"),
                                    DarumaToolArguments.requiredTime(arguments, "dormir"),
                                    DarumaToolArguments.requiredInteger(
                                            arguments, "duracao_min", Integer.MIN_VALUE, Integer.MAX_VALUE));
                            return new McpNarratedResponse<>(change, DarumaNarration.agendaChange(change));
                        })),
                new DarumaTool(
                        "remover_sono",
                        DarumaTool.WRITE,
                        "Remover sono",
                        "Tira o sono de uma noite só, a que começa no 'dia'; as outras noites seguem como estão. A "
                                + "série do sono não se remove: para mudá-la use horario_sono.",
                        false,
                        REMOVE_SLEEP_SCHEMA,
                        arguments -> runner.run("remover_sono", player -> {
                            AgendaChangeResponse change =
                                    agenda.removeSleep(player, DarumaToolArguments.requiredDate(arguments, "dia"));
                            return new McpNarratedResponse<>(change, DarumaNarration.agendaChange(change));
                        })),
                new DarumaTool(
                        "mover_habito",
                        DarumaTool.WRITE,
                        "Mover hábito",
                        "Move um treino planejado ou uma leitura agendada, ainda não feitos, para outro dia desta "
                                + "semana (de hoje até o sábado), no mesmo horário; as mesmas recusas do app valem. "
                                + "Mover para um dia que já tem treino mantém os dois, e a meta da semana e as folgas "
                                + "não mudam. O bloco vem do ver_semana (eventId, ou seriesId com o dia).",
                        false,
                        MOVE_SCHEMA,
                        arguments -> runner.run("mover_habito", player -> {
                            EventRef ref = ref(arguments);
                            MovedResponse moved = moves.move(
                                    player,
                                    new MoveCommand(
                                            ref.eventId(),
                                            ref.seriesId(),
                                            ref.day(),
                                            id(arguments, "versao"),
                                            DarumaToolArguments.requiredDate(arguments, "para")));
                            return new McpNarratedResponse<>(moved, DarumaNarration.moved(moved));
                        })),
                new DarumaTool(
                        "horario_habito",
                        DarumaTool.WRITE,
                        "Horário do hábito",
                        "Define onde o bloco do treino ou da leitura fica na agenda em todo dia em que o hábito "
                                + "está planejado, e opcionalmente quanto dura. Para mudar um dia só, use "
                                + "editar_evento.",
                        false,
                        HABIT_TIME_SCHEMA,
                        arguments -> runner.run("horario_habito", player -> {
                            String word = DarumaToolArguments.requiredString(arguments, "habito");
                            Habit habit = Habit.parse(word)
                                    .orElseThrow(() -> new DarumaMcpExceptions.InvalidArgumentException(
                                            "habito", "Hábito desconhecido: use treino ou leitura."));
                            HabitTimeResponse time = agenda.setHabitTime(
                                    player,
                                    habit,
                                    DarumaToolArguments.requiredTime(arguments, "inicio"),
                                    DarumaToolArguments.integer(
                                            arguments, "duracao_min", Integer.MIN_VALUE, Integer.MAX_VALUE));
                            return new McpNarratedResponse<>(time, DarumaNarration.habitTime(time));
                        })));
    }

    private static Set<DayOfWeek> weekdays(Map<String, Object> arguments) {
        Object value = arguments.get("dias_semana");
        Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        if (value == null) {
            return days;
        }
        if (value instanceof List<?> words) {
            for (Object word : words) {
                DayOfWeek day =
                        word instanceof String text ? WEEKDAYS.get(text.strip().toLowerCase(Locale.ROOT)) : null;
                if (day == null) {
                    throw invalidWeekdays();
                }
                days.add(day);
            }
            return days;
        }
        throw invalidWeekdays();
    }

    private static DarumaMcpExceptions.InvalidArgumentException invalidWeekdays() {
        return new DarumaMcpExceptions.InvalidArgumentException(
                "dias_semana", "'dias_semana' deve ser uma lista de dom, seg, ter, qua, qui, sex ou sab.");
    }

    /** The block the call names: the stored event, or the series with its day. */
    private static EventRef ref(Map<String, Object> arguments) {
        Long event = id(arguments, "evento");
        Long series = id(arguments, "serie");
        if (event == null && series == null) {
            throw new DarumaMcpExceptions.InvalidArgumentException(
                    "evento", "Informe 'evento' (o id do bloco) ou 'serie' com 'dia'.");
        }
        return new EventRef(event, series, DarumaToolArguments.date(arguments, "dia"));
    }

    private static long series(EventRef ref) {
        if (ref.seriesId() == null) {
            throw new DarumaMcpExceptions.InvalidArgumentException(
                    "serie", "Com 'a_partir_de' informe 'serie', o id da série.");
        }
        return ref.seriesId();
    }

    private static @Nullable Long id(Map<String, Object> arguments, String name) {
        return arguments.get(name) == null ? null : DarumaToolArguments.requiredId(arguments, name);
    }
}
