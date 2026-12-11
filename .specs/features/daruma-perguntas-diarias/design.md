# Daruma: daily questions Design

**Spec**: `.specs/features/daruma-perguntas-diarias/spec.md`
**Status**: Approved (run to deploy, user: "Pode ser.")

---

## Architecture Overview

The open questions are derived, like every other value: a pure `DailyQuestions` step in the engine computes them on
each read from the effective facts, the plans, the folgas, the negative answers and the local time. The only new
stored fact is a negative answer (append-only). Positive answers are ordinary records (night, reading, workout), so
a question closes because its record exists, and opens again if that record is removed.

```mermaid
flowchart TD
    F[sleep / workout / reading facts, day_plans, folga_uses, books] --> CI[CharacterInput]
    DA[daily_answers] -->|DailyAnswerInput| CI
    CLK[now in the player's zone] -->|localNow| CI
    CI --> DQ[DailyQuestions.open]
    DQ --> CS[CharacterState.questions]
    CS --> HR[HomeResponse.questions]
    CS --> MCP[ver_personagem narration]
    UI[Início: Perguntas panel] -->|night times| SL[POST /api/daruma/sleep]
    UI -->|pages + book| RD[POST /api/daruma/readings]
    UI -->|Treinei| REG[/treino/registrar?rotina=X&dia=D]
    UI -->|Não lembro / Não treinei / Não li| QA[POST /api/daruma/questions/answers]
    TOOL[MCP responder_pergunta] --> QA
    QA --> QS[DailyAnswerService: lock, view, 409 if not open] --> DA
```

---

## Code Reuse Analysis

| Component | Location | How to use |
| --------- | -------- | ---------- |
| Append-only fact table + repository | `V7__habit_focus.sql`, `FocusRepository` | `daily_answers`, `DailyAnswerRepository` (newest per habit and day is effective) |
| Write under lock with the engine's view | `FocusService` / `FolgaService` (`players.lockForWrite`, `characters.view`, `FactStamp.of`) | `DailyAnswerService` refuses when the question is not open |
| Refusal | `CharacterExceptions.FocusNotStableException`, `DarumaProblemType.ofSlug` | `QuestionNotOpenException`, 409, slug `question-not-open`, detail "Não há pergunta aberta para esse dia." |
| Reading write | `ReadingService.record(PlayerRef, RecordReadingCommand)` (used by `ReadingTools`) | New REST `POST /api/daruma/readings` calls it with source `pwa` |
| Night write | `SleepService.record`, `RecordSleepRequest`, `SleepTools` | `wakeFeeling` becomes optional (`@Nullable Integer`), removed from the MCP tool and the web form |
| Planned routine per day | `CharacterInput.plans` (`TrainingConfigService.plansOf`) | Workout expected on a planned day |
| Register prefill by link | web `features/training/utils/initialValues.ts` reads `?rotina=` and `?dia=` and prefills the last loads | "Treinei" navigates there |
| Night prefill | `HomeResponse.today` (`wakeTarget`, `lastSleptAt`) | Same values feed the sleep question |
| Rules versioning | `Rules.CURRENT`, `CharacterEngineGoldenTest` | `Rules.Questions(eveningFrom 18:00, inProgressDays 14)`, version 8 |
| Início panels | `features/home/components/*Panel.tsx`, `HomeView.tsx`, `useHomeService`, `home.handlers.ts` | New `QuestionsPanel` at the top |

### Integration Points

| System | Integration |
| ------ | ----------- |
| Postgres | `V8__daily_questions.sql`: `daily_answers` table; `sleep_facts.wake_feeling` drops `NOT NULL` (check stays) |
| REST contract | `HomeResponse.questions`; `POST /api/daruma/readings`; `POST /api/daruma/questions/answers`; `RecordSleepRequest.wakeFeeling` optional; `openapi.json` snapshot regenerated |
| MCP | `ver_personagem` lists questions; new `responder_pergunta`; `registrar_noite` loses `como_acordou` |

---

## Components

### Rules v8

`Rules.Questions(LocalTime eveningFrom, int inProgressDays)`: 18:00 and 14. The game-day rollover (04:00) already
lives in `Rules.Maturity.dayRollover`. A v8 golden entry equal to v7's state plus empty questions.

### CharacterInput

Gains `LocalTime localTime` (the request instant in the player's zone) and `List<DailyAnswerInput> dailyAnswers`.
`DailyAnswerInput(Habit habit, LocalDate day)`: the effective negative answers. Every constructor site passes them
(tests: noon and an empty list, so existing scenarios stay as they are).

### DailyQuestions (pure, `character.model`)

`static List<DailyQuestion> open(CharacterInput input, Map<LocalDate, NightScore> nights, Rules rules)`

- `yesterday = today - 1`. `evening = localTime >= eveningFrom || localTime < dayRollover` (the small hours belong
  to the game day that has not rolled over).
- Sleep: the expected night (`today - 1`, the night `HomeResponse.today.expectedNight` names) when no night fact for
  it, no answer `(SLEEP, night)` and no sleep folga on it.
- For `day` in `[today]` when `evening`, then `[yesterday]`:
  - Training when `plans` has `day`, no session on `day`, no answer `(TRAINING, day)`, no training folga on `day`.
  - Reading when some book is in progress on `day`, no reading on `day`, no answer `(READING, day)`, no reading
    folga on `day`.
- In progress on `day`: a reading of the book on `day - inProgressDays + 1 .. day` (inclusive) and the sum of its
  pages on days `<= day` below `totalPages`.
- Order: today's first, then yesterday's; within a day Sono, Treino, Leitura.
- A question's point expires at the end of the game day after its day; yesterday's are the oldest asked, so expiry
  is implicit (nothing before yesterday is ever asked).

`DailyQuestion(Habit habit, LocalDate day, @Nullable String routine, List<BookInput> books)`: `routine` the planned
code for training; `books` in progress for reading, most recently read first.

### HomeResponse.questions

`List<DailyQuestionResponse>`:

```json
{"habit":"reading","day":"2026-12-10","when":"ontem","routine":null,
 "books":[{"id":1,"title":"O Engenheiro..."}],"slept":null,"woke":null}
```

- `when`: `"hoje"` or `"ontem"`.
- Sleep: `slept` = `today.lastSleptAt` (the last recorded bedtime), `woke` = the wake target, or the last recorded
  wake time when no target; both `HH:mm`, null when unknown.
- Training: `routine` = `{code, name}`.

### DailyAnswerService + controller

- `POST /api/daruma/questions/answers` `{habit: "sleep"|"training"|"reading", day: "YYYY-MM-DD", idempotencyKey?}`
  → 200 `{habit, day}`; 409 `question-not-open` when `DailyQuestions.open` of the locked view has no such question;
  400 on an unknown habit.
- `daily_answers(id, player_id, entry_key, recorded_at, time_zone, schema_version, rules_version, source,
  idempotency_key, habit, day)`, `entry_key` = `habit:day`; index `(player_id, day)`.

### Reading REST

`POST /api/daruma/readings` `{bookId, pages 1..2000, day?, key?}` → `ReadingRecordedResponse` (existing), through
`ReadingService.record` with source `pwa`. Errors are the ones `ReadingService` already raises (book not found 404).

### Sleep without "como acordou"

`RecordSleepRequest.wakeFeeling` and `RecordSleepCommand.wakeFeeling` become `@Nullable Integer` (bounded 1-5 when
present); the repository writes null. `SleepTools.registrar_noite` drops `como_acordou`. Responses that echo the
night keep the field nullable.

### MCP

- `ver_personagem`: the response carries `questions`; the narration adds "Perguntas abertas: Sono da noite de
  10/12; Leitura de ontem." or "Nenhuma pergunta aberta.".
- `responder_pergunta(habito: sono|treino|leitura, dia: AAAA-MM-DD)`: records the negative answer; narration
  "Pergunta de <hábito> de <dd/mm> fechada.".

### Web

- `api/dtos.ts`: `DailyQuestionResponse`, `HomeResponse.questions`; `RecordSleepRequest.wakeFeeling` removed.
- `useQuestionService` (`answerQuestion`), `useReadingService` (`recordReading`), each with MSW handlers; both
  invalidate the home query on success.
- `features/home/components/QuestionsPanel.tsx`: one row per question, label "<Hábito> · ontem|hoje".
  - Sleep: two time inputs prefilled from `slept`/`woke`, "Confirmar" (calls the sleep service) and "Não lembro".
  - Reading: pages input, book select (first selected), "Confirmar" and "Não li"; empty or >2000 shows "Informe as
    páginas lidas." and sends nothing.
  - Training: "Treinei" (link to `/treino/registrar?rotina=<code>&dia=<day>`) and "Não treinei".
- `HomeView` renders the panel first when `questions` is non-empty.
- Night form: the "Como acordou" field and its validation go away.
- `package.json` `0.2.0-beta.8`.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Answering a question already closed (double tap, Claude after the panel) | 409 `question-not-open` | Toast with the problem copy; the panel refreshes |
| Reading of a removed book | Existing 404 from `ReadingService` | Toast |
| Pages out of bounds | Client: inline message, no request; server: 400 | Message under the field |
| Network failure on any answer | Existing mutation error toast; inputs keep their values | Retry |

---

## Risks & Concerns

| Concern | Location | Impact | Mitigation |
| ------- | -------- | ------ | ---------- |
| `CharacterInput` constructor grows again (17 sites) | `CharacterInput.java`, tests | Wide mechanical diff | Tests keep a single builder helper where one exists; worker updates every site in T2 |
| Home p95 budget is tight on CI (309-315 ms before #85) | `CharacterPerformanceIT` | Deploy blocked again | `DailyQuestions` only looks at two days and indexes readings by book once; no new query besides `daily_answers` (indexed) |
| Night form tests and stories assert the wake feeling | `NightFormPage.test.tsx`, stories | Break | Updated in T9 |

---

## Tech Decisions

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Where questions are computed | Engine (pure), not the controller | Rules that change what the user sees run in a tested layer; removal re-opening comes for free |
| Local time in the engine input | `localTime` on `CharacterInput` | The engine already gets `today`; the evening rule needs the hour |
| Negative answers table | New `daily_answers`, not `condition_answers` | Different meaning; condition answers feed conditions |
| Reading REST endpoint in `reading.controller` | New controller over the existing service | The web had no way to record a reading |
