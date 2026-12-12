-- Dumbbell exercises default to "por lado": every stored set of one that was recorded without it becomes per side,
-- so its line joins the per-side sets of the same exercise. The session shape 1 had no unilateral mark and the
-- repository read its sets as bilateral whatever the column said; the column is now the only truth, so a set of
-- another exercise in such a session is set to bilateral explicitly (it already is: the column defaulted to false).

UPDATE workout_sets SET unilateral = true
WHERE exercise IN ('SUPINO_INCLINADO_HALTERES', 'SUPINO_RETO_HALTERES', 'REMADA_UNILATERAL_HALTER', 'ELEVACAO_LATERAL',
                   'DESENVOLVIMENTO_HALTERES', 'ROSCA_ALTERNADA', 'AFUNDO', 'ROSCA_MARTELO', 'ROSCA_DIRETA_HALTERES')
  AND NOT unilateral;

UPDATE workout_sets w SET unilateral = false
FROM workout_sessions s
WHERE s.id = w.session_id AND s.schema_version = 1 AND w.unilateral
  AND w.exercise NOT IN ('SUPINO_INCLINADO_HALTERES', 'SUPINO_RETO_HALTERES', 'REMADA_UNILATERAL_HALTER',
                         'ELEVACAO_LATERAL', 'DESENVOLVIMENTO_HALTERES', 'ROSCA_ALTERNADA', 'AFUNDO', 'ROSCA_MARTELO',
                         'ROSCA_DIRETA_HALTERES');
