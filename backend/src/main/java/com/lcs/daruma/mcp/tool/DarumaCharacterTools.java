package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.character.response.HomeResponse;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import java.util.List;
import org.springframework.stereotype.Component;

/** {@code ver_personagem}: Início in the structured form the screen reads, plus a narration, read-only. */
@Component
public class DarumaCharacterTools implements DarumaToolSet {

    private final DarumaToolRunner runner;
    private final CharacterService characterService;

    public DarumaCharacterTools(DarumaToolRunner runner, CharacterService characterService) {
        this.runner = runner;
        this.characterService = characterService;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(new DarumaTool(
                "ver_personagem",
                DarumaTool.READ,
                "Ver personagem",
                "Mostra o personagem do Daruma hoje: o companheiro e seu humor, Energia e Saúde, Fadiga e Estresse "
                        + "quando aparecem, as condições ativas com o jeito de sair delas, as perguntas do dia e o "
                        + "progresso de cada hábito na semana.",
                true,
                DarumaTool.NO_ARGUMENTS,
                arguments -> runner.run("ver_personagem", player -> {
                    HomeResponse home = characterService.home(player, null);
                    return new McpNarratedResponse<>(home, DarumaNarration.home(home));
                })));
    }
}
