package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.response.FociResponse;
import com.lcs.daruma.character.service.FocusService;
import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.night.model.NightSource;
import java.util.List;
import org.springframework.stereotype.Component;

/** {@code focar_habito}: chooses or releases the habit the player focuses on. */
@Component
public class FocusTools implements DarumaToolSet {

    private static final String ADD = "adicionar";
    private static final String REMOVE = "remover";

    private static final String SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"habito\":{\"type\":\"string\",\"enum\":[\"sono\",\"treino\",\"leitura\"],\"description\":\"O hábito "
            + "em foco.\"},"
            + "\"acao\":{\"type\":\"string\",\"enum\":[\"adicionar\",\"remover\"],\"description\":\"Adicionar o hábito "
            + "ao foco (padrão) ou tirá-lo do foco.\"}},"
            + "\"required\":[\"habito\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final FocusService focusService;

    public FocusTools(DarumaToolRunner runner, FocusService focusService) {
        this.runner = runner;
        this.focusService = focusService;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(new DarumaTool(
                "focar_habito",
                DarumaTool.WRITE,
                "Focar hábito",
                "Escolhe o hábito em foco (sono, treino ou leitura) ou o tira do foco. Só aceita um novo foco "
                        + "quando todos os focos atuais estão Estáveis ou mais; escolher um hábito que já está em "
                        + "foco não muda nada. Responde os hábitos em foco.",
                false,
                SCHEMA,
                arguments -> runner.run("focar_habito", player -> {
                    String word = DarumaToolArguments.requiredString(arguments, "habito");
                    Habit habit = Habit.parse(word)
                            .orElseThrow(() -> new DarumaMcpExceptions.InvalidArgumentException(
                                    "habito", "Hábito desconhecido: use sono, treino ou leitura."));
                    String action = DarumaToolArguments.string(arguments, "acao");
                    FociResponse foci;
                    if (action == null || ADD.equals(action.strip())) {
                        foci = focusService.add(player, habit, NightSource.MCP);
                    } else if (REMOVE.equals(action.strip())) {
                        foci = focusService.remove(player, habit, NightSource.MCP);
                    } else {
                        throw new DarumaMcpExceptions.InvalidArgumentException(
                                "acao", "Ação desconhecida: use adicionar ou remover.");
                    }
                    return new McpNarratedResponse<>(foci, DarumaNarration.foci(foci));
                })));
    }
}
