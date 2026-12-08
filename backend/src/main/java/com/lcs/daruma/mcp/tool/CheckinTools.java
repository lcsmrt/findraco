package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.checkin.model.RecordCheckinCommand;
import com.lcs.daruma.checkin.model.SleepQualityScale;
import com.lcs.daruma.checkin.model.StillAnswer;
import com.lcs.daruma.checkin.response.CheckinResponse;
import com.lcs.daruma.checkin.service.CheckinFeedbackService;
import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.training.model.MuscleGroup;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/** {@code registrar_checkin}: how Claude records the morning check-in. */
@Component
public class CheckinTools implements DarumaToolSet {

    private static final String RATING = "{\"type\":\"integer\",\"minimum\":1,\"maximum\":7,\"description\":\"%s\"}";

    private static final String CHECKIN_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"qualidade_sono\":" + RATING.formatted("Qualidade do sono: 1 péssima a 7 muito bem.") + ","
            + "\"estresse\":" + RATING.formatted("Estresse: 1 nenhum a 7 máximo.") + ","
            + "\"fadiga\":" + RATING.formatted("Fadiga: 1 nenhuma a 7 máxima.") + ","
            + "\"dor\":" + RATING.formatted("Dor muscular: 1 nenhuma a 7 máxima.") + ","
            + "\"ainda\":{\"type\":\"array\",\"maxItems\":10,\"description\":\"Respostas a 'ainda com dor em "
            + "<grupo>?': ativa false encerra a dor muscular daquele grupo hoje.\",\"items\":{\"type\":\"object\","
            + "\"properties\":{\"condicao\":{\"type\":\"string\",\"enum\":[\"dor_muscular\"]},"
            + "\"grupo\":{\"type\":\"string\",\"enum\":[" + groups() + "]},"
            + "\"ativa\":{\"type\":\"boolean\"}},\"required\":[\"condicao\",\"grupo\",\"ativa\"],"
            + "\"additionalProperties\":false}},"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"O dia, AAAA-MM-DD; sem ele vale o "
            + "dia de jogo de hoje (até 03:59 ainda é o dia anterior). Só o futuro é recusado.\"},"
            + "\"chave\":{\"type\":\"string\",\"maxLength\":64,\"description\":\"UUID novo para cada pedido do "
            + "usuário; repita o mesmo se for tentar de novo o mesmo pedido.\"}},"
            + "\"required\":[\"qualidade_sono\",\"estresse\",\"fadiga\",\"dor\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final CheckinFeedbackService recordFeedback;

    public CheckinTools(DarumaToolRunner runner, CheckinFeedbackService recordFeedback) {
        this.runner = runner;
        this.recordFeedback = recordFeedback;
    }

    private static String groups() {
        return java.util.Arrays.stream(MuscleGroup.values())
                .map(group -> "\"" + group.name().toLowerCase(Locale.ROOT) + "\"")
                .collect(java.util.stream.Collectors.joining(","));
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(new DarumaTool(
                "registrar_checkin",
                DarumaTool.WRITE,
                "Registrar check-in",
                "Registra o check-in da manhã: qualidade do sono de 1 (péssima) a 7 (muito bem); estresse, "
                        + "fadiga e dor muscular de 1 (nenhum) a 7 (máximo); mais as respostas às perguntas 'ainda com dor em <grupo>?'. O que o "
                        + "usuário relata corrige a Fadiga, o Estresse e a dor muscular; a Energia segue só o sono "
                        + "medido. Um novo check-in do mesmo dia substitui o anterior.",
                false,
                CHECKIN_SCHEMA,
                arguments -> runner.run("registrar_checkin", player -> {
                    CheckinResponse recorded = recordFeedback.recordCheckin(
                            player,
                            new RecordCheckinCommand(
                                    DarumaToolArguments.date(arguments, "dia"),
                                    SleepQualityScale.toStored(
                                            DarumaToolArguments.requiredInteger(arguments, "qualidade_sono", 1, 7)),
                                    DarumaToolArguments.requiredInteger(arguments, "estresse", 1, 7),
                                    DarumaToolArguments.requiredInteger(arguments, "fadiga", 1, 7),
                                    DarumaToolArguments.requiredInteger(arguments, "dor", 1, 7),
                                    answers(arguments),
                                    DarumaToolArguments.key(arguments),
                                    null,
                                    NightSource.MCP));
                    return new McpNarratedResponse<>(recorded, DarumaNarration.checkin(recorded));
                })));
    }

    private static List<StillAnswer> answers(Map<String, Object> arguments) {
        return DarumaToolArguments.objects(arguments, "ainda").stream()
                .map(answer -> new StillAnswer(
                        condition(DarumaToolArguments.requiredString(answer, "condicao")),
                        group(DarumaToolArguments.requiredString(answer, "grupo")),
                        DarumaToolArguments.requiredBoolean(answer, "ativa")))
                .toList();
    }

    private static ConditionCode condition(String text) {
        try {
            return ConditionCode.valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new DarumaMcpExceptions.InvalidArgumentException("condicao", "Condição inválida: use dor_muscular.");
        }
    }

    private static MuscleGroup group(String text) {
        try {
            return MuscleGroup.valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new DarumaMcpExceptions.InvalidArgumentException("grupo", "Grupo muscular inválido: " + text + ".");
        }
    }
}
