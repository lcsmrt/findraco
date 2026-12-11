# Daruma Perguntas Diárias Tasks

**Approved**: 2026-12-11 - user: "Pode ser." (run to deploy without further stops, as in the previous feature: "pode seguir até o final")

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-perguntas-diarias/spec.md` (approved 2026-12-11)
**Design**: `.specs/features/daruma-perguntas-diarias/design.md`
**Status**: Done
**Build**: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd daruma/web && pnpm lint && pnpm build
**Run daruma**: cd daruma/web && pnpm exec vitest run --project=unit --reporter=verbose

**Proofs:**

- Backend proofs are lone Maven commands that each select one test method, in the exact
  `-Dtest='Class#method'` / `-Dit.test='Class#method'` form, so `check_proofs.py` reuses fresh reports and batches
  them. Surefire and failsafe fail when the filter selects nothing.
- daruma-web proofs read the `Run daruma` output: `✓ <describe> > <it>`.
- The class and method names, and the `describe`/`it` texts, are the ones the Checks name. A worker that renames
  one, or finds the reporter prints another shape, updates its check in the same commit.
- Several checks may cite the same test when it asserts each of their claims.

**Constraints:**

- Machine limits: 7.5 GB RAM. Never run two test runners at once. Wait for one run to end before the next.
- Never push. Never touch `main`. Branch `feat/daruma-perguntas-diarias`.
- Never stage `.specs/features/movement-review/`, `.specs/features/neutral-categories/`, `.specs/LESSONS.md`,
  `.specs/lessons.json`.
- Lean tests (user): only the tests the Checks name, plus existing tests the change breaks, which are updated.
- No `@SuppressWarnings`, `eslint-disable`, `@ts-ignore`.
- `CharacterPerformanceIT` (home p95 < 300 ms over ten years) must stay green with margin: no per-session or
  per-night scan in `DailyQuestions`.

**Resolved in design (no product question left):** the hours (18:00, rollover 04:00), the 14-day in-progress window,
the response shapes, the routes, the copy.

---

## Test Coverage Matrix

> Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, `daruma-maturidade-habitos/tasks.md` (Daruma's matrix). Lean testing (user preference).

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma pure logic (`character.model`) | unit (`*Test`, no Spring) | 1:1 to the criteria the Checks assign; a golden entry per rules version | `daruma/api/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma repositories, endpoints, MCP tools, responses | integration (`*IT`, `AbstractDarumaIT`) | One IT per rule the Checks assign: status, problem `type`, body fields, narration text | `daruma/api/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Migration | integration (existing `DarumaMigrationsIT`) | Applies on a clean database | `DarumaMigrationsIT` | Build |
| Contract snapshot | integration (existing) | Regenerated in the task that changes the contract | `DarumaOpenApiSnapshotIT` | `-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true` |
| daruma-web service hooks | unit (existing pattern `use*Service.test.ts`) | The mutation's request and invalidation | `daruma/web/src/api/services/*.test.ts` | Run daruma |
| daruma-web containers (pages) and the components they render | flow (`renderWithProviders`, MSW only) | The page decisions the Checks assign | `daruma/web/src/**/*Page.test.tsx` | Run daruma |
| daruma-web presentational components | story per state (existing pattern) | One story per question kind | `daruma/web/src/**/*.stories.tsx` | `pnpm test` (storybook project) |
| Copy, DTO types, records, package version | none | build gate | - | Build |

## Gate Check Commands

> Gate policy (user): per task, only the tests of the files it touched (quick). The whole suite once at the end of each phase (build). One runner at a time.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; daruma-web: `cd daruma/web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Full | n/a - folded into Build | - |
| Build | Last task of each phase | Phase 1: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; phase 2: `cd daruma/web && pnpm lint && pnpm build && pnpm test` |

---

## Execution Plan

**Batches** (one worker per batch, whole phases, in sequence):

| Batch | Phases | Tasks | Model | Why |
| ----- | ------ | ----- | ----- | --- |
| B1 | 1 | T1-T6 | Sonnet | Backend; rules, shapes and routes fixed in design |
| B2 | 2 | T7-T11 | Sonnet | daruma-web follows the contract, plus the release |
| Verifier | - | after T11 | Opus | Author ≠ verifier |

### Phase 1: Questions, answers and records in the backend

**Tier**: core

```
T1 → T2 → T3 → T4 → T5 → T6
```

### Phase 2: The Perguntas panel in daruma-web

**Tier**: mechanical

```
T7 → T8 → T9 → T10 → T11
```

---

## Task Breakdown

### T1: DailyQuestions in the engine

**What**: `Rules.Questions` (18:00, 14) in rules v8 with its golden entry; `CharacterInput` gains `LocalTime localTime`
and `List<DailyAnswerInput> dailyAnswers` (every constructor site: noon and an empty list); pure
`DailyQuestions.open` per design; `CharacterState.questions`. Unit tests C1-C9.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/DailyQuestions.java` (and `Rules`, `CharacterInput`, `DailyAnswerInput`, `DailyQuestion`, `CharacterEngine`, `CharacterState`, constructor sites)
**Depends on**: None
**Reuses**: `WeekEngine` folga inputs, `CharacterInput.plans`, `BookInput`
**Requirement**: PER-01, PER-02, PER-09

**Done when**:

- [x] C1-C9 green; `CharacterEngineGoldenTest` has a v8 entry and passes

**Tests**: unit
**Gate**: quick

---

### T2: Questions on Início and the answers table

**What**: `V8__daily_questions.sql` (`daily_answers`; `sleep_facts.wake_feeling` nullable); `DailyAnswerRepository`
(effective = newest per habit and day); `CharacterService.load` passes the answers and the local time;
`HomeResponse.questions` per design (`when`, `slept`, `woke`, `routine`, `books`). `DailyQuestionsIT` with C10, C11,
C12. OpenAPI snapshot regenerated.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/response/HomeResponse.java` (and the migration, `DailyAnswerRepository`, `DailyQuestionResponse`, `CharacterService`)
**Depends on**: T1
**Reuses**: `V7__habit_focus.sql`, `FocusRepository`, `HomeResponse.today`
**Requirement**: PER-03, PER-04, PER-09

**Done when**:

- [x] C10, C11, C12 green; `DarumaMigrationsIT` and `DarumaOpenApiSnapshotIT` green

**Tests**: integration
**Gate**: quick

---

### T3: A night without "como acordou"

**What**: `RecordSleepRequest.wakeFeeling` and `RecordSleepCommand.wakeFeeling` become optional `Integer` (1-5 when
present); the repository writes null; `registrar_noite` drops `como_acordou`. `SleepRecordIT` C13; `DarumaMcpToolsIT` C14.
Snapshot regenerated.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/sleep/request/RecordSleepRequest.java` (and the command, `SleepService`, `SleepFactRepository`, `SleepTools`)
**Depends on**: T2
**Reuses**: `SleepService.record`
**Requirement**: PER-04, PER-08

**Done when**:

- [x] C13, C14 green; existing sleep tests updated and green

**Tests**: integration
**Gate**: quick

---

### T4: Reading through REST

**What**: `ReadingController` + `ReadingRoutes` with `POST /api/daruma/readings` `{bookId, pages 1..2000, day?, key?}`
→ `ReadingRecordedResponse` through `ReadingService.record` (source `pwa`). `ReadingRecordIT` C15. Snapshot regenerated;
role/auth like the other Daruma endpoints.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/reading/controller/ReadingController.java` (and `ReadingRoutes`, `RecordReadingRequest`)
**Depends on**: T3
**Reuses**: `ReadingService.record`, `SleepController` shape
**Requirement**: PER-05

**Done when**:

- [x] C15 green

**Tests**: integration
**Gate**: quick

---

### T5: Negative answers

**What**: `DailyAnswerService` (lock, view, refuse with `QuestionNotOpenException` 409 `question-not-open` "Não há
pergunta aberta para esse dia.", else insert) and `POST /api/daruma/questions/answers`. `DailyQuestionsIT` C16, C17,
C18, C19. Snapshot regenerated.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/service/DailyAnswerService.java` (and the controller, request, exception, routes)
**Depends on**: T4
**Reuses**: `FocusService`, `CharacterExceptions`
**Requirement**: PER-07, PER-08, PER-09

**Done when**:

- [x] C16-C19 green

**Tests**: integration
**Gate**: quick

---

### T6: Questions through Claude

**What**: `ver_personagem` carries `questions` and narrates them ("Perguntas abertas: ..." / "Nenhuma pergunta
aberta."); new tool `responder_pergunta(habito, dia)` over `DailyAnswerService`, narration "Pergunta de <hábito> de
<dd/mm> fechada.". `DarumaMcpToolsIT` C20, C21.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/mcp/tool/DarumaCharacterTools.java` (and `DarumaNarration`)
**Depends on**: T5
**Reuses**: `focar_habito` in `FocusTools`
**Requirement**: PER-08

**Done when**:

- [x] C20, C21 green; full `./mvnw -B verify` green (phase build), `CharacterPerformanceIT` included

**Tests**: integration
**Gate**: build

---

### T7: Web services and types

**What**: `dtos.ts` (`DailyQuestionResponse`, `HomeResponse.questions`, `RecordReadingRequest`, `wakeFeeling`
removed from the sleep request); `useQuestionService` and `useReadingService` with MSW handlers, both invalidating the
home query; `home.handlers.ts` scenarios with questions. Service tests C22.
**Where**: `daruma/web/src/api/services/useQuestionService.ts` (and `useReadingService.ts`, their handlers and tests, `dtos.ts`)
**Depends on**: None (phase 1 done)
**Reuses**: `useFocusService`, `focus.handlers.ts`
**Requirement**: PER-05, PER-07

**Done when**:

- [x] C22 green

**Tests**: unit
**Gate**: quick

---

### T8: Night form without "como acordou"

**What**: Remove the field, its schema rule and copy from `nightForm.ts` / `NightFormView.tsx`; the page sends night,
slept and woke. `NightFormPage.test.tsx` C23; stories updated.
**Where**: `daruma/web/src/features/sleep/nightForm.ts` (and `NightFormView.tsx`, the test)
**Depends on**: T7
**Reuses**: -
**Requirement**: PER-04

**Done when**:

- [x] C23 green

**Tests**: unit
**Gate**: quick

---

### T9: QuestionsPanel

**What**: `features/home/components/QuestionsPanel.tsx` per design (sleep times + Confirmar/Não lembro; reading
pages + book select + Confirmar/Não li with "Informe as páginas lidas."; training Treinei link/Não treinei), with a
story per question kind and the empty case absent.
**Where**: `daruma/web/src/features/home/components/QuestionsPanel.tsx` (and its story)
**Depends on**: T8
**Reuses**: `HabitsPanel`, `FormField`, existing time and number inputs
**Requirement**: PER-03, PER-04, PER-05, PER-06

**Done when**:

- [x] Stories render; lint green

**Tests**: unit
**Gate**: quick

---

### T10: Início wiring

**What**: `HomeView` renders `QuestionsPanel` first when `questions` is non-empty, wired to the sleep, reading and
question services and to the register link. `HomePage.test.tsx` C24-C32.
**Where**: `daruma/web/src/features/home/HomePage.tsx` (and `HomeView.tsx`, the test)
**Depends on**: T9
**Reuses**: `useHomeService`, `useSleepService`
**Requirement**: PER-03, PER-04, PER-05, PER-06, PER-07

**Done when**:

- [x] C24-C32 green

**Tests**: unit
**Gate**: quick

---

### T11: Release

**What**: `daruma/web/package.json` to `0.2.0-beta.8` in its own `chore(release): 0.2.0-beta.8` commit.
**Where**: `daruma/web/package.json`
**Depends on**: T10
**Reuses**: -
**Requirement**: PER-03

**Done when**:

- [x] Phase build green: `pnpm lint && pnpm build && pnpm test`

**Tests**: none
**Gate**: build

---

## Checks

**C1** - The expected night with no record and no answer is asked (PER-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DailyQuestionsTest#asksAboutTheExpectedNightWhenItHasNoRecord' -Dsurefire.failIfNoSpecifiedTests=true

**C2** - Yesterday with a planned routine and no workout is asked, with the routine code (PER-01, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DailyQuestionsTest#asksAboutYesterdaysPlannedWorkout' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - Yesterday with a book in progress and no reading is asked, the most recently read book first (PER-01, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DailyQuestionsTest#asksAboutYesterdaysReadingWithTheLastReadBookFirst' -Dsurefire.failIfNoSpecifiedTests=true

**C4** - No workout question on an unplanned day, no reading question without a book in progress (PER-01, AC 6)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DailyQuestionsTest#asksNothingThatWasNotExpected' -Dsurefire.failIfNoSpecifiedTests=true

**C5** - A book is in progress only with a reading in the last 14 days and pages below its total (15 days ago, or finished, is not) (PER-01, AC 7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DailyQuestionsTest#aBookIsInProgressWithinFourteenDaysAndBelowItsTotal' -Dsurefire.failIfNoSpecifiedTests=true

**C6** - Today's workout and reading are asked at 18:00 and at 02:00 of the same game day, not at 17:59; today's come before yesterday's (PER-02, AC 4-5; PER-03, AC 9 order)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DailyQuestionsTest#asksAboutTodayFromEighteenUntilTheRollover' -Dsurefire.failIfNoSpecifiedTests=true

**C7** - Rules v8 holds 18:00 and 14 days; the golden v8 entry passes (PER-02, AC 8)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#goldenValuesUnderRulesV8' -Dsurefire.failIfNoSpecifiedTests=true

**C8** - A record, a negative answer or a folga on the habit and day closes the question; nothing before yesterday is asked (PER-07, AC 10; PER-09)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DailyQuestionsTest#aRecordAnAnswerOrAFolgaClosesTheQuestion' -Dsurefire.failIfNoSpecifiedTests=true

**C9** - With no record of any kind, only the night is asked (PER-09)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DailyQuestionsTest#aNewPlayerIsAskedOnlyAboutTheNight' -Dsurefire.failIfNoSpecifiedTests=true

**C10** - `GET /api/daruma/home` lists the questions with `when` "ontem"/"hoje", the routine `{code, name}` and the books (PER-03, AC 9)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#homeListsTheOpenQuestions' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C11** - The sleep question carries `slept` = last recorded bedtime and `woke` = wake target, or the last wake time without a target (PER-04, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#theSleepQuestionIsPrefilled' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C12** - Removing the reading that closed a question opens it again (PER-09)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#removingTheRecordOpensTheQuestionAgain' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C13** - `POST /api/daruma/sleep` without `wakeFeeling` records the night (PER-04, AC 12)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#recordsANightWithoutWakeFeeling' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C14** - `registrar_noite` takes only the night, the bedtime and the wake time (PER-08, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarNoiteTakesOnlyTheTimes' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C15** - `POST /api/daruma/readings` records the pages on the given day; 2001 pages is 422 validation-failed (PER-05, AC 4-5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#recordsAReadingOnTheGivenDay' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C16** - A negative answer is stored and the question leaves `home.questions` (PER-07, AC 8)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#aNegativeAnswerClosesTheQuestion' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C17** - A negative answer leaves the week counts, maturity and attributes as they were (PER-07, AC 9)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#aNegativeAnswerChangesNoCount' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C18** - Answering a habit and day with no open question is 409 `question-not-open` with "Não há pergunta aberta para esse dia." (PER-08, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#answeringAClosedQuestionIsRefused' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C19** - A record after a negative answer counts as usual (PER-09)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#aRecordAfterANegativeAnswerCounts' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C20** - `ver_personagem` lists the open questions and names them in the narration (PER-08, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verPersonagemListsTheOpenQuestions' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C21** - `responder_pergunta` closes the question; the next `ver_personagem` no longer lists it (PER-08, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#responderPerguntaClosesTheQuestion' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C22** - Answering a question posts habit and day and refreshes Início (PER-07, AC 8)
Proof: run daruma | ✓ useQuestionService > posts the answer and refreshes home

**C23** - The night form shows no "Como acordou" and sends night, slept and woke only (PER-04, AC 11)
Proof: run daruma | ✓ NightFormPage > sends the night without como acordou

**C24** - Início shows "Perguntas" first with each question's habit and "ontem"/"hoje" (PER-03, AC 9)
Proof: run daruma | ✓ HomePage > lists the open questions first

**C25** - Início shows no "Perguntas" panel without questions (PER-03, AC 10)
Proof: run daruma | ✓ HomePage > hides the questions panel when there is none

**C26** - The sleep question shows the prefilled bedtime and wake time (PER-04, AC 1)
Proof: run daruma | ✓ HomePage > prefills the sleep question

**C27** - Confirming the sleep question posts the night with those times and the question leaves (PER-04, AC 2)
Proof: run daruma | ✓ HomePage > confirms the night from its question

**C28** - The reading question shows pages and the first book selected, others selectable (PER-05, AC 3)
Proof: run daruma | ✓ HomePage > shows the reading question with the book chosen

**C29** - Confirming 4 pages posts the reading on the question's day and the question leaves (PER-05, AC 4)
Proof: run daruma | ✓ HomePage > records the pages from the reading question

**C30** - Empty or 2001 pages shows "Informe as páginas lidas." and posts nothing (PER-05, AC 5)
Proof: run daruma | ✓ HomePage > refuses a reading answer without valid pages

**C31** - "Treinei" links to the register with the routine and the day (PER-06, AC 6-7)
Proof: run daruma | ✓ HomePage > opens the register filled from the workout question

**C32** - "Não li" posts the negative answer and the question leaves (PER-07, AC 8)
Proof: run daruma | ✓ HomePage > closes a question with a negative answer

**C33** - Answering a question judges it in the request's `Time-Zone`, like Início (PER-07; F1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#answeringUsesTheRequestZone' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C34** - Retrying an answer with its idempotency key answers the stored one (200), not 409 (PER-07; F4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DailyQuestionsIT#retryingAnAnswerWithItsKeyAnswersTheStoredOne' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

---

## Handoff

**Settled mid-build:** none
**Dispatched:** B1 (T1-T6, Sonnet) at a31bb432, returned; B2 (T7-T11, Sonnet) at ecb8f720, returned; Verifier (Opus) at a917aabf
**Walked:** 2026-12-11 on the e2e stack (`e2e/stack/compose.yml`, chromium, new account via sign-up, then `/`). P1 Open questions: a new player sees "Perguntas" first with only "Sono · ontem" (times empty: no bedtime or target yet). P1 Answering: filling Dormiu 23:30 / Acordou 07:00 and "Confirmar" records the night (Hoje shows "Noite de 10/12 · boa") and the panel disappears; with a book seeded by SQL (read 3 days ago, 10 of 300 pages) the panel asks "Leitura · hoje" (after 18:00 in the browser zone) and "Leitura · ontem" with the book selected; "Confirmar" empty shows "Informe as páginas lidas."; 4 pages closes yesterday's, "Não li" closes today's and the panel disappears. Night form at `/noite` has no "Como acordou". P1 Through Claude: covered by C20/C21 (MCP ITs), not walked. Screenshots: `/tmp/claude-1000/s/971961808534/scratchpad/walk-q/`.
