-- Sleep is a block like any other: the agenda gains the kind 'sono' (a series of nights, or a single night; a night
-- the player never changed has no row and is derived from the wake targets). The plan keeps its history: every
-- change to a series, an event or a habit time is one row with the row before and after it.

ALTER TABLE agenda_series DROP CONSTRAINT ck_agenda_series_kind;
ALTER TABLE agenda_series ADD CONSTRAINT ck_agenda_series_kind
  CHECK (kind IN ('trabalho', 'compromisso', 'estudo', 'lazer', 'treino', 'leitura', 'sono'));

ALTER TABLE agenda_events DROP CONSTRAINT ck_agenda_events_kind;
ALTER TABLE agenda_events ADD CONSTRAINT ck_agenda_events_kind
  CHECK (kind IN ('trabalho', 'compromisso', 'estudo', 'lazer', 'treino', 'leitura', 'sono'));

CREATE TABLE agenda_changes (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_agenda_changes PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_agenda_changes_player_id REFERENCES players (id) ON DELETE CASCADE,
  at timestamptz NOT NULL,
  entity varchar(16) NOT NULL CONSTRAINT ck_agenda_changes_entity CHECK (entity IN ('series', 'event', 'habit_time')),
  entity_key varchar(32) NOT NULL,
  before jsonb,
  after jsonb,
  CONSTRAINT ck_agenda_changes_before_after CHECK (before IS NOT NULL OR after IS NOT NULL)
);

CREATE INDEX idx_agenda_changes_player_id_at ON agenda_changes (player_id, at);

-- The history starts from the agenda as it stands: one creation per row that exists now.
INSERT INTO agenda_changes (player_id, at, entity, entity_key, before, after)
  SELECT player_id, now(), 'series', id::text, NULL, to_jsonb(s) FROM agenda_series s;

INSERT INTO agenda_changes (player_id, at, entity, entity_key, before, after)
  SELECT player_id, now(), 'event', id::text, NULL, to_jsonb(e) FROM agenda_events e;

INSERT INTO agenda_changes (player_id, at, entity, entity_key, before, after)
  SELECT player_id, now(), 'habit_time', habit, NULL, to_jsonb(h) FROM agenda_habit_times h;
