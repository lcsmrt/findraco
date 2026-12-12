# Daruma: agenda capacity Specification

**Approved**: 2026-12-12 - user: "Mas vamos seguir então com o restante." Plan history added the same day - user: "Eu gosto da parte 1 da proposta. E da parte 3." (part 2, locking past days, dropped on his objection)

## Problem Statement

The agenda's "Não cabe" almost never fires. The approved rule counts only what falls inside the awake window and
counts an overlap once, so an overloaded day still reads "livre". The walk and an edge-case agent (19 cases run through
the engine) showed it; Lucas: "Parece que era uma falha mesmo." He rejected both fixes offered - three warnings ("muito
ruído") and summing everything ("simplista") - and asked: "o sono não seria um evento igual o resto?" The day becomes a
24-hour line where every activity, sleep included, is a block; one free number answers "does it fit", and a clash shows
only where two blocks overlap.

## Goals

- [ ] An overloaded day reads "Não cabe" before it starts.
- [ ] Each day row shows one number: the free time, or how much does not fit.
- [ ] Sleep is planned like any block and its time competes with the rest.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Editing the sleep block on a screen in the app | The agenda's creation and edit screens are still the second delivery; sleep is edited through Claude like the other blocks |
| Travel or transition time between blocks | Not raised as a need; deferred idea (agenda spec) |
| Judging the recorded night against the sleep block | The night keeps its own scoring (`NightScoring`); the block only plans |
| Planned vs done comparison, the real night beside the sleep block | Lucas: "deixar o plano como uma fotografia... do dia. E depois ter como comparar com o executado de fato... mais pra frente" |
| Recording what actually happened to work and commitments, and the workout start time | The future planned-vs-done feature decides how; Lucas: "fui às 19h30" is execution, not plan |
| Creating or editing events on a screen, sleep included | Lucas chose to go on with the rest; editing stays through Claude |
| The Daruma tired on an overloaded day | Belongs to the Início stage feature (ROADMAP U8) |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| The day | Calendar day, 00:00 to 24:00 | Lucas accepted: a block that crosses midnight counts its part on each day; a day that ends at bedtime would make the free number unstable | y |
| A block across midnight | Split: each day counts and shows its own part; the block is one event, opened and edited whole | Lucas: "pode seguir" after the Friday 23:00-07:00 example | y |
| Sleep | A weekly block on every day, from the next day's wake target minus 7 h (`Rules.Sleep.durationFromMinutes`) to that wake target, with the "Sono" habit colour | Lucas: "o sono não seria um evento igual o resto?"; 7 h is the game's floor for a good night, the same bedtime the awake window used | y |
| Changing sleep | Through Claude, as a series or a single day, like any block | Same model as work: series plus overrides | y |
| The plan and the real night | The sleep block never changes from a recorded night; a night awake leaves the plan as it was | Lucas: the plan is a photograph of the day | y |
| The plan of a day | The events as they stood when the day began (00:00 in the player's zone), rebuilt from the change history | Lucas liked "a foto no começo do dia" (part 1); history makes it free |
| Change history | Every create, edit, move, cancel and removal of an event or series is kept with its moment, from this delivery on | Lucas liked part 3; history not kept now cannot be recovered |
| Editing a past day | Allowed, recorded as a change after that day | Lucas: "esqueci de editar durante o dia"; the photo keeps the original |
| Removing sleep | One day at a time, through Claude; the series cannot be removed, only its time changed | Without sleep the free time lies again | y |
| Free time | 24 h minus the time covered by timed blocks (an overlap counts once) minus untimed blocks' durations | Lucas rejected the plain sum; wall-clock time with sleep inside it makes overload visible | y |
| Today's free time | From now to midnight: time already past does not count as free | Lucas: "A partir de agora. Deve ir contando o que já passou." | y |
| A past day | No free number | Nothing left to plan on it | n |
| Overload | "Não cabe: passa <h>h<mm>" when untimed blocks' durations exceed the time left free by timed blocks | One number per row; Lucas: three warnings were "muito ruído" | y |
| Clash | Marked only where two timed blocks overlap, sleep included | Lucas accepted "um único aviso de choque"; a clash is shown, never refused (agenda MOVE) | y |
| Across the week boundary | Saturday's sleep shows on Saturday and on the next week's Sunday; each week counts only its own days | The calendar split applied to the week | y |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Sleep is a block ⭐ MVP

**User Story**: As a player, I want my sleep on the agenda like any other block, so that the time I plan to sleep is
not counted as free.

**Acceptance Criteria**:

1. The system SHALL place on every day a sleep block "Sono" from the next day's wake target minus 7 h to that wake target, using 07:00 for a day without a wake target.
2. WHEN Claude changes the sleep time as a series THEN the system SHALL apply the new start and end to every day of that series from the change on.
3. WHEN Claude changes the sleep time of one day THEN the system SHALL change only that day's sleep block.
4. The system SHALL never offer "Mover" on a sleep block.
5. WHEN Claude removes the sleep of one day THEN the system SHALL drop that day's sleep block and keep the other days'.
6. IF Claude asks to remove the sleep series THEN the system SHALL refuse it and keep every day's sleep block.
7. WHEN a night is recorded THEN the system SHALL keep that day's sleep block as planned.

**Independent Test**: With wake 07:00 every day, Friday shows "Sono 00:00-07:00"; with Saturday's wake at 06:00, Friday also shows "Sono 23:00" with "continua amanhã".

---

### P1: The day is 24 hours ⭐ MVP

**User Story**: As a player, I want each day measured over 24 hours with everything on it, so that "livre" is true.

**Acceptance Criteria**:

1. The system SHALL count a day's free time as 24 h minus the time covered by its timed blocks, sleep included, counting an overlap once, minus the durations of its untimed blocks.
2. WHEN a block crosses midnight THEN the system SHALL count on each day only the part that falls on it.
3. WHILE the day is today the system SHALL count free time only from the current time to midnight.
4. WHILE the day is past the system SHALL show no free time on its row.
5. IF a day's untimed blocks need more time than its timed blocks leave free THEN the system SHALL show on its row "Não cabe: passa <h>h<mm>" instead of the free time.
6. The system SHALL show on each day row a bar of the 24 hours filled by its blocks.
7. WHILE the day is today the system SHALL leave a done untimed block out of what it takes from the time left. (Added 2026-12-12 from Verifier finding 1)

**Independent Test**: A future Friday with Sono 00:00-07:00, Trabalho 09:00-18:00, Treino 18:30-19:40 and an untimed 30-minute Leitura reads "livre 6h20".

---

### P1: Clash ⭐ MVP

**User Story**: As a player, I want to see when two things are planned at the same time, so that I fix the plan.

**Acceptance Criteria**:

1. WHEN two timed blocks of a day overlap, sleep included, THEN the system SHALL mark that day's row with "choque".
2. WHEN two timed blocks overlap THEN the system SHALL mark both blocks as clashing on the day full screen.
3. WHILE no timed blocks of a day overlap the system SHALL show no clash mark on that day.

**Independent Test**: A Thursday with Trabalho 09:00-18:00 and Consulta 17:00-18:30 reads "choque" on its row.

---

### P1: Blocks across midnight on screen ⭐ MVP

**User Story**: As a player, I want a block that crosses midnight to read as one thing on both days, so that I do not
take it for two.

**Acceptance Criteria**:

1. The system SHALL draw the day full screen timeline from 00:00 to 24:00.
2. WHEN a block continues past midnight THEN the system SHALL show "continua amanhã" on the first day's part.
3. WHEN a block began the day before THEN the system SHALL show "vem de ontem" on the second day's part.
4. WHEN the player taps either part THEN the system SHALL show the whole block's start and end.
5. WHEN the block crosses from Saturday into Sunday THEN the system SHALL show its Sunday part on the next week's Sunday.

**Independent Test**: A Plantão Friday 22:00 to Saturday 02:00 shows on Friday 22:00-24:00 "continua amanhã" and on Saturday 00:00-02:00 "vem de ontem".

---

### P1: The plan keeps its history ⭐ MVP

**User Story**: As a player, I want the agenda to keep every change, so that one day I compare what I planned with
what I did.

**Acceptance Criteria**:

1. WHEN an event or series is created, edited, moved, cancelled or removed, by the app or by Claude, THEN the system SHALL keep a record of the change with its moment and its values before and after.
2. The system SHALL rebuild a day's plan as its events stood at 00:00 of that day in the player's time zone.
3. WHEN an event of a past day is edited THEN the system SHALL apply the edit and keep that day's plan as it stood at 00:00 of the day.
4. The system SHALL never show the history on a screen in this delivery.

**Independent Test**: Treino B planned Friday 18:30, edited on Friday at 10:00 to 19:30: Friday's plan reads 18:30, the agenda shows 19:30.

---

## Edge Cases

- WHEN a block ends exactly at 24:00 THEN the system SHALL show it on that day only.
- WHEN two sleep blocks of one day touch end to start THEN the system SHALL not mark a clash.
- IF the current time is past every block of today THEN the system SHALL show today's free time as the time left to midnight.

---

## Implicit-requirement dimensions

| Dimension | Requirement |
| --------- | ----------- |
| Input validation & bounds | Sleep times use the existing event bounds (agenda SER-05, SER-06) |
| Failure / partial-failure states | The agenda's load failure (agenda WEEK-07) is unchanged |
| State-transition integrity | SLEEP-04, SLEEP-06 |
| Data lifecycle / expiry | The change history is the player's data: account export and delete include it (existing account export and delete) |
| remaining dimensions | N/A for this scope: no new endpoint, external call or job; reads and writes use the agenda's existing ones |

---

## Differences from the source

| Approved agenda criterion | Now | Why |
| ------------------------- | --- | --- |
| WEEK-02: bar of the awake window | Bar of the 24 hours (DAY-06) | Lucas: sleep is a block like the rest |
| WEEK-03: "Não cabe" when planned exceeds the awake window | "Não cabe" when untimed blocks exceed what timed blocks leave free (DAY-05) | The walk: the old rule almost never fired |
| DAYV-01: timeline of the awake window | Timeline 00:00-24:00 (MID-01) | Sleep shows on the timeline |
| Edge case: only the part inside the awake window counts | Every block counts in full, split at midnight (DAY-01, DAY-02) | No window outside which time is ignored |

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| SLEEP-01 | P1: Sleep is a block | Design | Pending |
| SLEEP-02 | P1: Sleep is a block | Design | Pending |
| SLEEP-03 | P1: Sleep is a block | Design | Pending |
| SLEEP-04 | P1: Sleep is a block | Design | Pending |
| SLEEP-05 | P1: Sleep is a block | Design | Pending |
| SLEEP-06 | P1: Sleep is a block | Design | Pending |
| SLEEP-07 | P1: Sleep is a block | Design | Pending |
| DAY-01 | P1: The day is 24 hours | Design | Pending |
| DAY-02 | P1: The day is 24 hours | Design | Pending |
| DAY-03 | P1: The day is 24 hours | Design | Pending |
| DAY-04 | P1: The day is 24 hours | Design | Pending |
| DAY-05 | P1: The day is 24 hours | Design | Pending |
| DAY-06 | P1: The day is 24 hours | Design | Pending |
| DAY-07 | P1: The day is 24 hours | Design | Pending |
| CLASH-01 | P1: Clash | Design | Pending |
| CLASH-02 | P1: Clash | Design | Pending |
| CLASH-03 | P1: Clash | Design | Pending |
| MID-01 | P1: Blocks across midnight | Design | Pending |
| MID-02 | P1: Blocks across midnight | Design | Pending |
| MID-03 | P1: Blocks across midnight | Design | Pending |
| MID-04 | P1: Blocks across midnight | Design | Pending |
| MID-05 | P1: Blocks across midnight | Design | Pending |
| HIST-01 | P1: The plan keeps its history | Design | Pending |
| HIST-02 | P1: The plan keeps its history | Design | Pending |
| HIST-03 | P1: The plan keeps its history | Design | Pending |
| HIST-04 | P1: The plan keeps its history | Design | Pending |

**Coverage:** 26 total, 0 mapped to tasks.

---

## Sources

- `.specs/features/daruma-agenda/context.md` "Capacity revision (2026-12-12)" - the walk, the edge-case agent and Lucas's answers.
- `.specs/features/daruma-agenda/spec.md` - the approved agenda this revises.

---

## Success Criteria

- [ ] An overloaded day reads "Não cabe" before it starts.
- [ ] A day where work runs into the sleep time shows "choque".
