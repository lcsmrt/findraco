package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.character.response.HomeResponse;
import com.lcs.daruma.character.response.SheetResponse;
import com.lcs.daruma.character.response.WeekResponse;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.mcp.response.McpNarratedResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.training.response.CatalogResponse;
import com.lcs.daruma.training.response.TrainingResponse;
import com.lcs.daruma.training.service.TrainingReadService;
import java.util.List;
import org.springframework.stereotype.Component;

/** The read tools of the character: {@code ver_personagem}, {@code ver_ficha}, {@code ver_semana}, {@code ver_treino} and {@code ver_catalogo}, each with a narration. */
@Component
public class DarumaCharacterTools implements DarumaToolSet {

    private static final String WEEK_SCHEMA = "{\"type\":\"object\",\"properties\":{\"semana\":{\"type\":\"string\","
            + "\"format\":\"date\",\"description\":\"Qualquer dia da semana desejada, AAAA-MM-DD. Sem ele vale a "
            + "semana de hoje.\"}},\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final CharacterService characterService;
    private final TrainingReadService trainingReadService;

    public DarumaCharacterTools(
            DarumaToolRunner runner, CharacterService characterService, TrainingReadService trainingReadService) {
        this.runner = runner;
        this.characterService = characterService;
        this.trainingReadService = trainingReadService;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "ver_personagem",
                        DarumaTool.READ,
                        "Ver personagem",
                        "Mostra o personagem do Daruma hoje: o companheiro e seu humor, Energia, Fadiga e "
                                + "Estresse quando aparecem, as condições ativas com o jeito de sair delas, as "
                                + "perguntas do dia, as perguntas abertas do que falta registrar e o progresso de cada hábito na semana.",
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
                                + "nascimento ou sexo a Força não mostra nível: a razão estimada fica sem valor.",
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
                        "Mostra uma semana (de domingo a sábado): os sete dias (rotina planejada, horário de "
                                + "acordar da meta, noite, check-in, treinos, páginas e folgas) e a agenda de cada "
                                + "um, com os blocos (nome, tipo, início, fim, se é série, feito, e o eventId ou "
                                + "seriesId para editar ou mover) e o tempo livre; cada hábito contra a meta, as "
                                + "sugestões e o resumo da semana passada (no sábado, o da semana que termina). Sem "
                                + "'semana' vale a semana de hoje.",
                        true,
                        WEEK_SCHEMA,
                        arguments -> runner.run("ver_semana", player -> {
                            WeekResponse week =
                                    characterService.week(player, null, DarumaToolArguments.date(arguments, "semana"));
                            return new McpNarratedResponse<>(week, DarumaNarration.week(week));
                        })),
                new DarumaTool(
                        "ver_treino",
                        DarumaTool.READ,
                        "Ver treino",
                        "Mostra o Treino: as academias com suas máquinas e o peso base de cada uma, as rotinas "
                                + "com seus exercícios, as últimas 20 sessões (carga, esforço, rendimento e séries, "
                                + "\"por lado\" nas unilaterais, \"(aquecimento)\" nas de aquecimento), a força "
                                + "estimada de cada exercício por máquina e lado (melhor série de até 10 reps dos "
                                + "últimos 60 dias, com margem de erro), os recordes de carga por número de "
                                + "repetições e as equivalências entre máquinas.",
                        true,
                        DarumaTool.NO_ARGUMENTS,
                        arguments -> runner.run("ver_treino", player -> {
                            TrainingResponse training = trainingReadService.training(player, null);
                            return new McpNarratedResponse<>(training, DarumaNarration.training(training));
                        })),
                new DarumaTool(
                        "ver_catalogo",
                        DarumaTool.READ,
                        "Ver catálogo",
                        "Lista o que pode ser citado: todos os exercícios com grupo muscular e equipamento, os "
                                + "quatro levantamentos da régua de Força e as áreas do conhecimento dos livros.",
                        true,
                        DarumaTool.NO_ARGUMENTS,
                        arguments -> runner.run("ver_catalogo", player -> {
                            CatalogResponse catalog = CatalogResponse.of();
                            return new McpNarratedResponse<>(catalog, DarumaNarration.catalog(catalog));
                        })));
    }
}
