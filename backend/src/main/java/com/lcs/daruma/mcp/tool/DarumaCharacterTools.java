package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.response.McpCharacterResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.score.response.CharacterResponse;
import com.lcs.daruma.score.service.ScoreService;
import java.util.List;
import org.springframework.stereotype.Component;

/** {@code ver_personagem}: the character and the week, read-only. */
@Component
public class DarumaCharacterTools implements DarumaToolSet {

    private final DarumaToolRunner runner;
    private final ScoreService scoreService;

    public DarumaCharacterTools(DarumaToolRunner runner, ScoreService scoreService) {
        this.runner = runner;
        this.scoreService = scoreService;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(new DarumaTool(
                "ver_personagem",
                DarumaTool.READ,
                "Ver personagem",
                "Mostra o personagem do Daruma: nível, XP, HP, a semana (as sete noites e o progresso N/5) e as noites "
                        + "ainda sem registro com o prazo para registrá-las.",
                true,
                DarumaTool.NO_ARGUMENTS,
                arguments -> runner.run("ver_personagem", player -> {
                    CharacterResponse character = scoreService.character(player, null);
                    return new McpCharacterResponse(character, DarumaNarration.character(character));
                })));
    }
}
