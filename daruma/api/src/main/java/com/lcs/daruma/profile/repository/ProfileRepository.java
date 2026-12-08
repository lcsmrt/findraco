package com.lcs.daruma.profile.repository;

import com.lcs.daruma.character.model.SettingsInput;
import com.lcs.daruma.profile.model.Animal;
import com.lcs.daruma.profile.model.Profile;
import com.lcs.daruma.profile.model.Sex;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The profile (one row per player) and the targets history (one row per change, the newest in force wins). */
@Repository
@DependsOn("darumaMigrations")
public class ProfileRepository {

    private static final Map<DayOfWeek, String> WAKE_COLUMNS = Map.of(
            DayOfWeek.MONDAY, "wake_mon",
            DayOfWeek.TUESDAY, "wake_tue",
            DayOfWeek.WEDNESDAY, "wake_wed",
            DayOfWeek.THURSDAY, "wake_thu",
            DayOfWeek.FRIDAY, "wake_fri",
            DayOfWeek.SATURDAY, "wake_sat",
            DayOfWeek.SUNDAY, "wake_sun");

    private static final String SETTINGS_COLUMNS = "effective_from, recorded_at, training_per_week, "
            + "reading_days_per_week, wake_mon, wake_tue, wake_wed, wake_thu, wake_fri, wake_sat, wake_sun";

    private final JdbcClient jdbc;

    public ProfileRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Profile> profile(long playerId) {
        return jdbc.sql("SELECT birth_date, sex, companion FROM player_profile WHERE player_id = :player")
                .param("player", playerId)
                .query(ProfileRepository::profile)
                .optional();
    }

    /** Creates the profile with the companion {@code cat} or updates what is given, keeping the rest. */
    public void upsert(
            long playerId, @Nullable LocalDate birthDate, @Nullable Sex sex, @Nullable Animal animal, Instant now) {
        jdbc.sql("INSERT INTO player_profile (player_id, birth_date, sex, companion, updated_at) "
                        + "VALUES (:player, :birth, :sex, coalesce(:companion, 'cat'), :now) "
                        + "ON CONFLICT (player_id) DO UPDATE SET "
                        + "birth_date = coalesce(:birth, player_profile.birth_date), "
                        + "sex = coalesce(:sex, player_profile.sex), "
                        + "companion = coalesce(:companion, player_profile.companion), updated_at = :now")
                .param("player", playerId)
                .param("birth", birthDate)
                .param("sex", sex != null ? sex.name() : null)
                .param("companion", animal != null ? animal.column() : null)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .update();
    }

    /** Every targets row, oldest first. */
    public List<SettingsInput> settings(long playerId) {
        return jdbc.sql("SELECT " + SETTINGS_COLUMNS + " FROM player_settings WHERE player_id = :player "
                        + "ORDER BY effective_from, recorded_at, id")
                .param("player", playerId)
                .query(ProfileRepository::settings)
                .list();
    }

    public void insertSettings(long playerId, SettingsInput row) {
        jdbc.sql("INSERT INTO player_settings (player_id, effective_from, recorded_at, training_per_week, "
                        + "reading_days_per_week, wake_mon, wake_tue, wake_wed, wake_thu, wake_fri, wake_sat, "
                        + "wake_sun) VALUES (:player, :from, :recordedAt, :training, :reading, :mon, :tue, :wed, "
                        + ":thu, :fri, :sat, :sun)")
                .param("player", playerId)
                .param("from", row.effectiveFrom())
                .param("recordedAt", row.recordedAt().atOffset(ZoneOffset.UTC))
                .param("training", row.trainingPerWeek())
                .param("reading", row.readingDaysPerWeek())
                .param("mon", row.wake().get(DayOfWeek.MONDAY))
                .param("tue", row.wake().get(DayOfWeek.TUESDAY))
                .param("wed", row.wake().get(DayOfWeek.WEDNESDAY))
                .param("thu", row.wake().get(DayOfWeek.THURSDAY))
                .param("fri", row.wake().get(DayOfWeek.FRIDAY))
                .param("sat", row.wake().get(DayOfWeek.SATURDAY))
                .param("sun", row.wake().get(DayOfWeek.SUNDAY))
                .update();
    }

    private static Profile profile(ResultSet rs, int row) throws SQLException {
        String sex = rs.getString("sex");
        return new Profile(
                rs.getObject("birth_date", LocalDate.class),
                sex != null ? Sex.valueOf(sex.strip()) : null,
                Animal.ofColumn(rs.getString("companion")));
    }

    private static SettingsInput settings(ResultSet rs, int row) throws SQLException {
        Map<DayOfWeek, LocalTime> wake = new EnumMap<>(DayOfWeek.class);
        for (Map.Entry<DayOfWeek, String> column : WAKE_COLUMNS.entrySet()) {
            LocalTime time = rs.getObject(column.getValue(), LocalTime.class);
            if (time != null) {
                wake.put(column.getKey(), time);
            }
        }
        return new SettingsInput(
                rs.getObject("effective_from", LocalDate.class),
                rs.getObject("recorded_at", OffsetDateTime.class).toInstant(),
                rs.getInt("training_per_week"),
                rs.getInt("reading_days_per_week"),
                wake);
    }
}
