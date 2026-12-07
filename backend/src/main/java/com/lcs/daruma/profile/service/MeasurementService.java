package com.lcs.daruma.profile.service;

import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.Vo2Input;
import com.lcs.daruma.character.model.WeightInput;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.profile.model.Vo2Source;
import com.lcs.daruma.profile.repository.MeasurementRepository;
import com.lcs.daruma.profile.response.Vo2maxResponse;
import com.lcs.daruma.profile.response.WeightResponse;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.FutureDayException;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/** Body weight and VO2max: one effective value per day, a later record of the same day replaces it. */
@Service
public class MeasurementService {

    private static final double MIN_KG = 30;
    private static final double MAX_KG = 300;
    private static final double MIN_VO2 = 10;
    private static final double MAX_VO2 = 90;

    private final PlayerService players;
    private final MeasurementRepository measurements;

    public MeasurementService(PlayerService players, MeasurementRepository measurements) {
        this.players = players;
        this.measurements = measurements;
    }

    @DarumaTransactional(readOnly = true)
    public List<WeightInput> weightsOf(long playerId) {
        return measurements.weights(playerId);
    }

    @DarumaTransactional(readOnly = true)
    public List<Vo2Input> vo2maxOf(long playerId) {
        return measurements.vo2max(playerId);
    }

    /** The effective weight of the newest day that has one. */
    @DarumaTransactional(readOnly = true)
    public Optional<WeightResponse> latestWeight(long playerId) {
        return measurements.weights(playerId).stream()
                .reduce((older, newer) -> newer)
                .map(weight -> new WeightResponse(weight.day(), weight.kg()));
    }

    /** The effective VO2max of the newest day that has one, with its source and Cooper distance. */
    @DarumaTransactional(readOnly = true)
    public Optional<Vo2maxResponse> latestVo2max(long playerId) {
        return measurements.latestVo2max(playerId);
    }

    @DarumaTransactional
    public WeightResponse recordWeight(
            PlayerRef ref, @Nullable LocalDate day, double kg, @Nullable ZoneId zone, NightSource source, Instant now) {
        if (kg < MIN_KG || kg > MAX_KG) {
            throw new InvalidValueException("kg", "Peso inválido: use de 30 a 300 kg.");
        }
        Player player = players.lockForWrite(ref, zone, now);
        LocalDate recorded = gameDay(day, player, now);
        measurements.insertWeight(
                FactStamp.of(player.id(), recorded.toString(), now, player.zone(), source, null), recorded, kg);
        return new WeightResponse(recorded, kg);
    }

    /**
     * Stores a VO2max. A Cooper run gives a distance and the value is {@code (distance - 504.9) / 44.73}, kept with one
     * decimal; the other sources give the value itself.
     */
    @DarumaTransactional
    public Vo2maxResponse recordVo2max(
            PlayerRef ref,
            @Nullable LocalDate day,
            Vo2Source kind,
            @Nullable Double value,
            @Nullable Integer cooperDistanceMeters,
            @Nullable ZoneId zone,
            NightSource source,
            Instant now) {
        double stored = vo2maxValue(kind, value, cooperDistanceMeters);
        Player player = players.lockForWrite(ref, zone, now);
        LocalDate recorded = gameDay(day, player, now);
        measurements.insertVo2max(
                FactStamp.of(player.id(), recorded.toString(), now, player.zone(), source, null),
                recorded,
                stored,
                kind,
                kind == Vo2Source.COOPER ? cooperDistanceMeters : null);
        return new Vo2maxResponse(
                recorded, stored, kind.column(), kind == Vo2Source.COOPER ? cooperDistanceMeters : null);
    }

    private static double vo2maxValue(Vo2Source kind, @Nullable Double value, @Nullable Integer distance) {
        double result;
        if (kind == Vo2Source.COOPER) {
            if (distance == null) {
                throw new InvalidValueException("distancia_m", "Informe a distância do teste de Cooper, em metros.");
            }
            Rules.Attributes rules = Rules.CURRENT.attributes();
            result = (distance - rules.cooperOffset()) / rules.cooperDivisor();
        } else {
            if (value == null) {
                throw new InvalidValueException("valor", "Informe o VO2max em ml/kg/min.");
            }
            result = value;
        }
        double rounded = Math.round(result * 10) / 10.0;
        if (rounded < MIN_VO2 || rounded > MAX_VO2) {
            throw new InvalidValueException("valor", "VO2max fora do intervalo: use de 10 a 90 ml/kg/min.");
        }
        return rounded;
    }

    private static LocalDate gameDay(@Nullable LocalDate day, Player player, Instant now) {
        LocalDate today = new NightClock(now, player.zone()).gameToday();
        if (day != null && day.isAfter(today)) {
            throw new FutureDayException();
        }
        return day != null ? day : today;
    }
}
