package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.profile.model.Animal;
import com.lcs.daruma.profile.model.Sex;
import com.lcs.daruma.profile.model.TargetsCommand;
import com.lcs.daruma.profile.model.Vo2Source;
import com.lcs.daruma.profile.response.ProfileResponse;
import com.lcs.daruma.profile.response.TargetsResponse;
import com.lcs.daruma.profile.response.Vo2maxResponse;
import com.lcs.daruma.profile.response.WeightResponse;
import com.lcs.daruma.profile.service.MeasurementService;
import com.lcs.daruma.profile.service.ProfileService;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/** The profile, the targets and the measurements: how Claude tells the game who the player is and how they are. */
@Component
public class ProfileTools implements DarumaToolSet {

    private static final Map<String, DayOfWeek> WEEKDAYS = Map.of(
            "seg", DayOfWeek.MONDAY,
            "ter", DayOfWeek.TUESDAY,
            "qua", DayOfWeek.WEDNESDAY,
            "qui", DayOfWeek.THURSDAY,
            "sex", DayOfWeek.FRIDAY,
            "sab", DayOfWeek.SATURDAY,
            "dom", DayOfWeek.SUNDAY);

    private static final String TIME_PATTERN = "^([01][0-9]|2[0-3]):[0-5][0-9]$";

    private static final String PROFILE_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"nascimento\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"Data de nascimento, "
            + "AAAA-MM-DD.\"},"
            + "\"sexo\":{\"type\":\"string\",\"enum\":[\"M\",\"F\"],\"description\":\"Sexo usado nas tabelas de "
            + "referência de força e de VO2max.\"},"
            + "\"animal\":{\"type\":\"string\",\"enum\":[\"gato\",\"cachorro\"],\"description\":\"O companheiro.\"}},"
            + "\"additionalProperties\":false}";

    private static final String TARGETS_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"treinos_semana\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":7,\"description\":\"Meta de treinos "
            + "por semana.\"},"
            + "\"dias_leitura_semana\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":7,\"description\":\"Meta de "
            + "dias de leitura por semana.\"},"
            + "\"despertar\":{\"type\":\"object\",\"description\":\"Horário de acordar por dia da semana, HH:mm; "
            + "null apaga o horário do dia. Só os dias citados mudam.\",\"properties\":{"
            + weekday("seg") + "," + weekday("ter") + "," + weekday("qua") + "," + weekday("qui") + ","
            + weekday("sex") + "," + weekday("sab") + "," + weekday("dom") + "},\"additionalProperties\":false},"
            + "\"a_partir_de\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"Dia em que as metas passam "
            + "a valer, AAAA-MM-DD; sem ele vale a segunda-feira desta semana. Semanas passadas não mudam.\"}},"
            + "\"additionalProperties\":false}";

    private static final String WEIGHT_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"kg\":{\"type\":\"number\",\"minimum\":30,\"maximum\":300,\"description\":\"Peso corporal em kg.\"},"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"AAAA-MM-DD; sem ele vale hoje.\"}},"
            + "\"required\":[\"kg\"],\"additionalProperties\":false}";

    private static final String VO2MAX_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"fonte\":{\"type\":\"string\",\"enum\":[\"laboratorio\",\"relogio\",\"cooper\"],\"description\":\"De "
            + "onde veio a medida.\"},"
            + "\"valor\":{\"type\":\"number\",\"description\":\"VO2max em ml/kg/min (laboratório ou relógio).\"},"
            + "\"distancia_m\":{\"type\":\"integer\",\"minimum\":500,\"maximum\":5000,\"description\":\"Distância do "
            + "teste de Cooper de 12 minutos, em metros; o sistema converte em VO2max.\"},"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"AAAA-MM-DD; sem ele vale hoje.\"}},"
            + "\"required\":[\"fonte\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final ProfileService profiles;
    private final MeasurementService measurements;
    private final Clock clock;

    public ProfileTools(
            DarumaToolRunner runner, ProfileService profiles, MeasurementService measurements, Clock clock) {
        this.runner = runner;
        this.profiles = profiles;
        this.measurements = measurements;
        this.clock = clock;
    }

    private static String weekday(String name) {
        return "\"" + name + "\":{\"type\":[\"string\",\"null\"],\"pattern\":\"" + TIME_PATTERN + "\"}";
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "configurar_perfil",
                        DarumaTool.WRITE,
                        "Configurar perfil",
                        "Guarda a data de nascimento, o sexo e o companheiro (gato ou cachorro). Só o que for citado "
                                + "muda. Sem nascimento e sexo a Ficha mostra a força sem nível.",
                        false,
                        PROFILE_SCHEMA,
                        arguments -> runner.run("configurar_perfil", player -> {
                            ProfileResponse profile = profiles.configure(
                                    player,
                                    DarumaToolArguments.date(arguments, "nascimento"),
                                    sex(arguments),
                                    animal(arguments),
                                    null,
                                    clock.instant());
                            return new McpNarratedResponse<>(profile, DarumaNarration.profile(profile));
                        })),
                new DarumaTool(
                        "configurar_metas",
                        DarumaTool.WRITE,
                        "Configurar metas",
                        "Define as metas semanais de treino e de leitura e o horário de acordar por dia da semana. "
                                + "Só o que for citado muda; a mudança vale a partir de 'a_partir_de' (padrão: a "
                                + "segunda-feira desta semana) e nunca reescreve semanas passadas.",
                        false,
                        TARGETS_SCHEMA,
                        arguments -> runner.run("configurar_metas", player -> {
                            TargetsResponse targets = profiles.setTargets(
                                    player,
                                    new TargetsCommand(
                                            DarumaToolArguments.date(arguments, "a_partir_de"),
                                            DarumaToolArguments.integer(arguments, "treinos_semana", 1, 7),
                                            DarumaToolArguments.integer(arguments, "dias_leitura_semana", 1, 7),
                                            wake(arguments)),
                                    null,
                                    clock.instant());
                            return new McpNarratedResponse<>(targets, DarumaNarration.targets(targets));
                        })),
                new DarumaTool(
                        "registrar_peso",
                        DarumaTool.WRITE,
                        "Registrar peso",
                        "Registra o peso corporal do dia. Um novo registro do mesmo dia substitui o anterior.",
                        false,
                        WEIGHT_SCHEMA,
                        arguments -> runner.run("registrar_peso", player -> {
                            WeightResponse weight = measurements.recordWeight(
                                    player,
                                    DarumaToolArguments.date(arguments, "dia"),
                                    DarumaToolArguments.requiredDecimal(arguments, "kg"),
                                    null,
                                    NightSource.MCP,
                                    clock.instant());
                            return new McpNarratedResponse<>(weight, DarumaNarration.weight(weight));
                        })),
                new DarumaTool(
                        "registrar_vo2max",
                        DarumaTool.WRITE,
                        "Registrar VO2max",
                        "Registra uma medida de VO2max. Do laboratório ou do relógio, mande 'valor'; do teste de "
                                + "Cooper de 12 minutos, mande 'distancia_m' e o sistema converte.",
                        false,
                        VO2MAX_SCHEMA,
                        arguments -> runner.run("registrar_vo2max", player -> {
                            Vo2maxResponse vo2max = measurements.recordVo2max(
                                    player,
                                    DarumaToolArguments.date(arguments, "dia"),
                                    source(arguments),
                                    DarumaToolArguments.decimal(arguments, "valor"),
                                    DarumaToolArguments.integer(arguments, "distancia_m", 500, 5000),
                                    null,
                                    NightSource.MCP,
                                    clock.instant());
                            return new McpNarratedResponse<>(vo2max, DarumaNarration.vo2max(vo2max));
                        })));
    }

    private static Sex sex(Map<String, Object> arguments) {
        String text = DarumaToolArguments.string(arguments, "sexo");
        if (text == null) {
            return null;
        }
        try {
            return Sex.valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new DarumaMcpExceptions.InvalidArgumentException("sexo", "Sexo inválido: use M ou F.");
        }
    }

    private static Animal animal(Map<String, Object> arguments) {
        String text = DarumaToolArguments.string(arguments, "animal");
        if (text == null) {
            return null;
        }
        return Animal.parse(text)
                .orElseThrow(() -> new DarumaMcpExceptions.InvalidArgumentException(
                        "animal", "Animal inválido: use gato ou cachorro."));
    }

    private static Vo2Source source(Map<String, Object> arguments) {
        String text = DarumaToolArguments.requiredString(arguments, "fonte");
        return Vo2Source.parse(text)
                .orElseThrow(() -> new DarumaMcpExceptions.InvalidArgumentException(
                        "fonte", "Fonte inválida: use laboratorio, relogio ou cooper."));
    }

    /** The wake times named, a null time clearing its weekday. */
    private static Map<DayOfWeek, LocalTime> wake(Map<String, Object> arguments) {
        Map<DayOfWeek, LocalTime> wake = new EnumMap<>(DayOfWeek.class);
        Object value = arguments.get("despertar");
        if (value == null) {
            return wake;
        }
        if (!(value instanceof Map<?, ?> days)) {
            throw new DarumaMcpExceptions.InvalidArgumentException("despertar", "Use um objeto com seg a dom.");
        }
        for (Map.Entry<?, ?> day : days.entrySet()) {
            DayOfWeek weekday = WEEKDAYS.get(String.valueOf(day.getKey()));
            if (weekday == null) {
                throw new DarumaMcpExceptions.InvalidArgumentException(
                        "despertar", "Dia inválido: use seg, ter, qua, qui, sex, sab ou dom.");
            }
            wake.put(weekday, day.getValue() == null ? null : time(day.getValue()));
        }
        return wake;
    }

    private static LocalTime time(Object value) {
        if (value instanceof String text) {
            try {
                return LocalTime.parse(text.strip());
            } catch (java.time.format.DateTimeParseException exception) {
                // falls through to the message below
            }
        }
        throw new DarumaMcpExceptions.InvalidArgumentException("despertar", "Horário inválido: use HH:mm.");
    }
}
