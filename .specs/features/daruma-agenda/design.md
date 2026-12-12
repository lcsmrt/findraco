# Daruma: agenda Design

**Spec**: `.specs/features/daruma-agenda/spec.md`
**Status**: Approved

---

## Architecture Overview

Everything on the agenda is an event (Lucas: "tudo ser evento... um evento poderia ou não referenciar um hábito").
A weekly **series** repeats on chosen weekdays; an **event row** is either a single activity (no series) or an
**override** of one occurrence of a series (moved, retimed or cancelled). The training plan (`day_plans`) migrates
into single training events, and the engine reads the planned routines from the agenda. A pure `AgendaEngine`
expands series, applies overrides and lays each day out: blocks, the awake window, planned and free minutes,
done marks and overlap lanes. The week starts on Sunday through `Rules.week.start` (v9).

```mermaid
flowchart TD
    S[agenda_series] --> AI[AgendaInput]
    E[agenda_events: singles + overrides] --> AI
    HD[agenda_habit_times] --> AI
    AI --> CI[CharacterInput]
    CI --> AE[AgendaEngine.week]
    CI --> PL[plans = training events per day]
    PL --> WE[WeekEngine / DailyQuestions / Suggestions]
    AE --> WR[WeekResponse.days.agenda]
    WR --> UI[Agenda tab: day rows -> day full screen]
    UI -->|Mover| MV[POST /api/daruma/agenda/moves]
    MCP[agendar / editar_evento / remover_evento / horario_habito / mover_habito / planejar_semana] --> AS[AgendaService]
    MV --> AS
    AS -->|lock, view, rules| S
    AS --> E
```

---

## Code Reuse Analysis

| Component | Location | How to use |
| --------- | -------- | ---------- |
| Write under lock with the engine's view | `FocusService`, `DailyAnswerService` (`players.lockForWrite`, `characters.view`) | `AgendaService` validates moves against the locked view |
| Planned routines | `TrainingConfigService.plansOf`, `CharacterInput.plans` | `plans` becomes `Map<LocalDate, List<String>>`, read from the agenda |
| Week payload and page | `WeekResponse`, `features/week/*` (`WeekPage`, `WeekNav`, `SummaryPanel`) | Days gain the agenda layout; `AgendaPanel` and `weekGrid` are replaced |
| Week math | `WeekEngine.mondayOf`, `NightClock.weekOf` | Become `weekStartOf(day, rules)` with Sunday |
| Rules versioning + golden | `Rules.CURRENT`, `CharacterEngineGoldenTest` | `Rules.Week(start SUNDAY)`, `Rules.Agenda(...)`, version 9 |
| Refusal | `CharacterExceptions`, `DarumaProblemType.ofSlug` | `AgendaExceptions` (`event-not-found` 404, `move-not-allowed` 409) |
| MCP tools and narration | `TrainingTools`, `DarumaNarration`, `DarumaToolSet` | New `AgendaTools`; `planejar_semana` writes training events |
| Account export/delete | `AccountExportRepository` | Include the new tables |
| Web service + MSW | `useWeekService`, `week.handlers.ts` | `useMoveEvent` + handler |

### Integration Points

| System | Integration |
| ------ | ----------- |
| Postgres | `V9__agenda.sql`: `agenda_series`, `agenda_events`, `agenda_habit_times`; `day_plans` rows copied into `agenda_events` (kind `treino`), then `day_plans` dropped |
| REST | `GET /api/daruma/week` days carry `agenda`; `POST /api/daruma/agenda/moves`; `openapi.json` regenerated |
| MCP | New tools below; `ver_semana` narrates the blocks; `planejar_semana` accepts several routines per day |

---

## Components

### Rules v9

- `Rules.Week(DayOfWeek start)` = SUNDAY. `WeekEngine.weekStartOf(day, rules)` replaces `mondayOf`; every caller
  (`CharacterEngine`, `MaturityEngine`, `HomeResponse`, `WeekResponse`, `SleepFeedbackService`, `NightClock`) passes the
  rules. `NightClock` closes a night's week at 23:59 of the day after the week's last day (Sunday).
- `Rules.Agenda(int historySessions 5, int defaultWorkoutMinutes 60, int defaultReadingMinutes 30, LocalTime
  defaultWake 07:00, int minuteStep 15, int minDuration 5, int maxDuration 960)`; the bedtime uses
  `Rules.Sleep.durationFromMinutes` (420).
- The summary shows on the week's last day (Saturday) with "Domingo começa uma semana nova."
- Golden: a v9 entry; past weeks regroup Sunday to Saturday.

### Data model

```sql
agenda_series(id, player_id, title varchar(60), kind, routine_code varchar(8) null,
  weekdays smallint /* bit 0 = Sunday .. bit 6 = Saturday */, start_time time null,
  duration_minutes smallint null, starts_on date, ends_on date null, version)
agenda_events(id, player_id, series_id null -> agenda_series, original_day date null,
  day date, title, kind, routine_code null, start_time time null, duration_minutes smallint null,
  cancelled boolean, version)
agenda_habit_times(player_id, habit, start_time time, duration_minutes smallint null, PK(player_id, habit))
```

- `kind` in `trabalho`, `compromisso`, `estudo`, `lazer`, `treino`, `leitura` (check constraint); `routine_code` only
  for `treino`; `duration_minutes` null on a habit means "from history / default".
- Override: `series_id` + `original_day` identify the occurrence it replaces (unique per pair); `cancelled` hides it.
- Single: `series_id` null.
- Ending a series from a date sets `ends_on`; changing a series from a date ends it the day before and starts a new
  one (earlier occurrences keep the old values: SER-04).

### AgendaInput (on CharacterInput)

`List<SeriesInput> series, List<EventInput> events, Map<Habit, HabitTime> habitTimes`. `plans` is derived from it
(training occurrences per day, routines in start order) by `AgendaEngine.plans(...)`, so every current reader of
plans keeps working with the new list type.

### AgendaEngine (pure, `character.model`)

- `List<Block> occurrences(AgendaInput, LocalDate day)`: series active on the weekday within `starts_on..ends_on`,
  minus overridden/cancelled, plus overrides moved onto `day`, plus singles; habit blocks without their own time take
  `habitTimes`; a habit block still without time is **untimed** (shown in a "Sem horário" strip, counted in planned
  time).
- Duration: explicit, else for `treino` the mean of the routine's last `historySessions` sessions rounded to 5, else
  the default; `leitura` 30.
- `DayAgenda day(...)`: window = wake target of the day (default 07:00) to next day's wake target minus 420 min;
  planned = union of timed intervals clipped to the window + untimed durations; free = window - planned; over =
  planned - window when positive.
- Done: the n-th training block of a day (start order) is done when the day has at least n sessions; reading done
  when the day has a reading.
- Movable: habit block, not done, day between today and the week's last day.
- Lanes: overlapping timed blocks get lane index and lane count (greedy by start).

### AgendaService + controller

- `POST /api/daruma/agenda/moves {ref: {eventId?|seriesId+day}, toDay}` → the updated day pair; under the player lock,
  refused 409 `move-not-allowed` "Esse bloco não pode ser movido para esse dia." when not movable or `toDay` outside
  today..week end or equal to its day; 404 `event-not-found`. A series occurrence move writes an override; a single
  updates its `day` (optimistic `version`; a concurrent move gets 409).
- Methods used by MCP: `schedule(series|single)`, `editOccurrence`, `editSeriesFrom`, `remove`, `setHabitTime`,
  `move`, `planTraining(day, routines)`.

### MCP (`AgendaTools`)

- `agendar(nome, tipo, inicio HH:mm, duracao_min, dias_semana[]? | dia?)`, `editar_evento(ref, dia, novo_inicio?,
  nova_duracao?, cancelar?, a_partir_de?)`, `remover_evento(ref, a_partir_de?)`, `horario_habito(habito, inicio,
  duracao_min?)`, `mover_habito(ref, para)`; `planejar_semana` dias `{dia, rotina}` repeatable per day (null clears
  that day's training); `ver_semana` narration lists each day's blocks and free time.

### Web

- `features/week` becomes the agenda tab (label "Agenda", same route); `WeekView` renders `AgendaWeek` (day rows:
  label, bar of the window with block segments, "livre"/"Não cabe"), goals and summary below.
- `DayView` (full screen inside the page, back control): planned/free, untimed strip, timeline with blocks by lanes,
  done marks, the day's records; "Mover" opens `MoveSheet` (days offered by the API's movable range) →
  `useMoveEvent` → `DialogBox` with "<Hábito> <dia>, então. Combinado.".
- Copy in `copy/pt-BR.ts`; version bump.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Move not allowed / stale | 409 `move-not-allowed` | Toast with the problem copy; the week refreshes |
| Event gone | 404 `event-not-found` | Toast; refresh |
| Invalid schedule via Claude | 422 field errors | Claude relays the field |
| Agenda fails to load | Existing query error | "Não deu para carregar a agenda." + "Tentar de novo" |

---

## Risks & Concerns

| Concern | Location | Impact | Mitigation |
| ------- | -------- | ------ | ---------- |
| Week start touches every weekly count | `WeekEngine`, `MaturityEngine`, `NightClock`, responses, narration ("seg" first) | Wrong streaks/folgas | One `weekStartOf` through rules; golden v9; ITs for a Sunday-to-Saturday goal and the summary on Saturday |
| `plans` type change | `DailyQuestions`, `Suggestions`, `HomeResponse`, `WeekResponse`, tests | Wide diff | One task, mechanical; the first routine keeps today's single-routine uses |
| Migrating `day_plans` | `V9` | Lost plans | Copy in the same migration; `MigrationsIT` asserts a planned day survives |
| Home p95 budget (`CharacterPerformanceIT`) | engine | Deploy blocked | Expansion only for the requested week and the home day; sessions indexed by routine once |
| Untimed habit blocks | spec silent | A planned day without a habit time | "Sem horário" strip, counted in planned time; Claude sets the habit time |

---

## Tech Decisions

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| One event model | Series + event rows (singles and overrides) | Lucas's choice; one rule set for move, edit-one, overlap |
| Where layout runs | `AgendaEngine` (pure, unit tested) | Counting and free time are rules (SKILL: where rules run) |
| Agenda endpoint | Extend `WeekResponse` | The agenda replaces the Semana; one read for the tab |
| Series change from a date | Split into two series | Keeps earlier occurrences exact without per-date copies |
