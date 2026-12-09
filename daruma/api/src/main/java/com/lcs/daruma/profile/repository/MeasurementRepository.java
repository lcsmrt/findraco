package com.lcs.daruma.profile.repository;

import com.lcs.daruma.character.model.Vo2Input;
import com.lcs.daruma.character.model.WeightInput;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.profile.model.Vo2Source;
import com.lcs.daruma.profile.response.Vo2maxResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Body weight and VO2max facts: insert only, the effective one of a day is the newest not removed. */
@Repository
@DependsOn("darumaMigrations")
public class MeasurementRepository {

    private static final String STAMP =
            "player_id, entry_key, recorded_at, time_zone, schema_version, rules_version, " + "source, idempotency_key";
    private static final String STAMP_VALUES =
            ":playerId, :entryKey, :recordedAt, :zone, :schemaVersion, :rulesVersion, :source, :idempotencyKey";

    private final JdbcClient jdbc;

    public MeasurementRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insertWeight(FactStamp stamp, LocalDate day, double kg) {
        jdbc.sql("INSERT INTO bodyweight_facts (" + STAMP + ", day, kg) VALUES (" + STAMP_VALUES + ", :day, :kg)")
                .params(stamp.parameters())
                .param("day", day)
                .param("kg", kg)
                .update();
    }

    public void insertVo2max(
            FactStamp stamp, LocalDate day, double value, Vo2Source source, @Nullable Integer cooperDistanceMeters) {
        jdbc.sql("INSERT INTO vo2max_facts (" + STAMP + ", day, value, source_kind, cooper_distance_m) VALUES ("
                        + STAMP_VALUES + ", :day, :value, :sourceKind, :distance)")
                .params(stamp.parameters())
                .param("day", day)
                .param("value", value)
                .param("sourceKind", source.column())
                .param("distance", cooperDistanceMeters)
                .update();
    }

    /** The effective weight of each day, oldest first. */
    public List<WeightInput> weights(long playerId) {
        return jdbc
                .sql("SELECT DISTINCT ON (f.entry_key) f.day, f.kg FROM bodyweight_facts f "
                        + "WHERE f.player_id = :player AND NOT EXISTS (" + removed("weight") + ") "
                        + "ORDER BY f.entry_key, f.recorded_at DESC, f.id DESC")
                .param("player", playerId)
                .query((rs, row) -> new WeightInput(rs.getObject("day", LocalDate.class), rs.getDouble("kg")))
                .list()
                .stream()
                .sorted(java.util.Comparator.comparing(WeightInput::day))
                .toList();
    }

    /** The effective VO2max of each day, oldest first. */
    public List<Vo2Input> vo2max(long playerId) {
        return jdbc
                .sql("SELECT DISTINCT ON (f.entry_key) f.day, f.value, f.source_kind FROM vo2max_facts f "
                        + "WHERE f.player_id = :player AND NOT EXISTS (" + removed("vo2max") + ") "
                        + "ORDER BY f.entry_key, f.recorded_at DESC, f.id DESC")
                .param("player", playerId)
                .query((rs, row) -> new Vo2Input(
                        rs.getObject("day", LocalDate.class), rs.getDouble("value"), rs.getString("source_kind")))
                .list()
                .stream()
                .sorted(java.util.Comparator.comparing(Vo2Input::day))
                .toList();
    }

    /** The effective VO2max of the newest day, with the Cooper distance it came from. */
    public Optional<Vo2maxResponse> latestVo2max(long playerId) {
        return jdbc.sql("SELECT day, value, source_kind, cooper_distance_m FROM ("
                        + "SELECT DISTINCT ON (f.entry_key) f.day, f.value, f.source_kind, f.cooper_distance_m, "
                        + "f.entry_key, f.recorded_at, f.id FROM vo2max_facts f "
                        + "WHERE f.player_id = :player AND NOT EXISTS (" + removed("vo2max") + ") "
                        + "ORDER BY f.entry_key, f.recorded_at DESC, f.id DESC) effective "
                        + "ORDER BY day DESC LIMIT 1")
                .param("player", playerId)
                .query((rs, row) -> new Vo2maxResponse(
                        rs.getObject("day", LocalDate.class),
                        rs.getDouble("value"),
                        rs.getString("source_kind"),
                        rs.getObject("cooper_distance_m", Integer.class)))
                .optional();
    }

    /** A removal of this fact's key that is newer than the fact. */
    private static String removed(String kind) {
        return "SELECT 1 FROM record_removals r WHERE r.player_id = f.player_id AND r.kind = '" + kind
                + "' AND r.entry_key = f.entry_key AND r.recorded_at > f.recorded_at";
    }
}
