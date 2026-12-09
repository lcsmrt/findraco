package com.lcs.daruma.profile;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.character.model.Vo2Input;
import com.lcs.daruma.character.model.WeightInput;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.profile.service.MeasurementService;
import com.lcs.daruma.shared.error.FutureDayException;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;

/** Weight and VO2max: stored with their origin, one effective value per day. */
class MeasurementIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-measure";
    private static final Instant NOW = Instant.parse("2026-12-07T15:00:00Z");

    @Autowired
    private MeasurementService measurements;

    @Test
    void vo2maxStoredWithSourceAndCooperConverted() throws Exception {
        JsonNode cooper = mcpClient(PLAYER, READ_WRITE)
                .callJson("registrar_vo2max", Map.of("fonte", "cooper", "distancia_m", 2800, "dia", "2026-12-01"));
        JsonNode lab = mcpClient(PLAYER, READ_WRITE)
                .callJson("registrar_vo2max", Map.of("fonte", "laboratorio", "valor", 48.2, "dia", "2026-12-02"));

        assertThat(cooper.path("result").path("value").asDouble()).isEqualTo(51.3);
        assertThat(cooper.path("narracao").asString()).contains("51,3").contains("teste de Cooper, 2800 m");
        assertThat(lab.path("result").path("source").asString()).isEqualTo("lab");
        assertThat(lab.path("narracao").asString()).endsWith("(teste de laboratório).");
        assertThat(darumaJdbc
                        .sql(
                                "SELECT day::text AS day, value::text AS value, source_kind, cooper_distance_m::text AS cooper_distance_m FROM vo2max_facts "
                                        + "ORDER BY day")
                        .query()
                        .listOfRows())
                .extracting("day", "value", "source_kind", "cooper_distance_m")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-12-01", "51.3", "cooper", "2800"),
                        org.assertj.core.groups.Tuple.tuple("2026-12-02", "48.2", "lab", null));
    }

    @Test
    void aCooperRunWithoutDistanceIsRefusedAndStoresNothing() throws Exception {
        JsonNode refused = mcpClient(PLAYER, READ_WRITE).callTool("registrar_vo2max", Map.of("fonte", "cooper"));

        assertThat(errorText(refused)).isEqualTo("Informe a distância do teste de Cooper, em metros.");
        assertThat(count("vo2max_facts")).isZero();
    }

    @Test
    void theNewestWeightOfADayIsTheEffectiveOneAndAFutureDayIsRefused() {
        PlayerRef ref = new PlayerRef(ISSUER, PLAYER);
        LocalDate day = LocalDate.of(2026, 12, 6);
        measurements.recordWeight(ref, day, 82.0, PlayerZones.DEFAULT, NightSource.MCP, NOW);
        measurements.recordWeight(ref, day, 81.5, PlayerZones.DEFAULT, NightSource.MCP, NOW.plusSeconds(60));

        long playerId = player(PLAYER);
        assertThat(measurements.weightsOf(playerId)).containsExactly(new WeightInput(day, 81.5));
        assertThat(count("bodyweight_facts")).isEqualTo(2);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> measurements.recordWeight(
                        ref, LocalDate.of(2026, 12, 9), 80.0, PlayerZones.DEFAULT, NightSource.MCP, NOW))
                .isInstanceOf(FutureDayException.class);
        assertThat(measurements.vo2maxOf(playerId)).isEqualTo(java.util.List.<Vo2Input>of());
    }
}
