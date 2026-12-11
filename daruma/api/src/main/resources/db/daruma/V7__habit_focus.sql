-- The habit the player chose to focus on: one fact per choice or release, never changed. The foci are replayed from
-- these in recorded order.
CREATE TABLE focus_facts (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_focus_facts PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_focus_facts_player_id REFERENCES players (id) ON DELETE CASCADE,
  entry_key varchar(64) NOT NULL,
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_focus_facts_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64),
  habit varchar(16) NOT NULL CONSTRAINT ck_focus_facts_habit CHECK (habit IN ('sleep', 'training', 'reading')),
  action varchar(8) NOT NULL CONSTRAINT ck_focus_facts_action CHECK (action IN ('add', 'remove'))
);

CREATE INDEX idx_focus_facts_player_id_recorded_at ON focus_facts (player_id, recorded_at);

CREATE UNIQUE INDEX uk_focus_facts_player_id_idempotency_key ON focus_facts (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;
