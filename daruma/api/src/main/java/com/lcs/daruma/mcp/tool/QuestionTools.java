package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.response.DailyAnswerResponse;
import com.lcs.daruma.character.service.DailyAnswerService;
import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.night.model.NightSource;
import java.util.List;
import org.springframework.stereotype.Component;

/** {@code responder_pergunta}: closes an open daily question the player says he did not do (or does not remember). */
@Component
public class QuestionTools implements DarumaToolSet {

    private static final String SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"habito\":{\"type\":\"string\",\"enum\":[\"sono\",\"treino\",\"leitura\"],\"description\":\"O hábito "
            + "da pergunta.\"},"
            + "\"dia\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"O dia da pergunta, AAAA-MM-DD (para "
            + "sono, a noite).\"}},"
            + "\"required\":[\"habito\",\"dia\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final DailyAnswerService answerService;

    public QuestionTools(DarumaToolRunner runner, DailyAnswerService answerService) {
        this.runner = runner;
        this.answerService = answerService;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(new DarumaTool(
                "responder_pergunta",
                DarumaTool.WRITE,
                "Responder pergunta",
                "Fecha uma pergunta aberta (veja em ver_personagem) quando o usuário diz que não fez: não lembra da "
                        + "noite, não treinou ou não leu. Não muda nenhuma contagem. Para fazer o registro de verdade "
                        + "use registrar_noite, registrar_treino ou registrar_leitura, que fecham a pergunta sozinhos. "
                        + "Recusa com 409 quando não há pergunta aberta para o hábito e o dia.",
                false,
                SCHEMA,
                arguments -> runner.run("responder_pergunta", player -> {
                    String word = DarumaToolArguments.requiredString(arguments, "habito");
                    Habit habit = Habit.parse(word)
                            .orElseThrow(() -> new DarumaMcpExceptions.InvalidArgumentException(
                                    "habito", "Hábito desconhecido: use sono, treino ou leitura."));
                    DailyAnswerResponse answered = answerService.answer(
                            player, habit, DarumaToolArguments.requiredDate(arguments, "dia"), null, NightSource.MCP);
                    return new McpNarratedResponse<>(answered, DarumaNarration.answered(habit, answered));
                })));
    }
}
