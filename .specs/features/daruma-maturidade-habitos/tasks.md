# Daruma Maturidade de Hábitos Tasks

**Approved**: 2026-12-11 - user: "Cara, pode seguir até o final. Não precisa ficar me perguntando, não. Amanhã eu vejo como é que ficou e é isso aí. Pode seguir, taca o pau."

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-maturidade-habitos/spec.md` (approved 2026-12-11)
**Design**: `.specs/features/daruma-maturidade-habitos/design.md`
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
- Never push. Never touch `main`. Branch `feat/daruma-maturidade-habitos`.
- Never stage `.specs/features/movement-review/`, `.specs/features/neutral-categories/`, `.specs/LESSONS.md`,
  `.specs/lessons.json`.
- Lean tests (user): only the tests the Checks name, plus existing tests the change breaks, which are updated.
- No `@SuppressWarnings`, `eslint-disable`, `@ts-ignore`.

**Resolved in design (no product question left):** the numbers (references 7/4/7, stages 0/10/30/66, on time by
the end of the next game day, rollover 04:00), the worked values, the response shapes, the copy.

---

## Test Coverage Matrix

> Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, `daruma-niveis/tasks.md` (Daruma's matrix). Lean testing (user preference).

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma pure logic (`character.model`) | unit (`*Test`, no Spring) | 1:1 to the criteria the Checks assign; a golden entry per rules version | `daruma/api/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma repositories, endpoints, MCP tools, responses | integration (`*IT`, `AbstractDarumaIT`) | One IT per rule the Checks assign: status, problem `type`, body fields, narration text | `daruma/api/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Migration | integration (existing `DarumaMigrationsIT`) | Applies on a clean database | `DarumaMigrationsIT` | Build |
| Contract snapshot | integration (existing) | Regenerated in the task that changes the contract | `DarumaOpenApiSnapshotIT` | `-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true` |
| daruma-web service hooks | unit (existing pattern `use*Service.test.ts`) | The mutation's request and invalidation | `daruma/web/src/api/services/*.test.ts` | Run daruma |
| daruma-web containers (pages) and the components they render | flow (`renderWithProviders`, MSW only) | The page decisions the Checks assign | `daruma/web/src/**/*Page.test.tsx` | Run daruma |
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
| B1 | 1 | T1-T6 | Sonnet | Backend; numbers, shapes and worked values fixed in design |
| B2 | 2 | T7-T10 | Sonnet | daruma-web follows the contract, plus the release |
| Verifier | - | after T10 | Opus | Author ≠ verifier |

### Phase 1: Maturity, focus and Saúde in the backend

**Tier**: core

```
T1 → T2 → T3 → T4 → T5 → T6
```

### Phase 2: Início and release

**Tier**: mechanical

```
T7 → T8 → T9 → T10
```

---

## Task Breakdown

### T1: Fact inputs carry their first recording

**What**: Add `LocalDateTime firstRecorded` to `SleepNight`, `WorkoutInput`, `ReadingInput` per design "Fact inputs
carry their first recording"; the three effective queries select the first `recorded_at` of the key in the fact's
zone; every constructor site passes it (tests: a time on the fact's own day). Add `MaturityIT` with C7.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/ReadingInput.java` (and the other two records, their repositories, constructor sites)
**Depends on**: None
**Reuses**: The effective-fact queries
**Requirement**: HAB-07

**Done when**:

- [x] C7 green; existing tests that build these records compile and pass

**Tests**: integration
**Gate**: quick

---

### T2: Rules v7, MaturityStage and MaturityEngine

**What**: Add `Rules.Maturity` (version 7), `MaturityStage`, `MaturityEngine` and `HabitMaturity` per design, wire
them into `CharacterEngine`/`CharacterState`, add the v7 golden entry, and `MaturityEngineTest` with the worked
values (C1-C6, C17, C22-C24).
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/MaturityEngine.java`
**Depends on**: T1
**Reuses**: `WeekEngine` counting days, funded folgas, `mondayOf`
**Requirement**: HAB-01..06, HAB-17, HAB-22..24

**Done when**:

- [x] C1-C6, C17, C22-C24 and the v7 golden green

**Tests**: unit
**Gate**: quick

---

### T3: Focus facts and the foci replay

**What**: Migration `V7__habit_focus.sql`, `FocusRepository`, `FocusInput` in `CharacterInput`, the replay with the
Consolidado drop and `canAddFocus` in the engine, `CharacterState.foci`/`canAddFocus`; `FocusEngineTest` (C14).
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/FocusEngine.java`
**Depends on**: T2
**Reuses**: `folga_uses`, `FolgaUseRepository`
**Requirement**: HAB-14

**Done when**:

- [x] C14 green; `DarumaMigrationsIT` green

**Tests**: unit
**Gate**: quick

---

### T4: FocusService and the focus endpoints

**What**: `FocusService`, `FocusController` (`POST /api/daruma/focus`, `DELETE /api/daruma/focus/{habit}`),
`ChooseFocusRequest`, `FociResponse`, `FocusNotStableException` (409 `focus-not-stable`), role/auth coverage as
the read routes have, OpenAPI snapshot; `FocusIT` (C10-C13).
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/service/FocusService.java`
**Depends on**: T3
**Reuses**: `FolgaService`
**Requirement**: HAB-10..13

**Done when**:

- [x] C10-C13 green; snapshot regenerated

**Tests**: integration
**Gate**: quick

---

### T5: Início carries maturity; Saúde leaves the responses

**What**: `HomeResponse` drops `saude` and gains `maturity` and `canAddFocus`; `WeekSummaryResponse` drops
`saudeChange`/`saudeAfter`; existing `HomeIT`/`WeekIT` updated; OpenAPI snapshot.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/response/HomeResponse.java`
**Depends on**: T4
**Reuses**: `HabitResponse.of` shape
**Requirement**: HAB-08 (data), HAB-15 (data), HAB-19, HAB-20 (data)

**Done when**:

- [x] `HomeIT`, `WeekIT` green with the new shape; snapshot regenerated

**Tests**: integration
**Gate**: quick

---

### T6: MCP narration and focar_habito

**What**: `ver_personagem` narrates each habit's stage and score and the foci, no Saúde anywhere in the narration;
new tool `focar_habito(habito, acao)`; scope lists; `DarumaMcpToolsIT` (C9, C18, C21). Full backend build.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/mcp/tool/DarumaCharacterTools.java`
**Depends on**: T5
**Reuses**: `usar_folga`
**Requirement**: HAB-09, HAB-18, HAB-21

**Done when**:

- [x] C9, C18, C21 green; `./mvnw -B verify` green

**Tests**: integration
**Gate**: build

---

### T7: Saúde leaves daruma-web

**What**: Remove the Saúde meter, the summary line, `saudeLine.ts` and its test, the DTO fields, fixtures and
copy; `HomePage.test` and `WeekPage.test` updated (C19, C20).
**Where**: `daruma/web/src/features/home/components/CompanionPanel.tsx` (also the week summary, DTOs, fixtures)
**Depends on**: None (phase 1 done)
**Reuses**: -
**Requirement**: HAB-19, HAB-20

**Done when**:

- [x] C19, C20 green

**Tests**: integration
**Gate**: quick

---

### T8: Focus service hooks

**What**: `useFocusService.ts` (`useAddFocus`, `useRemoveFocus`, home invalidation), `focus.handlers.ts`, DTO types,
`useFocusService.test.ts`.
**Where**: `daruma/web/src/api/services/useFocusService.ts`
**Depends on**: T7
**Reuses**: `useHomeService`, `useRecordMutation`
**Requirement**: HAB-10, HAB-13

**Done when**:

- [x] Hook test green

**Tests**: unit
**Gate**: quick

---

### T9: Maturity and focus in Início's Hábitos panel

**What**: Maturity rows, the foci first marked "Foco", "Focar"/"Tirar foco", the invite with no focus, the 409
message; `HomePage.test` (C8, C15, C16). Full web build.
**Where**: `daruma/web/src/features/home/components/HabitsPanel.tsx`
**Depends on**: T8
**Reuses**: `Panel`, `HabitList`, `copy/pt-BR.ts`
**Requirement**: HAB-08, HAB-15, HAB-16

**Done when**:

- [x] C8, C15, C16 green; `pnpm lint && pnpm build && pnpm test` green

**Tests**: integration
**Gate**: build

---

### T10: Release daruma-web 0.2.0-beta.7

**What**: Bump `daruma/web/package.json` from `0.2.0-beta.6` to `0.2.0-beta.7` in its own commit.
**Where**: `daruma/web/package.json`
**Depends on**: T9
**Reuses**: precedent of `daruma-niveis` T6
**Requirement**: HAB-08, HAB-15, HAB-16, HAB-19, HAB-20 (ships the frontend)

**Done when**:

- [x] Version reads `0.2.0-beta.7`

**Tests**: none
**Gate**: quick

---

## Checks

**C1** - A habit with no fact is Novo with score 0; scores are recomputed from the facts (HAB-01, HAB-23)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aHabitWithoutFactsIsNovoAtZero' -Dsurefire.failIfNoSpecifiedTests=true

**C2** - Each on-time repetition adds 1 point (HAB-02)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#anOnTimeRepetitionAddsOnePoint' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - A night first recorded at 03:59 two days later counts; at 04:00 it adds nothing (HAB-03)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aRepetitionRecordedAfterTheNextGameDayAddsNothing' -Dsurefire.failIfNoSpecifiedTests=true

**C4** - A closed Treino week with 3 on-time sessions and 1 late scores 2; 5 good nights plus 1 funded folga score 4 (HAB-04)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aClosedWeekSubtractsTheMissedReferenceOpportunities' -Dsurefire.failIfNoSpecifiedTests=true

**C5** - Score 2 followed by a week without sessions is 0, never negative (HAB-05)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#theScoreNeverGoesBelowZero' -Dsurefire.failIfNoSpecifiedTests=true

**C6** - 9 Novo, 10 and 29 Em formação, 30 and 65 Estável, 66 Consolidado with no next stage (HAB-06)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#stagesFollowTheBounds' -Dsurefire.failIfNoSpecifiedTests=true

**C7** - A reading corrected a week later under the same key still counts as on time; a reading first recorded late stays late (HAB-07)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MaturityIT#aCorrectionKeepsTheTimeOfItsFirstRecording' -Dsurefire.skip=true

**C8** - Início shows each habit's stage and the points to the next one (HAB-08)
Proof: run daruma | ✓ HomePage > shows each habit's maturity stage and points to the next stage

**C9** - ver_personagem says each habit's stage and score (HAB-09)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verPersonagemNarratesEachHabitsStageAndScore' -Dsurefire.skip=true

**C10** - Choosing a focus with none, or with every focus Estável, adds it (HAB-10)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingAFocusAddsItWhenEveryFocusIsStable' -Dsurefire.skip=true

**C11** - Choosing a second focus while the first is below Estável answers 409 `focus-not-stable` with "Seu foco atual ainda não está Estável." and stores nothing (HAB-11)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingAFocusWhileOneIsBelowEstavelIsRefused' -Dsurefire.skip=true

**C12** - Choosing the current focus again keeps the foci unchanged (HAB-12)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingACurrentFocusAgainChangesNothing' -Dsurefire.skip=true

**C13** - Removing a focus drops it (HAB-13)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#removingAFocusDropsIt' -Dsurefire.skip=true

**C14** - A focus whose habit reaches 66 leaves the foci, and stays out if the score falls (HAB-14)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='FocusEngineTest#aFocusThatReachesConsolidadoLeavesTheFoci' -Dsurefire.failIfNoSpecifiedTests=true

**C15** - Início shows the focus first, marked Foco, with its stage (HAB-15)
Proof: run daruma | ✓ HomePage > shows the focus habit first with its stage

**C16** - With no focus, Início invites "Escolha um hábito para focar." and Focar adds one (HAB-16)
Proof: run daruma | ✓ HomePage > invites to choose a focus when there is none

**C17** - A habit outside the foci keeps scoring like a focus (HAB-17)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#habitsOutsideTheFociKeepScoring' -Dsurefire.failIfNoSpecifiedTests=true

**C18** - focar_habito adds, refuses with the 409 text, and removes (HAB-18)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#focarHabitoAddsRefusesAndRemoves' -Dsurefire.skip=true

**C19** - Início shows no Saúde meter (HAB-19)
Proof: run daruma | ✓ HomePage > shows no Saúde meter

**C20** - The week summary shows no Saúde change (HAB-20)
Proof: run daruma | ✓ WeekPage > shows no Saúde change in the summary

**C21** - ver_personagem and the week narration contain no "Saúde" (HAB-21)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#narrationNeverMentionsSaude' -Dsurefire.skip=true

**C22** - An open week with score 10 closed and 2 on-time reps reads 12, with no subtraction (HAB-22)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#anOpenWeekCountsItsRepetitionsWithoutSubtracting' -Dsurefire.failIfNoSpecifiedTests=true

**C23** - A habit with no fact is Novo at 0 (HAB-23)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aHabitWithoutFactsIsNovoAtZero' -Dsurefire.failIfNoSpecifiedTests=true

**C24** - The same facts under a different reference in the rules give a different score (HAB-24)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#scoresFollowTheReferenceInTheRules' -Dsurefire.failIfNoSpecifiedTests=true

**C25** - The rules version is 7 with its golden entry
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#goldenValuesUnderRulesV7' -Dsurefire.failIfNoSpecifiedTests=true

---

## Handoff

**Settled mid-build:** none
**Dispatched:** B1 (T1-T6, Sonnet) at 0d4d6014 - returned (c5065d17); B2 (T7-T10, Sonnet) at c5065d17 - returned (f9fbc761); Verifier (Opus) at 933f95ac - returned (3 findings, closed d33fab34, b78a7823, 628735a8)
**Walked:** e2e stack rebuilt at f9fbc761 (playwright walk via `e2e/`, fresh user signed up at the account, Daruma opened at `/`): P1 maturity - Hábitos da semana listed "Sono · Novo / Treino · Novo / Leitura · Novo", each "faltam 10 para Em formação"; P1 focus - with no focus the panel opened with "Escolha um hábito para focar." and a Focar per habit; Focar Treino moved Treino first as "Treino · Novo · Foco" with "Tirar foco", and the other Focar buttons disappeared; Tirar foco brought the invite back; P1 Saúde - no "Saúde" on Início nor Semana. The 409 refusal was not reached through the UI (Focar is hidden while the focus is below Estável); FocusIT covers it.
