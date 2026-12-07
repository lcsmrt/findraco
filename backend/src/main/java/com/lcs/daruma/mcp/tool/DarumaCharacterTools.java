package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.character.response.HomeResponse;
import com.lcs.daruma.character.response.SheetResponse;
import com.lcs.daruma.character.response.WeekResponse;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import java.util.List;
import org.springframework.stereotype.Component;

/** The read tools of the character: {@code ver_personagem}, {@code ver_ficha} and {@code ver_semana}, each with a narration. */
@Component
public class DarumaCharacterTools implements DarumaToolSet {

    private static final String WEEK_SCHEMA = "{\"type\":\"object\",\"properties\":{\"semana\":{\"type\":\"string\","
            + "\"format\":\"date\",\"description\":\"Qualquer dia da semana desejada, AAAA-MM-DD. Sem ele vale a "
            + "semana de hoje.\"}},\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final CharacterService characterService;

    public DarumaCharacterTools(DarumaToolRunner runner, CharacterService characterService) {
        this.runner = runner;
        this.characterService = characterService;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "ver_personagem",
                        DarumaTool.READ,
                        "Ver personagem",
                        "Mostra o personagem do Daruma hoje: o companheiro e seu humor, Energia e Saúde, Fadiga e "
                                + "Estresse quando aparecem, as condições ativas com o jeito de sair delas, as "
                                + "perguntas do dia e o progresso de cada hábito na semana.",
                        true,
                        DarumaTool.NO_ARGUMENTS,
                        arguments -> runner.run("ver_personagem", player -> {
                            HomeResponse home = characterService.home(player, null);
                            return new McpNarratedResponse<>(home, DarumaNarration.home(home));
                        })),
                new DarumaTool(
                        "ver_ficha",
                        DarumaTool.READ,
                        "Ver ficha",
                        "Mostra a ficha: Vigor, Força, Resistência e Sabedoria, cada um com nível, progresso até o "
                                + "próximo e variação em 30 dias, os recordes e a série de 12 meses. Sem peso, "
                                + "nascimento ou sexo a Força mostra só o 1RM estimado, sem nível.",
                        true,
                        DarumaTool.NO_ARGUMENTS,
                        arguments -> runner.run("ver_ficha", player -> {
                            SheetResponse sheet = characterService.sheet(player, null);
                            return new McpNarratedResponse<>(sheet, DarumaNarration.sheet(sheet));
                        })),
                new DarumaTool(
                        "ver_semana",
                        DarumaTool.READ,
                        "Ver semana",
                        "Mostra uma semana: os sete dias (rotina planejada, horário de acordar da meta, noite, "
                                + "check-in, treinos, páginas e folgas), cada hábito contra a meta, as sugestões e o "
                                + "resumo da semana passada (no domingo, o da semana que termina). Sem 'semana' vale "
                                + "a semana de hoje.",
                        true,
                        WEEK_SCHEMA,
                        arguments -> runner.run("ver_semana", player -> {
                            WeekResponse week =
                                    characterService.week(player, null, DarumaToolArguments.date(arguments, "semana"));
                            return new McpNarratedResponse<>(week, DarumaNarration.week(week));
                        })));
    }
}
