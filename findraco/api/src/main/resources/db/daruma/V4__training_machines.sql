-- Machines: a gym holds several named machines per exercise, each with its own base weight (TRR-02).
-- Expand step: additive only, so V3's data stays as it was; V5 contracts once every set has its machine.

CREATE TABLE machines (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_machines PRIMARY KEY,
  gym_id bigint NOT NULL CONSTRAINT fk_machines_gym_id REFERENCES gyms (id) ON DELETE CASCADE,
  exercise varchar(48) NOT NULL,
  name varchar(60) NOT NULL,
  base_kg numeric(6, 2) NOT NULL CONSTRAINT ck_machines_base_kg CHECK (base_kg BETWEEN 0 AND 500),
  created_at timestamptz NOT NULL
);

CREATE UNIQUE INDEX uk_machines_gym_id_exercise_name ON machines (gym_id, exercise, lower(name));

CREATE TABLE machine_equivalences (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_machine_equivalences PRIMARY KEY,
  machine_a_id bigint NOT NULL CONSTRAINT fk_machine_equivalences_machine_a_id REFERENCES machines (id) ON DELETE CASCADE,
  machine_b_id bigint NOT NULL CONSTRAINT fk_machine_equivalences_machine_b_id REFERENCES machines (id) ON DELETE CASCADE,
  load_a_kg numeric(6, 2) NOT NULL CONSTRAINT ck_machine_equivalences_load_a_kg CHECK (load_a_kg > 0 AND load_a_kg <= 1000),
  reps_a smallint NOT NULL CONSTRAINT ck_machine_equivalences_reps_a CHECK (reps_a BETWEEN 1 AND 100),
  load_b_kg numeric(6, 2) NOT NULL CONSTRAINT ck_machine_equivalences_load_b_kg CHECK (load_b_kg > 0 AND load_b_kg <= 1000),
  reps_b smallint NOT NULL CONSTRAINT ck_machine_equivalences_reps_b CHECK (reps_b BETWEEN 1 AND 100),
  recorded_at timestamptz NOT NULL,
  CONSTRAINT ck_machine_equivalences_order CHECK (machine_a_id < machine_b_id),
  CONSTRAINT uk_machine_equivalences_pair UNIQUE (machine_a_id, machine_b_id)
);

CREATE INDEX idx_machine_equivalences_machine_b_id ON machine_equivalences (machine_b_id);

ALTER TABLE workout_sets ADD COLUMN machine_id bigint CONSTRAINT fk_workout_sets_machine_id REFERENCES machines (id);
ALTER TABLE workout_sets ADD COLUMN unilateral boolean NOT NULL DEFAULT false;

CREATE INDEX idx_workout_sets_machine_id ON workout_sets (machine_id);

-- Backfill: one machine per (gym, exercise) found in the gym's equipment or in any version of any recorded session
-- (superseded and removed ones included), named after the exercise, with the stored base weight (0 when none).
WITH names (code, name) AS (VALUES
  ('AGACHAMENTO_LIVRE', 'Agachamento livre'),
  ('SUPINO_RETO_BARRA', 'Supino reto com barra'),
  ('LEVANTAMENTO_TERRA', 'Levantamento terra'),
  ('DESENVOLVIMENTO_BARRA', 'Desenvolvimento com barra'),
  ('REMADA_CURVADA_BARRA', 'Remada curvada com barra'),
  ('SUPINO_INCLINADO_HALTERES', 'Supino inclinado com halteres'),
  ('SUPINO_RETO_HALTERES', 'Supino reto com halteres'),
  ('CRUCIFIXO_MAQUINA', 'Crucifixo máquina'),
  ('PUXADA_FRONTAL', 'Puxada frontal'),
  ('REMADA_BAIXA', 'Remada baixa'),
  ('REMADA_UNILATERAL_HALTER', 'Remada unilateral com halter'),
  ('BARRA_FIXA', 'Barra fixa'),
  ('ELEVACAO_LATERAL', 'Elevação lateral'),
  ('DESENVOLVIMENTO_HALTERES', 'Desenvolvimento com halteres'),
  ('ROSCA_DIRETA', 'Rosca direta'),
  ('ROSCA_ALTERNADA', 'Rosca alternada'),
  ('TRICEPS_CORDA', 'Tríceps corda'),
  ('TRICEPS_TESTA', 'Tríceps testa'),
  ('MERGULHO', 'Mergulho'),
  ('LEG_PRESS', 'Leg press'),
  ('CADEIRA_EXTENSORA', 'Cadeira extensora'),
  ('CADEIRA_FLEXORA', 'Cadeira flexora'),
  ('MESA_FLEXORA', 'Mesa flexora'),
  ('STIFF', 'Stiff'),
  ('ELEVACAO_PELVICA', 'Elevação pélvica'),
  ('AFUNDO', 'Afundo'),
  ('PANTURRILHA_EM_PE', 'Panturrilha em pé'),
  ('ABDOMINAL_SUPRA', 'Abdominal supra'),
  ('PRANCHA', 'Prancha')
), pairs AS (
  SELECT gym_id, exercise FROM gym_equipment
  UNION
  SELECT s.gym_id, w.exercise FROM workout_sets w JOIN workout_sessions s ON s.id = w.session_id
)
INSERT INTO machines (gym_id, exercise, name, base_kg, created_at)
SELECT p.gym_id, p.exercise, COALESCE(n.name, p.exercise), COALESCE(e.base_kg, 0), now()
FROM pairs p
LEFT JOIN gym_equipment e ON e.gym_id = p.gym_id AND e.exercise = p.exercise
LEFT JOIN names n ON n.code = p.exercise;

UPDATE workout_sets w SET machine_id = m.id
FROM workout_sessions s, machines m
WHERE s.id = w.session_id AND m.gym_id = s.gym_id AND m.exercise = w.exercise;
