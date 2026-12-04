package com.lcs.daruma.mcp.tool;

import com.lcs.daruma.mcp.exception.DarumaMcpExceptions;
import com.lcs.daruma.mcp.response.McpRecordNightResponse;
import com.lcs.daruma.mcp.service.DarumaToolRunner;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.RecordNightCommand;
import com.lcs.daruma.night.response.RecordNightResponse;
import com.lcs.daruma.night.service.NightService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/** {@code registrar_noite} and {@code remover_folga}: how Claude records the nights and withdraws a folga. */
@Component
public class DarumaNightTools implements DarumaToolSet {

    private static final int KEY_MAX = 64;

    private static final String RECORD_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"resultado\":{\"type\":\"string\",\"enum\":[\"fiz\",\"falhei\",\"folga\"],"
            + "\"description\":\"fiz: na cama até 23h30; falhei: não deu; folga: noite poupada (uma por semana, "
            + "marcada até 23h30 da própria noite, pode ser de uma noite futura).\"},"
            + "\"noite\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"A noite, AAAA-MM-DD (o dia em que "
            + "ela começa). Sem ela vale a noite mais recente que já começou.\"},"
            + "\"chave\":{\"type\":\"string\",\"maxLength\":64,\"description\":\"UUID novo para cada pedido do "
            + "usuário; repita o mesmo se for tentar de novo o mesmo pedido, assim nada é registrado em dobro.\"}},"
            + "\"required\":[\"resultado\"],\"additionalProperties\":false}";

    private static final String REMOVE_SCHEMA = "{\"type\":\"object\",\"properties\":{"
            + "\"noite\":{\"type\":\"string\",\"format\":\"date\",\"description\":\"A noite da folga, "
            + "AAAA-MM-DD.\"}},\"required\":[\"noite\"],\"additionalProperties\":false}";

    private final DarumaToolRunner runner;
    private final NightService nightService;
    private final Clock clock;

    public DarumaNightTools(DarumaToolRunner runner, NightService nightService, Clock clock) {
        this.runner = runner;
        this.nightService = nightService;
        this.clock = clock;
    }

    @Override
    public List<DarumaTool> tools() {
        return List.of(
                new DarumaTool(
                        "registrar_noite",
                        DarumaTool.WRITE,
                        "Registrar noite",
                        "Registra como foi uma noite de sono: fiz (na cama até 23h30), falhei ou folga. Sem a data "
                                + "vale a noite mais recente que já começou (depois das 20h é a de hoje, de "
                                + "madrugada ainda é a de ontem). Uma noite pode ser registrada ou corrigida até a "
                                + "semana fechar, segunda 23h59. Mande em 'chave' um UUID novo para cada pedido do "
                                + "usuário e reaproveite o mesmo se repetir a chamada.",
                        false,
                        RECORD_SCHEMA,
                        arguments -> runner.run("registrar_noite", player -> {
                            RecordNightResponse recorded = nightService.record(
                                    player,
                                    new RecordNightCommand(
                                            night(arguments), result(arguments), key(arguments), null, NightSource.MCP),
                                    clock.instant());
                            return new McpRecordNightResponse(
                                    recorded.night(),
                                    recorded.result(),
                                    recorded.xpGained(),
                                    recorded.character(),
                                    DarumaNarration.recorded(
                                            recorded.night(),
                                            recorded.result(),
                                            recorded.xpGained(),
                                            recorded.character()));
                        })),
                new DarumaTool(
                        "remover_folga",
                        DarumaTool.WRITE,
                        "Remover folga",
                        "Desmarca a folga de uma noite, até 23h30 da própria noite (uma folga marcada com "
                                + "antecedência também pode ser desmarcada). Depois disso a folga fica.",
                        false,
                        REMOVE_SCHEMA,
                        arguments -> runner.run("remover_folga", player -> {
                            RecordNightResponse removed = nightService.removeFolga(
                                    player, requiredNight(arguments), NightSource.MCP, clock.instant());
                            return new McpRecordNightResponse(
                                    removed.night(),
                                    removed.result(),
                                    removed.xpGained(),
                                    removed.character(),
                                    DarumaNarration.folgaRemoved(removed.night(), removed.character()));
                        })));
    }

    private static NightResult result(Map<String, Object> arguments) {
        Object value = arguments.get("resultado");
        if (value instanceof String text) {
            return switch (text.strip().toLowerCase(Locale.ROOT)) {
                case "fiz" -> NightResult.FIZ;
                case "falhei" -> NightResult.FALHEI;
                case "folga" -> NightResult.FOLGA;
                default -> throw invalidResult();
            };
        }
        throw invalidResult();
    }

    private static DarumaMcpExceptions.InvalidArgumentException invalidResult() {
        return new DarumaMcpExceptions.InvalidArgumentException(
                "resultado", "Resultado inválido: use fiz, falhei ou folga.");
    }

    private static @Nullable LocalDate night(Map<String, Object> arguments) {
        Object value = arguments.get("noite");
        if (value == null) {
            return null;
        }
        if (value instanceof String text) {
            try {
                return LocalDate.parse(text.strip());
            } catch (DateTimeParseException exception) {
                throw invalidNight();
            }
        }
        throw invalidNight();
    }

    private static LocalDate requiredNight(Map<String, Object> arguments) {
        LocalDate night = night(arguments);
        if (night == null) {
            throw invalidNight();
        }
        return night;
    }

    private static DarumaMcpExceptions.InvalidArgumentException invalidNight() {
        return new DarumaMcpExceptions.InvalidArgumentException("noite", "Data inválida: use AAAA-MM-DD.");
    }

    private static @Nullable String key(Map<String, Object> arguments) {
        Object value = arguments.get("chave");
        if (value == null) {
            return null;
        }
        if (value instanceof String text && !text.isBlank() && text.length() <= KEY_MAX) {
            return text;
        }
        throw new DarumaMcpExceptions.InvalidArgumentException(
                "chave", "A chave deve ter de 1 a " + KEY_MAX + " caracteres.");
    }
}
