-- What the player said he did not do (sleep: the night; training, reading: the day): one fact per answer, never changed.
-- The newest answer of a habit and day is the effective one; it closes that day's question and changes no count.
CREATE TABLE daily_answers (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_daily_answers PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_daily_answers_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_daily_answers_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  habit varchar(16) NOT NULL CONSTRAINT ck_daily_answers_habit CHECK (habit IN ('sleep', 'training', 'reading')),
  day date NOT NULL
);

CREATE INDEX idx_daily_answers_player_id_day ON daily_answers (player_id, day);

CREATE UNIQUE INDEX uk_daily_answers_player_id_idempotency_key ON daily_answers (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

-- The night form no longer asks "como acordou"; nights recorded before keep their value.
ALTER TABLE sleep_facts ALTER COLUMN wake_feeling DROP NOT NULL;
