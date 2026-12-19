-- A set entry can be a warm-up: it is kept and shown, and left out of strength, records and suggestions. Every set
-- recorded before this column existed is a working set.

ALTER TABLE workout_sets ADD COLUMN warmup boolean NOT NULL DEFAULT false;
