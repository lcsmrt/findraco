package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.RemovalKind;
import com.lcs.daruma.character.response.FolgaUsedResponse;
import com.lcs.daruma.character.response.RemovedResponse;
import com.lcs.daruma.character.service.FolgaService;
import com.lcs.daruma.character.service.RemovalService;
import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import java.util.List;
import org.springframework.stereotype.Component;

/** {@code usar_folga} and {@code remover_registro}: the two ways to change what already counts. */
@Component
public class RecordAdjustmentTools implements DarumaToolSet {

    private static final String FOLGA_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"habito\":{\"type\":\"string\",\"enum\":[\"sono\",\"treino\",\"leitura\"],\"description\":\"O hábito "
            + "cuja meta da semana o dia vai ajudar a cumprir.\"},"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"AAAA-MM-DD, um dia desta semana (ou "
            + "da anterior, até domingo).\"}},"
            + "\"required\":[\"habito\",\"dia\"],\"additionalProperties\":false}";

    private static final String REMOVAL_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"tipo\":{\"type\":\"string\",\"enum\":[\"noite\",\"checkin\",\"treino\",\"leitura\",\"peso\","
            + "\"vo2max\"],\"description\":\"O tipo de registro.\"},"
            + "\"chave\":{\"type\":\"string\",\"minLength\":1,\"maxLength\":64,\"description\":\"A chave do registro: a "
            + "data AAAA-MM-DD para noite, check-in, peso e VO2max; a chave da sessão ou da leitura que a resposta "
            + "do registro trouxe.\"}},"
            + "\"required\":[\"tipo\",\"chave\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final FolgaService folgaService;
    private final RemovalService removalService;

    public RecordAdjustmentTools(DarumaToolRunner runner, FolgaService folgaService, RemovalService removalService) {
        this.runner = runner;
        this.folgaService = folgaService;
        this.removalService = removalService;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "usar_folga",
                        DarumaTool.WRITE,
                        "Usar folga",
                        "Gasta uma folga de um hábito (sono, treino ou leitura) em um dia desta semana, ou da "
                                + "anterior até domingo: o dia passa a contar só para a meta daquele hábito. Recusa "
                                + "sem folga disponível, fora da janela ou em um dia que já conta.",
                        false,
                        FOLGA_SCHEMA,
                        arguments -> runner.run("usar_folga", player -> {
                            String word = DarumaToolArguments.requiredString(arguments, "habito");
                            Habit habit = Habit.parse(word)
                                    .orElseThrow(() -> new DarumaMcpExceptions.InvalidArgumentException(
                                            "habito", "Hábito desconhecido: use sono, treino ou leitura."));
                            FolgaUsedResponse used =
                                    folgaService.use(player, habit, DarumaToolArguments.requiredDate(arguments, "dia"));
                            return new McpNarratedResponse<>(used, DarumaNarration.folga(used));
                        })),
                new DarumaTool(
                        "remover_registro",
                        DarumaTool.WRITE,
                        "Remover registro",
                        "Tira um registro das contas (noite, check-in, treino, leitura, peso ou VO2max) pela chave. "
                                + "Nada é apagado: registrar de novo com a mesma chave devolve o registro.",
                        false,
                        REMOVAL_SCHEMA,
                        arguments -> runner.run("remover_registro", player -> {
                            String word = DarumaToolArguments.requiredString(arguments, "tipo");
                            RemovalKind kind = RemovalKind.parse(word)
                                    .orElseThrow(() -> new DarumaMcpExceptions.InvalidArgumentException(
                                            "tipo",
                                            "Tipo desconhecido: use noite, checkin, treino, leitura, peso ou "
                                                    + "vo2max."));
                            RemovedResponse removed = removalService.remove(
                                    player, kind, DarumaToolArguments.requiredString(arguments, "chave"));
                            return new McpNarratedResponse<>(removed, DarumaNarration.removal(removed));
                        })));
    }
}
