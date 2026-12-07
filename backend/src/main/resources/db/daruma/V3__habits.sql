-- Daruma v1: the habit tables. V1, V2 and night_facts (the v0 nights) are untouched; every table hangs from
-- players through ON DELETE CASCADE, directly or through its parent, so deleting a player stays one statement.

CREATE TABLE player_profile (
  player_id bigint CONSTRAINT pk_player_profile PRIMARY KEY
    CONSTRAINT fk_player_profile_player_id REFERENCES players (id) ON DELETE CASCADE,
  birth_date date,
  sex char(1) CONSTRAINT ck_player_profile_sex CHECK (sex IN ('M', 'F')),
  companion varchar(8) NOT NULL DEFAULT 'cat' CONSTRAINT ck_player_profile_companion CHECK (companion IN ('cat', 'dog')),
  updated_at timestamptz NOT NULL
);

CREATE TABLE player_settings (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_player_settings PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_player_settings_player_id REFERENCES players (id) ON DELETE CASCADE,
  effective_from date NOT NULL,
  recorded_at timestamptz NOT NULL,
  training_per_week smallint NOT NULL
    CONSTRAINT ck_player_settings_training_per_week CHECK (training_per_week BETWEEN 1 AND 7),
  reading_days_per_week smallint NOT NULL
    CONSTRAINT ck_player_settings_reading_days_per_week CHECK (reading_days_per_week BETWEEN 1 AND 7),
  wake_mon time,
  wake_tue time,
  wake_wed time,
  wake_thu time,
  wake_fri time,
  wake_sat time,
  wake_sun time
);

CREATE INDEX idx_player_settings_player_id_effective_from ON player_settings (player_id, effective_from, recorded_at);

CREATE TABLE sleep_facts (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_sleep_facts PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_sleep_facts_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_sleep_facts_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  night date NOT NULL,
  slept_at timestamptz NOT NULL,
  woke_at timestamptz NOT NULL,
  wake_feeling smallint NOT NULL CONSTRAINT ck_sleep_facts_wake_feeling CHECK (wake_feeling BETWEEN 1 AND 5),
  CONSTRAINT ck_sleep_facts_woke_after_slept CHECK (woke_at > slept_at)
);

CREATE INDEX idx_sleep_facts_player_id_entry_key ON sleep_facts (player_id, entry_key, recorded_at);

CREATE UNIQUE INDEX uk_sleep_facts_player_id_idempotency_key ON sleep_facts (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE TABLE checkin_facts (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_checkin_facts PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_checkin_facts_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_checkin_facts_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  day date NOT NULL,
  sleep_quality smallint NOT NULL CONSTRAINT ck_checkin_facts_sleep_quality CHECK (sleep_quality BETWEEN 1 AND 7),
  stress smallint NOT NULL CONSTRAINT ck_checkin_facts_stress CHECK (stress BETWEEN 1 AND 7),
  fatigue smallint NOT NULL CONSTRAINT ck_checkin_facts_fatigue CHECK (fatigue BETWEEN 1 AND 7),
  soreness smallint NOT NULL CONSTRAINT ck_checkin_facts_soreness CHECK (soreness BETWEEN 1 AND 7)
);

CREATE INDEX idx_checkin_facts_player_id_entry_key ON checkin_facts (player_id, entry_key, recorded_at);

CREATE UNIQUE INDEX uk_checkin_facts_player_id_idempotency_key ON checkin_facts (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE TABLE condition_answers (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_condition_answers PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_condition_answers_player_id REFERENCES players (id) ON DELETE CASCADE,
  day date NOT NULL,
  condition varchar(32) NOT NULL,
  muscle_group varchar(16),
  still boolean NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL
);

CREATE INDEX idx_condition_answers_player_id_day ON condition_answers (player_id, day, recorded_at);

CREATE TABLE gyms (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_gyms PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_gyms_player_id REFERENCES players (id) ON DELETE CASCADE,
  name varchar(60) NOT NULL,
  created_at timestamptz NOT NULL
);

CREATE UNIQUE INDEX uk_gyms_player_id_name ON gyms (player_id, lower(name));

CREATE TABLE gym_equipment (
  gym_id bigint NOT NULL CONSTRAINT fk_gym_equipment_gym_id REFERENCES gyms (id) ON DELETE CASCADE,
  exercise varchar(48) NOT NULL,
  base_kg numeric(6, 2) NOT NULL CONSTRAINT ck_gym_equipment_base_kg CHECK (base_kg >= 0),
  CONSTRAINT pk_gym_equipment PRIMARY KEY (gym_id, exercise)
);

CREATE TABLE routines (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_routines PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_routines_player_id REFERENCES players (id) ON DELETE CASCADE,
  code varchar(8) NOT NULL,
  name varchar(60) NOT NULL,
  CONSTRAINT uk_routines_player_id_code UNIQUE (player_id, code)
);

CREATE TABLE routine_items (
  routine_id bigint NOT NULL CONSTRAINT fk_routine_items_routine_id REFERENCES routines (id) ON DELETE CASCADE,
  position smallint NOT NULL,
  exercise varchar(48) NOT NULL,
  target_sets smallint NOT NULL CONSTRAINT ck_routine_items_target_sets CHECK (target_sets BETWEEN 1 AND 20),
  target_reps smallint NOT NULL CONSTRAINT ck_routine_items_target_reps CHECK (target_reps BETWEEN 1 AND 100),
  CONSTRAINT pk_routine_items PRIMARY KEY (routine_id, position)
);

CREATE TABLE day_plans (
  player_id bigint NOT NULL CONSTRAINT fk_day_plans_player_id REFERENCES players (id) ON DELETE CASCADE,
  day date NOT NULL,
  routine_code varchar(8) NOT NULL,
  CONSTRAINT pk_day_plans PRIMARY KEY (player_id, day)
);

CREATE TABLE workout_sessions (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_workout_sessions PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_workout_sessions_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_workout_sessions_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  day date NOT NULL,
  gym_id bigint NOT NULL CONSTRAINT fk_workout_sessions_gym_id REFERENCES gyms (id),
  routine_code varchar(8),
  minutes smallint NOT NULL CONSTRAINT ck_workout_sessions_minutes CHECK (minutes BETWEEN 1 AND 600),
  effort smallint NOT NULL CONSTRAINT ck_workout_sessions_effort CHECK (effort BETWEEN 0 AND 10)
);

CREATE INDEX idx_workout_sessions_player_id_entry_key ON workout_sessions (player_id, entry_key, recorded_at);

CREATE UNIQUE INDEX uk_workout_sessions_player_id_idempotency_key ON workout_sessions (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE INDEX idx_workout_sessions_gym_id ON workout_sessions (gym_id);

CREATE TABLE workout_sets (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_workout_sets PRIMARY KEY,
  session_id bigint NOT NULL CONSTRAINT fk_workout_sets_session_id REFERENCES workout_sessions (id) ON DELETE CASCADE,
  position smallint NOT NULL,
  exercise varchar(48) NOT NULL,
  base_kg numeric(6, 2) NOT NULL CONSTRAINT ck_workout_sets_base_kg CHECK (base_kg >= 0),
  added_kg numeric(6, 2) NOT NULL CONSTRAINT ck_workout_sets_added_kg CHECK (added_kg BETWEEN 0 AND 500),
  sets smallint NOT NULL CONSTRAINT ck_workout_sets_sets CHECK (sets BETWEEN 1 AND 20),
  reps smallint NOT NULL CONSTRAINT ck_workout_sets_reps CHECK (reps BETWEEN 1 AND 100)
);

CREATE INDEX idx_workout_sets_session_id ON workout_sets (session_id, position);

CREATE TABLE books (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_books PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_books_player_id REFERENCES players (id) ON DELETE CASCADE,
  title varchar(200) NOT NULL,
  author varchar(120) NOT NULL,
  total_pages smallint NOT NULL CONSTRAINT ck_books_total_pages CHECK (total_pages BETWEEN 1 AND 5000),
  area varchar(32) NOT NULL,
  genre varchar(60),
  difficulty smallint CONSTRAINT ck_books_difficulty CHECK (difficulty BETWEEN 1 AND 5),
  created_at timestamptz NOT NULL,
  CONSTRAINT ck_books_genre_or_difficulty CHECK (genre IS NOT NULL OR difficulty IS NOT NULL)
);

CREATE INDEX idx_books_player_id ON books (player_id);

CREATE TABLE reading_facts (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_reading_facts PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_reading_facts_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_reading_facts_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  day date NOT NULL,
  book_id bigint NOT NULL CONSTRAINT fk_reading_facts_book_id REFERENCES books (id),
  pages smallint NOT NULL CONSTRAINT ck_reading_facts_pages CHECK (pages BETWEEN 1 AND 2000)
);

CREATE INDEX idx_reading_facts_player_id_entry_key ON reading_facts (player_id, entry_key, recorded_at);

CREATE UNIQUE INDEX uk_reading_facts_player_id_idempotency_key ON reading_facts (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE INDEX idx_reading_facts_book_id ON reading_facts (book_id);

CREATE TABLE bodyweight_facts (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_bodyweight_facts PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_bodyweight_facts_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_bodyweight_facts_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  day date NOT NULL,
  kg numeric(5, 2) NOT NULL CONSTRAINT ck_bodyweight_facts_kg CHECK (kg BETWEEN 30 AND 300)
);

CREATE INDEX idx_bodyweight_facts_player_id_entry_key ON bodyweight_facts (player_id, entry_key, recorded_at);

CREATE UNIQUE INDEX uk_bodyweight_facts_player_id_idempotency_key ON bodyweight_facts (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE TABLE vo2max_facts (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_vo2max_facts PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_vo2max_facts_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_vo2max_facts_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  day date NOT NULL,
  value numeric(4, 1) NOT NULL CONSTRAINT ck_vo2max_facts_value CHECK (value BETWEEN 10 AND 90),
  source_kind varchar(8) NOT NULL CONSTRAINT ck_vo2max_facts_source_kind CHECK (source_kind IN ('lab', 'watch', 'cooper')),
  cooper_distance_m smallint CONSTRAINT ck_vo2max_facts_cooper_distance_m CHECK (cooper_distance_m BETWEEN 500 AND 5000)
);

CREATE INDEX idx_vo2max_facts_player_id_entry_key ON vo2max_facts (player_id, entry_key, recorded_at);

CREATE UNIQUE INDEX uk_vo2max_facts_player_id_idempotency_key ON vo2max_facts (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE TABLE folga_uses (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_folga_uses PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_folga_uses_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_folga_uses_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  habit varchar(8) NOT NULL CONSTRAINT ck_folga_uses_habit CHECK (habit IN ('sleep', 'training', 'reading')),
  day date NOT NULL
);

CREATE INDEX idx_folga_uses_player_id_entry_key ON folga_uses (player_id, entry_key, recorded_at);

CREATE UNIQUE INDEX uk_folga_uses_player_id_idempotency_key ON folga_uses (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE TABLE record_removals (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_record_removals PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_record_removals_player_id REFERENCES players (id) ON DELETE CASCADE,
  kind varchar(16) NOT NULL,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_record_removals_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64)
);

CREATE INDEX idx_record_removals_player_id_kind_entry_key ON record_removals (player_id, kind, entry_key, recorded_at);

CREATE UNIQUE INDEX uk_record_removals_player_id_idempotency_key ON record_removals (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;
