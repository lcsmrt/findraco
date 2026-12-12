# Daruma: agenda capacity Design

**Spec**: `.specs/features/daruma-agenda-capacidade/spec.md`
**Builds on**: `.specs/features/daruma-agenda/design.md` (series, overrides, `AgendaEngine`, `DayAgenda`).

## AD-1 Sleep: derived by default, stored only when changed

- A night belongs to the day it starts (as `NightClock` nights do). The sleep block of day D starts at
  `wake(D+1) - Rules.Sleep.durationFromMinutes` (07:00 without a target) and lasts that long; with wake 07:00 it
  runs 00:00-07:00 of D+1.
- No row while the player never changed sleep: the engine derives it from the wake targets, so a new wake goal moves
  the sleep with it.
- A change is stored with the existing model and a new kind `sono`: a series (`agenda_series`, weekdays = the nights'
  start days) or a single on one night (`agenda_events`, `series_id` null). Precedence for night D: single (a
  cancelled single = no sleep that night) > `sono` series covering D > derived.
- Two tools: `horario_sono` (`dormir` HH:mm, `duracao_min`, `dias_semana` from a date | `dia`) and `remover_sono`
  (`dia`). `remover_evento` on a `sono` series answers 422 `sleep-series-required`. Sleep blocks are never movable.
- Rejected: materialising a sleep series per player at migration - it would freeze today's wake goals and need a sync
  when a goal changes.

## AD-2 The 24-hour day and blocks across midnight

- `AgendaEngine.day` lays out minute 0-1440 of D. Its pieces: the occurrences of D clipped to `[0, 1440)` and the
  occurrences of D-1 whose end passes 1440, shifted by -1440. Each piece carries `continuesNext`, `fromPrevious` and
  the whole block's `fullStart`/`fullEnd` (date-time).
- `free = 1440 - union(timed pieces) - sum(untimed durations)`; today: the union and the 1440 are taken from the
  current minute on (`AgendaDayFacts.now`); a past day: `freeMinutes = null`. `overMinutes = max(0, -free)`;
  `freeMinutes = max(0, free)`.
- Clash: two timed pieces of D overlap by at least one minute (touching end-to-start is not a clash); the day and
  both blocks carry `clash`.
- The week response loads D-1 of the first day, so Sunday shows Saturday's sleep from the week before.
- `DayAgenda` drops `windowStart/windowEnd`; the web bar and timeline run 00:00-24:00.

## AD-3 Change history

- New table `agenda_changes (id, player_id, at timestamptz, entity 'series'|'event'|'habit_time', entity_key,
  before jsonb, after jsonb)`, indexed `(player_id, at)`. `AgendaRepository` writes one row in the same statement
  batch as every insert, update, cancel and delete, from the row read before and after (`before` null on create,
  `after` null on delete).
- V11 seeds one create change per existing series, event and habit time at migration time, so the rebuild starts
  from today's state.
- `AgendaHistory.planAt(Instant)` rebuilds an `AgendaInput` from the last `after` per entity at or before the
  instant; the plan of day D is `AgendaEngine.occurrences(planAt(D 00:00 in the player's zone), D)`. No endpoint or
  screen reads it yet (HIST-04); an IT and the account export cover it.
- Rejected: a database trigger - the repository already owns every write, and a trigger hides the rule from the
  tests' layer.

## Contract

- `DayAgendaResponse`: `plannedMinutes`, `freeMinutes` (nullable), `overMinutes`, `clash`, `blocks`.
- `AgendaBlockResponse` adds `clash`, `continuesNext`, `fromPrevious`, `fullStart`, `fullEnd`; `type` gains `Sono`,
  `habit` gains `sleep`.
- OpenAPI snapshot regenerated in the task that changes it.

## Web

- `agendaLayout.ts`: minutes to the 24-hour bar and timeline; labels "continua amanhã", "vem de ontem".
- `AgendaWeek` row: the 24-hour bar, "livre <h>h<mm>" or "Não cabe: passa <h>h<mm>", "choque"; nothing for a past day.
- `DayView`: timeline 00:00-24:00, clash outline on both blocks, the labels, a tapped part shows the whole block's
  start and end.
- Copy in Portuguese, as in the agenda.
