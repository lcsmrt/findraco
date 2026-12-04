package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.response.McpCancelPauseResponse;
import com.lcs.daruma.mcp.response.McpPauseResponse;
import com.lcs.daruma.mcp.response.McpPausesResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.pause.response.CancelPauseResponse;
import com.lcs.daruma.pause.response.PauseResponse;
import com.lcs.daruma.pause.service.PauseService;
import java.util.List;
import org.springframework.stereotype.Component;

/** {@code planejar_pausa}, {@code cancelar_pausa} and {@code listar_pausas}: nights off by design. */
@Component
public class DarumaPauseTools implements DarumaToolSet {

    private static final String PLAN_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"inicio\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"Primeira noite da pausa, "
            + "AAAA-MM-DD, de amanhã em diante.\"},"
            + "\"fim\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"Última noite da pausa, "
            + "AAAA-MM-DD, incluída.\"}},"
            + "\"required\":[\"inicio\",\"fim\"],\"additionalProperties\":false}";

    private static final String CANCEL_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"pausa_id\":{\"type\":\"integer\",\"description\":\"O id da pausa, como listar_pausas mostra.\"}},"
            + "\"required\":[\"pausa_id\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final PauseService pauseService;

    public DarumaPauseTools(DarumaToolRunner runner, PauseService pauseService) {
        this.runner = runner;
        this.pauseService = pauseService;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "planejar_pausa",
                        DarumaTool.WRITE,
                        "Planejar pausa",
                        "Planeja uma pausa (viagem, feriado): as noites entre o início e o fim, incluídos, não contam "
                                + "para a meta nem tiram HP, e a meta daquelas semanas diminui na proporção. A pausa "
                                + "precisa começar a partir de amanhã e não pode se sobrepor a outra.",
                        false,
                        PLAN_SCHEMA,
                        arguments -> runner.run("planejar_pausa", player -> {
                            PauseResponse planned = pauseService.plan(
                                    player,
                                    DarumaToolArguments.requiredDate(arguments, "inicio"),
                                    DarumaToolArguments.requiredDate(arguments, "fim"));
                            return new McpPauseResponse(planned, DarumaNarration.pausePlanned(planned));
                        })),
                new DarumaTool(
                        "cancelar_pausa",
                        DarumaTool.WRITE,
                        "Cancelar pausa",
                        "Cancela uma pausa pelo id (veja listar_pausas). Se ainda não começou, ela some; se já "
                                + "começou, termina na noite atual.",
                        false,
                        CANCEL_SCHEMA,
                        arguments -> runner.run("cancelar_pausa", player -> {
                            CancelPauseResponse cancelled =
                                    pauseService.cancel(player, DarumaToolArguments.requiredId(arguments, "pausa_id"));
                            return new McpCancelPauseResponse(cancelled, DarumaNarration.pauseCancelled(cancelled));
                        })),
                new DarumaTool(
                        "listar_pausas",
                        DarumaTool.READ,
                        "Listar pausas",
                        "Lista as pausas planejadas, com o id de cada uma.",
                        true,
                        DarumaTool.NO_ARGUMENTS,
                        arguments -> runner.run("listar_pausas", player -> {
                            List<PauseResponse> pauses = pauseService.list(player);
                            return new McpPausesResponse(pauses, DarumaNarration.pauses(pauses));
                        })));
    }
}
