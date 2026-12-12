# Daruma: agenda Specification

**Approved**: 2026-12-11 - user: "Ok, exceto isso do treino. Por que não pode treinar duas vezes no dia? Tem muita gente que faz isso em. As vezes uma academia de manhã e uma corrida a noite, as vezes um grupo em um horário e outro grupo em outro horário. Não vejo problema."

## Problem Statement

Lucas overcommits: "tentar fazer o impossível" in 24 hours (formacao-habitos F14), because nothing shows how much of
the day is already taken. And a planned workout cannot be moved to another day of the week from the app: "eu não vou
treinar hoje, mas eu vou treinar amanhã. Ainda é dentro da semana, só estou reprogramando. Não consigo." The agenda
puts the day's activities (work, commitments and the scheduled habits) on a timeline with their duration, shows the
free time against the awake window, and moves a planned habit within the week. It replaces the Semana tab, and the
game week starts on Sunday, the day Lucas plans the week.

## Goals

- [ ] Each day of the week shows how much of the awake window is planned and how much is free.
- [ ] A planned workout moves to another day of the week in at most 3 taps.
- [ ] Work is entered once as a weekly series and appears on every day it repeats.
- [ ] Weekly goals, folgas, streaks and the summary count Sunday to Saturday.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Creating or editing activities on a screen in the app | Second delivery (Lucas chose the first delivery: entry through Claude) |
| Planned vs done comparison when the day closes | Second delivery |
| Custom categories and colours | "Pode ser mais pra frente e começamos com algo fixo" |
| Google Agenda integration | "futuramente... não é importante agora" |
| The Daruma tired on an overloaded day, the stage on Início | Belongs to the Início stage feature (ROADMAP U8) |
| An explicit when/where for the focus habit | Council suggestion, not decided; deferred idea |
| Travel or transition time between blocks | Not raised as a need; deferred idea |
| Reminders at an activity's time | ROADMAP U11 |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Awake window | From the day's wake target to the bedtime, which is the next day's wake target minus 7 h (`Rules.Sleep.durationFromMinutes`, the shortest good night) | The council: the free time must leave the night out, or the screen invites less sleep; 7 h is the game's own floor for a good night | y |
| Day without a wake target | 07:00 | The goals table allows a day without a target; a fixed default keeps the window defined | y |
| Workout duration from history | Mean of the last 5 sessions of that routine; 60 min with none | Lucas chose "Histórico + editável"; workouts already store minutes | y |
| Reading duration | 30 min until edited | Readings store pages, not minutes | y |
| Several workouts on one day | Allowed: a day holds any number of planned workouts, each with its own routine, time and duration; moving onto a day that already has one keeps both | Lucas: "Por que não pode treinar duas vezes no dia? ... Não vejo problema." The weekly goal already counts sessions, not days | y |
| A moved block's time | Keeps its time; a clash with another block is shown, not refused | UX lens: moving should not open a second form; overlaps stay visible | y |
| What "Mover" moves | Planned training and scheduled reading not yet done, from today to Saturday | Lucas: moving is free within the week; reading is scheduled like training | y |
| Fixed activity types | Trabalho, Compromisso, Estudo, Lazer | Lucas accepted name + type with a fixed list first | y |
| Overlapping blocks in the free time | An overlap counts once | Free time is wall-clock time | y |
| Mock on the canvas | Non-binding draft | Lucas: "ainda é rascunho" | y |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: The game week starts on Sunday ⭐ MVP

**User Story**: As a player who plans the week on Sunday, I want the week to run Sunday to Saturday so that the goals I
plan on Sunday count from that day.

**Acceptance Criteria**:

1. The system SHALL compute a game day's week as the Sunday on or before it through the Saturday after it.
2. The system SHALL count weekly habit goals, folgas earned and used, and good-week streaks over Sunday-to-Saturday weeks, under rules version 9.
3. WHEN a player's character is computed THEN the system SHALL group every past record into Sunday-to-Saturday weeks.
4. WHILE the game day is a Saturday the system SHALL show, on the agenda, the summary of the week that ends that day and the note "Domingo começa uma semana nova.".

**Independent Test**: A training goal of 2 with workouts on Sunday and Saturday of one week reads "2/2" for that week.

---

### P1: Weekly series and single activities ⭐ MVP

**User Story**: As a player, I want to enter my work once as a series and add one-off commitments by talking to
Claude, so that the agenda shows my real day without typing it every week.

**Acceptance Criteria**:

1. WHEN the player asks Claude to schedule an activity with a name, a type, a start time, a duration and one or more weekdays THEN the system SHALL store a weekly series that appears on each of those weekdays from its start date on.
2. WHEN the player asks Claude to schedule an activity on one date THEN the system SHALL store a single activity on that date.
3. WHEN the player asks Claude to change one occurrence of a series (time, duration, or cancel) THEN the system SHALL change only that date and keep the rest of the series.
4. WHEN the player asks Claude to change or end a series from a date THEN the system SHALL apply it from that date on and keep the earlier occurrences.
5. IF a scheduled activity has a duration outside 5 to 960 minutes, a start time not in 15-minute steps, or a name empty or over 60 characters THEN the system SHALL refuse it with a 422 naming the field.
6. The system SHALL accept the types Trabalho, Compromisso, Estudo and Lazer only.
7. WHEN Claude reads the agenda for a day or a week THEN the system SHALL return each block with its name, type, start, end and whether it is a series.

**Independent Test**: "Trabalho seg-sex 09:00-18:00" through Claude shows on the five weekdays of every following week.

---

### P1: Habits on the agenda ⭐ MVP

**User Story**: As a player, I want my planned workout and scheduled reading to appear at their time with a realistic
duration, so that the day shows what my habits really take.

**Acceptance Criteria**:

1. WHEN the player sets a habit's default time through Claude THEN the system SHALL place that habit's block at that time on every day it is planned or scheduled.
2. WHEN the player changes a habit block's time or duration for one date through Claude THEN the system SHALL change only that date.
3. The system SHALL give a planned workout's block the duration of the mean of the last 5 sessions of its routine, rounded to 5 minutes, or 60 minutes when the routine has no session.
4. The system SHALL give a reading block 30 minutes unless the player set another duration.
5. The system SHALL show reading on a day only when it is scheduled on that day, as a series or a single activity.
6. WHEN a habit block's duration was set by the player THEN the system SHALL use that duration instead of the history.
7. The system SHALL let a day hold more than one planned workout, each with its own routine, time and duration.

**Independent Test**: Routine B with sessions of 60, 70, 70, 80 and 70 minutes shows a 70-minute block at 18:30.

---

### P1: The agenda replaces the Semana ⭐ MVP

**User Story**: As a player, I want one row per day with how much of the day is taken, so that I see an overloaded
day before I live it.

**Acceptance Criteria**:

1. WHEN the player opens the agenda tab THEN the system SHALL show the seven days of the game week, Sunday first, one row per day, today marked.
2. The system SHALL show on each day row a bar of the awake window filled by the planned blocks and the free time as "livre <h>h<mm>".
3. IF a day's planned time exceeds its awake window THEN the system SHALL show on that row "Não cabe: passa <h>h<mm>" instead of the free time.
4. The system SHALL never take XP, maturity, energy or any value away for a planned block that was not done.
5. WHEN the player moves to the previous or the next week THEN the system SHALL show that week's rows.
6. WHILE a week has no activity and no planned habit the system SHALL show "Nada planejado. Peça ao Claude para colocar seu trabalho e seus compromissos." under the rows.
7. IF the agenda fails to load THEN the system SHALL show "Não deu para carregar a agenda." with a "Tentar de novo" button.
8. The system SHALL keep the week's habit goals ("treino 1/2", "leitura 3/5") on the agenda tab.

**Independent Test**: A Friday with 9 h of work, a 70-minute workout and 30 minutes of reading, wake 07:00 and next wake 07:00, reads "livre 6h20".

---

### P1: The day full screen ⭐ MVP

**User Story**: As a player, I want to tap a day and see it alone on a timeline, so that I focus on that day.

**Acceptance Criteria**:

1. WHEN the player taps a day row THEN the system SHALL open that day full screen with a back control, its planned and free time, and a vertical timeline of its awake window.
2. The system SHALL place each block on the timeline at its start time with its name, start and end, coloured by its type or habit.
3. The system SHALL mark a habit block as done when that habit was recorded on that day.
4. The system SHALL show the day's night, check-in, workouts and pages already recorded.
5. WHEN two blocks overlap THEN the system SHALL show both, side by side within the overlap.
6. WHEN the player uses the back control THEN the system SHALL return to the week with the same week shown.

**Independent Test**: Tapping Friday shows Trabalho 09:00-18:00, Treino B 18:30-19:40 and Leitura 22:00-22:30 in order.

---

### P1: Move a planned habit within the week ⭐ MVP

**User Story**: As a player, I want to move today's workout to tomorrow, so that I keep the week's goal without a
folga.

**Acceptance Criteria**:

1. WHEN the player uses "Mover" on a planned workout or scheduled reading not yet done THEN the system SHALL offer the days from today to Saturday other than its own.
2. WHEN the player picks a day THEN the system SHALL move the block to that day at the same time, and return to the week with the block on the new day.
3. WHEN a move succeeds THEN the system SHALL show the Daruma's reply in a dialog box: "<Hábito> <dia>, então. Combinado.".
4. WHEN the picked day already has a planned workout THEN the system SHALL keep both, each as its own block.
5. IF the block is on a past day or already done THEN the system SHALL not offer "Mover".
6. The system SHALL keep the week's goal and folgas unchanged by a move.
7. WHEN Claude moves a planned habit with the same rules THEN the system SHALL apply the same refusals.
8. WHEN the block is in a later week THEN the system SHALL offer the days of that block's own week, Sunday to Saturday, other than its own. (Added 2026-12-12 from the walk: planning happens on Sunday for the week ahead; Verifier finding 10.)

**Independent Test**: On Friday, Treino B moved to Saturday shows on Saturday at 18:30, and the goal still reads "treino 1/2".

---

## Edge Cases

- WHEN a series starts mid-week THEN the system SHALL show it from its start date only.
- IF two requests move the same block at once THEN the system SHALL apply one and refuse the other with 409.
- WHEN a block crosses the end of the awake window THEN the system SHALL count only the part inside the window as planned time.
- IF the player's time zone changes THEN the system SHALL keep each block's local start time.

---

## Implicit-requirement dimensions

| Dimension | Requirement |
| --------- | ----------- |
| Input validation & bounds | SER-05, SER-06 |
| Failure / partial-failure states | WEEK-07 |
| Idempotency / retry | Scheduling through Claude takes the idempotency key the other records use (existing pattern) |
| Auth boundaries & rate limits | A player reads and changes only their own agenda (existing player scope; outside it 404) |
| Concurrency / ordering | Edge case: concurrent moves, one refused with 409 |
| Data lifecycle / expiry | Activities are part of the player's data: export and delete include them (existing account export and delete) |
| Observability | N/A because no new external dependency or job; the existing request logging covers it |
| External-dependency failure | N/A because the agenda calls no external service |
| State-transition integrity | MOVE-04, MOVE-05 |

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| WK-01 | P1: Week starts on Sunday | Design | Pending |
| WK-02 | P1: Week starts on Sunday | Design | Pending |
| WK-03 | P1: Week starts on Sunday | Design | Pending |
| WK-04 | P1: Week starts on Sunday | Design | Pending |
| SER-01 | P1: Series and single activities | Design | Pending |
| SER-02 | P1: Series and single activities | Design | Pending |
| SER-03 | P1: Series and single activities | Design | Pending |
| SER-04 | P1: Series and single activities | Design | Pending |
| SER-05 | P1: Series and single activities | Design | Pending |
| SER-06 | P1: Series and single activities | Design | Pending |
| SER-07 | P1: Series and single activities | Design | Pending |
| HAB-01 | P1: Habits on the agenda | Design | Pending |
| HAB-02 | P1: Habits on the agenda | Design | Pending |
| HAB-03 | P1: Habits on the agenda | Design | Pending |
| HAB-04 | P1: Habits on the agenda | Design | Pending |
| HAB-05 | P1: Habits on the agenda | Design | Pending |
| HAB-06 | P1: Habits on the agenda | Design | Pending |
| HAB-07 | P1: Habits on the agenda | Design | Pending |
| WEEK-01 | P1: The agenda replaces the Semana | Design | Pending |
| WEEK-02 | P1: The agenda replaces the Semana | Design | Pending |
| WEEK-03 | P1: The agenda replaces the Semana | Design | Pending |
| WEEK-04 | P1: The agenda replaces the Semana | Design | Pending |
| WEEK-05 | P1: The agenda replaces the Semana | Design | Pending |
| WEEK-06 | P1: The agenda replaces the Semana | Design | Pending |
| WEEK-07 | P1: The agenda replaces the Semana | Design | Pending |
| WEEK-08 | P1: The agenda replaces the Semana | Design | Pending |
| DAY-01 | P1: The day full screen | Design | Pending |
| DAY-02 | P1: The day full screen | Design | Pending |
| DAY-03 | P1: The day full screen | Design | Pending |
| DAY-04 | P1: The day full screen | Design | Pending |
| DAY-05 | P1: The day full screen | Design | Pending |
| DAY-06 | P1: The day full screen | Design | Pending |
| MOVE-01 | P1: Move a planned habit | Design | Pending |
| MOVE-02 | P1: Move a planned habit | Design | Pending |
| MOVE-03 | P1: Move a planned habit | Design | Pending |
| MOVE-04 | P1: Move a planned habit | Design | Pending |
| MOVE-05 | P1: Move a planned habit | Design | Pending |
| MOVE-06 | P1: Move a planned habit | Design | Pending |
| MOVE-07 | P1: Move a planned habit | Design | Pending |
| MOVE-08 | P1: Move a planned habit | Design | Pending |

**Coverage:** 40 total, 0 mapped to tasks.

---

## Sources

- `.specs/features/daruma-agenda/context.md` - every decision, in Lucas's words, and the council.
- `.specs/features/daruma-formacao-habitos/context.md` F14 - why the agenda exists.
- `.specs/daruma/ROADMAP.md` U5, U12 - the Semana redesign and the move request.
- Canvas https://claude.ai/artifact/AYDpQbMsttdYbjdGN1LjvA, artboard "Agenda 3 · Dias com barra de tempo" - non-binding - user: "ainda é rascunho, talvez precise de uma avaliação por diferentes agentes"

---

## Success Criteria

- [ ] Lucas moves a workout to another day from the app without asking Claude.
- [ ] After entering his work once, every weekday of the following weeks shows it.
- [ ] An overloaded day reads "Não cabe" before the day starts.
