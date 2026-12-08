-- Contract step of the machines change (V4 expanded it): every set has its machine, and the per-gym base weights
-- that machines replaced are gone.

ALTER TABLE workout_sets ALTER COLUMN machine_id SET NOT NULL;

DROP TABLE gym_equipment;
