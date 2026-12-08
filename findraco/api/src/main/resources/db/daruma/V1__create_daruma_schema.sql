CREATE TABLE players (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_players PRIMARY KEY,
  issuer varchar(200) NOT NULL,
  subject varchar(200) NOT NULL,
  time_zone varchar(64) NOT NULL DEFAULT 'America/Sao_Paulo',
  max_level integer NOT NULL DEFAULT 1 CONSTRAINT ck_players_max_level CHECK (max_level >= 1),
  created_at timestamptz NOT NULL,
  CONSTRAINT uk_players_issuer_subject UNIQUE (issuer, subject)
);

CREATE TABLE night_facts (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_night_facts PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_night_facts_player_id REFERENCES players (id) ON DELETE CASCADE,
  habit varchar(32) NOT NULL CONSTRAINT ck_night_facts_habit CHECK (habit = 'sleep'),
  night date NOT NULL,
  result varchar(16) NOT NULL CONSTRAINT ck_night_facts_result CHECK (result IN ('fiz', 'falhei', 'folga', 'removida')),
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_night_facts_source CHECK (source IN ('mcp', 'pwa')),
  idempotency_key varchar(64)
);

CREATE INDEX idx_night_facts_player_id_night ON night_facts (player_id, night, recorded_at);

CREATE UNIQUE INDEX uk_night_facts_player_id_idempotency_key ON night_facts (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;

CREATE TABLE pauses (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_pauses PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_pauses_player_id REFERENCES players (id) ON DELETE CASCADE,
  first_night date NOT NULL,
  last_night date NOT NULL,
  created_at timestamptz NOT NULL,
  CONSTRAINT ck_pauses_range CHECK (last_night >= first_night)
);

CREATE INDEX idx_pauses_player_id ON pauses (player_id);
