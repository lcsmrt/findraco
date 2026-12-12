-- Rules v9 moved the week start from Monday to Sunday. A targets row recorded before that and effective on a Monday
-- meant "from that week"; left on Monday it now starts mid-week and the week's Sunday keeps the old target.
UPDATE player_settings
SET effective_from = effective_from - 1
WHERE extract(isodow FROM effective_from) = 1
  AND recorded_at < timestamptz '2026-12-12 00:00-03';
