package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import com.lcs.daruma.sleep.service.SleepFeedbackService;
import java.util.List;
import org.springframework.stereotype.Component;

/** {@code registrar_noite}: how Claude records a night with the times and how the player woke. */
@Component
public class SleepTools implements DarumaToolSet {

    private static final String TIME_PATTERN = "^([01][0-9]|2[0-3]):[0-5][0-9]$";

    private static final String RECORD_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"dormiu\":{\"type\":\"string\",\"pattern\":\"" + TIME_PATTERN
            + "\",\"description\":\"A hora em que dormiu, HH:mm.\"},"
            + "\"acordou\":{\"type\":\"string\",\"pattern\":\"" + TIME_PATTERN
            + "\",\"description\":\"A hora em que acordou, HH:mm.\"},"
            + "\"como_acordou\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":5,\"description\":\"Como acordou, de 1 "
            + "(muito mal) a 5 (muito bem). Não muda a pontuação.\"},"
            + "\"noite\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"A noite, AAAA-MM-DD (o dia em que "
            + "ela começa; dormir antes do meio-dia conta para a noite do dia anterior). Sem ela vale a noite mais "
            + "recente já terminada.\"},"
            + "\"chave\":{\"type\":\"string\",\"maxLength\":64,\"description\":\"UUID novo para cada pedido do "
            + "usuário; repita o mesmo se for tentar de novo o mesmo pedido, assim nada é registrado em dobro.\"}},"
            + "\"required\":[\"dormiu\",\"acordou\",\"como_acordou\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final SleepFeedbackService recordFeedback;

    public SleepTools(DarumaToolRunner runner, SleepFeedbackService recordFeedback) {
        this.runner = runner;
        this.recordFeedback = recordFeedback;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(new DarumaTool(
                "registrar_noite",
                DarumaTool.WRITE,
                "Registrar noite",
                "Registra uma noite de sono pelos horários: quando dormiu, quando acordou e como acordou (1 a 5). "
                        + "Responde a duração, os pontos (duração, horário, regularidade), se a noite foi boa, o "
                        + "desvio do despertar em relação à meta do dia e a Energia antes e depois. Sem a data vale a noite mais recente já "
                        + "terminada. Qualquer noite passada pode ser registrada ou corrigida a qualquer tempo; só o "
                        + "futuro é recusado. Mande em 'chave' um UUID novo para cada pedido do usuário e reaproveite "
                        + "o mesmo se repetir a chamada.",
                false,
                RECORD_SCHEMA,
                arguments -> runner.run("registrar_noite", player -> {
                    SleepRecordedResponse recorded = recordFeedback.recordNight(
                            player,
                            new RecordSleepCommand(
                                    DarumaToolArguments.date(arguments, "noite"),
                                    DarumaToolArguments.requiredTime(arguments, "dormiu"),
                                    DarumaToolArguments.requiredTime(arguments, "acordou"),
                                    DarumaToolArguments.requiredInteger(arguments, "como_acordou", 1, 5),
                                    DarumaToolArguments.key(arguments),
                                    null,
                                    NightSource.MCP));
                    return new McpNarratedResponse<>(recorded, DarumaNarration.sleep(recorded));
                })));
    }
}
