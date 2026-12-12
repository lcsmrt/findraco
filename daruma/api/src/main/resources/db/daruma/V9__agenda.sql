-- The agenda: everything on it is an event. A weekly series repeats on chosen weekdays; an event row is either a single
-- activity (series_id null) or an override of one occurrence of a series (moved, retimed or cancelled). The training
-- plan (day_plans) becomes single training events, and habit times place the planned habits on the day.

CREATE TABLE agenda_series (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_agenda_series PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_agenda_series_player_id REFERENCES players (id) ON DELETE CASCADE,
  title varchar(60),
  kind varchar(16) NOT NULL
    CONSTRAINT ck_agenda_series_kind CHECK (kind IN ('trabalho', 'compromisso', 'estudo', 'lazer', 'treino', 'leitura')),
  routine_code varchar(8),
  -- bit 0 = Sunday .. bit 6 = Saturday
  weekdays smallint NOT NULL CONSTRAINT ck_agenda_series_weekdays CHECK (weekdays BETWEEN 1 AND 127),
  start_time time,
  duration_minutes smallint CONSTRAINT ck_agenda_series_duration_minutes CHECK (duration_minutes BETWEEN 5 AND 960),
  starts_on date NOT NULL,
  ends_on date,
  version bigint NOT NULL DEFAULT 0,
  idempotency_key varchar(64),
  CONSTRAINT ck_agenda_series_title CHECK (title IS NOT NULL OR kind IN ('treino', 'leitura')),
  CONSTRAINT ck_agenda_series_routine_code CHECK (routine_code IS NULL OR kind = 'treino'),
  CONSTRAINT ck_agenda_series_ends_on CHECK (ends_on IS NULL OR ends_on >= starts_on)
);

CREATE INDEX idx_agenda_series_player_id ON agenda_series (player_id);

CREATE UNIQUE INDEX uk_agenda_series_player_id_idempotency_key ON agenda_series (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE TABLE agenda_events (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_agenda_events PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_agenda_events_player_id REFERENCES players (id) ON DELETE CASCADE,
  series_id bigint CONSTRAINT fk_agenda_events_series_id REFERENCES agenda_series (id) ON DELETE CASCADE,
  original_day date,
  day date NOT NULL,
  title varchar(60),
  kind varchar(16) NOT NULL
    CONSTRAINT ck_agenda_events_kind CHECK (kind IN ('trabalho', 'compromisso', 'estudo', 'lazer', 'treino', 'leitura')),
  routine_code varchar(8),
  start_time time,
  duration_minutes smallint CONSTRAINT ck_agenda_events_duration_minutes CHECK (duration_minutes BETWEEN 5 AND 960),
  cancelled boolean NOT NULL DEFAULT false,
  version bigint NOT NULL DEFAULT 0,
  idempotency_key varchar(64),
  CONSTRAINT ck_agenda_events_title CHECK (title IS NOT NULL OR kind IN ('treino', 'leitura')),
  CONSTRAINT ck_agenda_events_routine_code CHECK (routine_code IS NULL OR kind = 'treino'),
  CONSTRAINT ck_agenda_events_override CHECK ((series_id IS NULL) = (original_day IS NULL))
);

CREATE INDEX idx_agenda_events_player_id_day ON agenda_events (player_id, day);

CREATE UNIQUE INDEX uk_agenda_events_player_id_idempotency_key ON agenda_events (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE UNIQUE INDEX uk_agenda_events_series_id_original_day ON agenda_events (series_id, original_day)
  WHERE series_id IS NOT NULL;

CREATE TABLE agenda_habit_times (
  player_id bigint NOT NULL CONSTRAINT fk_agenda_habit_times_player_id REFERENCES players (id) ON DELETE CASCADE,
  habit varchar(16) NOT NULL CONSTRAINT ck_agenda_habit_times_habit CHECK (habit IN ('training', 'reading')),
  start_time time NOT NULL,
  duration_minutes smallint CONSTRAINT ck_agenda_habit_times_duration_minutes
    CHECK (duration_minutes BETWEEN 5 AND 960),
  CONSTRAINT pk_agenda_habit_times PRIMARY KEY (player_id, habit)
);

-- Every planned day becomes one single training event; the copy is checked before the old table goes.
INSERT INTO agenda_events (player_id, day, kind, routine_code)
  SELECT player_id, day, 'treino', routine_code FROM day_plans;

DO $$
BEGIN
  IF (SELECT count(*) FROM agenda_events) <> (SELECT count(*) FROM day_plans) THEN
    RAISE EXCEPTION 'V9 precondition failed: day_plans rows % were not all copied to agenda_events',
      (SELECT count(*) FROM day_plans);
  END IF;
END $$;

DROP TABLE day_plans;
