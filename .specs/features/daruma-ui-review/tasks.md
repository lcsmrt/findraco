# Daruma: UI review fixes and design system Tasks

**Approved**: 2026-12-07 - user: "Ta, pode seguir. E cria um design system que nem temos no findraco. Siga as boas práticas. Tipografia bonitinha com os tokens de tamanho e tudo mais, acho que tem até o componente de texto. Bora arrumar bonitinho."

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-ui-review/spec.md` (approved 2026-12-07, unattended run)
**Design**: `.specs/features/daruma-ui-review/design.md`
**Status**: Approved
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; pnpm --filter daruma-web run lint; pnpm --filter daruma-web run build
**Run daruma**: cd daruma-web && pnpm exec vitest run --project=unit --project=tooling --reporter=verbose

Backend proofs are lone Maven commands selecting one test method in the exact `-Dtest='Class#method'` / `-Dit.test='Class#method'` form, so `check_proofs.py` reuses fresh reports and groups them into one build; surefire and failsafe fail when the filter selects nothing. daruma-web proofs read the `Run daruma` output: `✓ <describe> > <it>`. Test class and method names and the `describe`/`it` texts are the ones the Checks name: a worker that renames one, or finds the reporter prints the line in another shape, updates its check in the same commit and keeps the test's identity.

Unattended run (user, 2026-12-07): no stop for approval between batches; every gray area found during Execute is decided by the orchestrator in favour of the spec and its Unattended decisions, and written under Handoff `**Settled mid-build:**` as "taken on the user's behalf". Never push `main`; this plan does not push at all.

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, `daruma-habitos/tasks.md` (Daruma's matrix), AD-033 (Storybook now in daruma-web). Lean testing (user preference): test only behaviour that would really break; no trivial or duplicated tests.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma pure logic (`character.model`, `checkin.model`) | unit (`*Test`, no Spring) | 1:1 to the criteria the Checks assign; `Rules` v4 in the golden set | `backend/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma endpoints, MCP tools, read models | integration (`*IT`, `AbstractDarumaIT`) | One IT per rule the Checks assign: status, body fields, rows in schema `daruma` | `backend/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Contract snapshot | integration (existing) | Regenerated in every task that changes a request or response | `DarumaOpenApiSnapshotIT` | `-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true` |
| daruma-web design-system components | unit (jsdom, testing-library) for the behaviour the spec states + a story file per component (catalog, a11y in error mode) | DOM, role, class and token assertions per criterion; every component has a story | `daruma-web/src/components/**/{Xxx.test.tsx,Xxx.stories.tsx}` | Run daruma; stories: `pnpm exec vitest run --project=storybook` |
| daruma-web tokens, README, icon files | unit reading files (`fs`) | token presence, distinct values, WCAG contrast, README coverage, icon shape | `daruma-web/src/**/*.test.ts` | Run daruma |
| daruma-web lint rules | tooling (Node, ESLint API) | the spacing ban refuses and accepts | `daruma-web/eslint/**/*.test.ts` | Run daruma |
| daruma-web formatters and utils (`lib/`, `features/*/utils/`) | unit | Each branch | `daruma-web/src/**/*.test.ts` | Run daruma |
| daruma-web containers (pages) | flow (`renderWithProviders`, MSW only, no `vi.mock` of our modules) | The page's decisions the Checks assign | `daruma-web/src/**/*Page.test.tsx`, `AppRouter.test.tsx` | Run daruma |
| Copy, sprites, docs | none | build gate; look judged by the walk | - | Build |

## Gate Check Commands

> Gate policy (user): per task only the tests of the files it touched (quick); the whole suite once, at the end of each phase (build).

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; daruma-web: `cd daruma-web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Full | n/a - folded into Build at phase end | - |
| Build | Last task of each phase | Phase 3: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` then `cd daruma-web && pnpm lint && pnpm build && pnpm test`; other phases: `cd daruma-web && pnpm lint && pnpm build && pnpm test` |

---

## Execution Plan

Phases are ordered and run sequentially - each phase completes before the next begins, and tasks within a phase execute in order.

**Batches** (one worker per batch, whole phases, run in sequence):

| Batch | Phases | Tasks | Suggested model | Why |
| ----- | ------ | ----- | --------------- | --- |
| B1 | 1 | T1-T5 | Sonnet | Storybook, tokens, type scale, icons, button: the foundations |
| B2 | 2 | T6-T12 | Sonnet | The components and the README, on the foundations |
| B3 | 3 | T13-T19 | Sonnet | Backend rules and bugs, then the front contract |
| B4 | 4 | T20-T24 | Sonnet | Shell, formatters, Início, Noite, Check-in |
| B5 | 5-6 | T25-T29 | Sonnet | Semana, Ficha, Treino, Conta/Perfil, app icon |
| Verifier | - | after T29 | Opus | Author ≠ verifier |

Model rule (user): workers on Sonnet; Opus only for the Verifier or a batch that turns out ambiguous.

### Phase 1: Design system foundations

```
T1 → T2 → T3 → T4 → T5
```

### Phase 2: Design system components

```
T6 → T7 → T8 → T9 → T10 → T11 → T12
```

### Phase 3: Backend rules and bugs

```
T13 → T14 → T15 → T16 → T17 → T18 → T19
```

### Phase 4: Shell, Início, Noite, Check-in

```
T20 → T21 → T22 → T23 → T24
```

### Phase 5: Semana, Ficha, Treino, Conta

```
T25 → T26 → T27 → T28
```

### Phase 6: App icon

```
T29
```

---

## Task Breakdown

### T1: Storybook in daruma-web

**What**: Add Storybook 9 to `daruma-web` with the same setup as `frontend`: `.storybook/main.ts` (stories `../src/**/*.stories.tsx`, addons docs, a11y, vitest), `preview.tsx` (imports `src/index.css`, `a11y: { test: "error" }`, a decorator painting `bg-background p-4`, no i18n), `vitest.setup.ts` (a11y annotations + project annotations); a `storybook` project in `vite.config.ts` (browser, Playwright Chromium, headless); scripts `storybook` and `build-storybook`; dev deps at the versions `frontend` pins (`storybook`, `@storybook/react-vite`, `@storybook/addon-docs`, `@storybook/addon-a11y`, `@storybook/addon-vitest`, `@vitest/browser`, `playwright`, `eslint-plugin-storybook`), installed with `pnpm install --offline` first; the CI `daruma-web` job installs Chromium with the cached steps the `frontend` job uses. First stories: `Text.stories.tsx` and `Heading.stories.tsx` (one per role). `src/components/designSystem.test.ts` with the story-sibling check.
**Where**: `daruma-web/.storybook/main.ts`
**Depends on**: None
**Reuses**: `frontend/.storybook/*`, `frontend/vite.config.ts` storybook project, `.github/workflows/ci.yml` frontend Playwright steps
**Requirement**: UIR-01 (AC10, AC11)

**Done when**:

- [x] `cd daruma-web && pnpm exec vitest run --project=storybook` passes with the typography stories (C10)
- [x] `designSystem.test.ts` "every component under src/components has a sibling story" exists; until T12 it lists the components still without a story in an explicit, shrinking allowlist that T12 empties (C11)
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `build(daruma-web): add Storybook with the a11y and vitest addons`

---

### T2: Colour tokens, spacing ban and the pixel unit

**What**: Rewrite the tokens of `index.css` per design "Tokens": `--pal-*` primitives, the 21 semantic tokens exposed as `--color-*`, the `muted` context token (page vs `.pixel-panel`), `--px: 2px`, utilities `pixel-border`, `pixel-raised`, `pixel-pressed` from `--px` with solid `border`, `pixel-panel` with `color-scheme: light` and no token overrides besides `muted`. Rename every use of `primary`, `destructive`, `muted`, `card`, `good`/`bad` across `src/` to the semantic tokens (look kept as close as today until each component task). Add `SPACING_CLASS` to `eslint.config.js` (gap/p/m/space steps outside 0, 1, 2, 3, 4, 6 refused) and fix the existing offenders (`gap-0.5`, `gap-1.5`, `gap-5`, `gap-8`, `mb-1.5`). `src/tokens.test.ts` parses `index.css`: tokens present and distinct, WCAG contrast (relative luminance formula) per spec UIR-01 AC2, pixel utilities from `--px` with no `rgb(0 0 0`. `eslint/eslintConfig.test.ts` runs ESLint on samples.
**Where**: `daruma-web/src/index.css`
**Depends on**: T1
**Reuses**: `frontend/src/index.css` `@theme inline` shape, existing `PALETTE_CLASS` selectors
**Requirement**: UIR-01 (AC1, AC2, AC7, AC8)

**Done when**:

- [x] C1, C2, C7, C8 tests green
- [x] `pnpm lint` green with the new ban
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): semantic colour tokens, spacing scale and the pixel unit`

---

### T3: Type scale, Text and Heading

**What**: `components/typography/typeScale.ts` (the role table of design "Type scale"), `@theme` tokens `--text-<role>` with line height (and weight when Tailwind supports the sub-token; otherwise in the class), `typographyVariants` built from literal classes per role (`stat`, `option`, `tab` added; `numeric` = `tabular-nums` only), `font-pixel` utility with ligatures and synthesis off; only `@fontsource/pixelify-sans/400.css` imported. `Text` and `Heading` keep their API. Usages of `numeric` that relied on the pixel font move to `stat` where the number is a hero number ≥ 24 px, else stay Nunito. Tests: `typeScale.test.ts` (C3, C6), `Text.test.tsx` (C4, C5). Stories updated per role.
**Where**: `daruma-web/src/components/typography/typeScale.ts`
**Depends on**: T2
**Reuses**: `frontend/src/components/typography/base/*`
**Requirement**: UIR-01 (AC3, AC4, AC5, AC6)

**Done when**:

- [x] C3, C4, C5, C6 tests green
- [x] No `font-pixel` class outside the typography folder and `index.css`
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): type scale where the role decides the font`

---

### T4: Pixel icon set

**What**: `components/icon/icons.ts` (rects on an 8×8 grid for chevron-left, chevron-right, chevron-down, check, x, arrow-left) and `Icon.tsx` (`name`, `size` 16 or 24, optional `label`), `Icon.stories.tsx` showing all, `Icon.test.tsx`. Replace the `<` `>` characters of `WeekNav` with chevrons.
**Where**: `daruma-web/src/components/icon/Icon.tsx`
**Depends on**: T3
**Reuses**: sprite rect approach of `daruma-habitos/assets/sprites/generate.py`
**Requirement**: UIR-01 (AC9)

**Done when**:

- [x] C9 test green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): pixel icon set`

---

### T5: Button and LinkButton

**What**: `buttonVariants`: `primary` (`bg-action text-action-foreground`), `outline` (`bg-surface text-ink`), `danger` (`bg-danger text-danger-foreground`), `pixel-raised`, `active:` pressed (two `--px` down, raised shadow removed), disabled `bg-surface-sunken text-ink-muted` with no opacity; label in the `label` role. Stories for each variant and state; `Button.test.tsx`. The `destructive` call sites become `danger`.
**Where**: `daruma-web/src/components/button/buttonVariants.ts`
**Depends on**: T4
**Reuses**: existing `Button`, `LinkButton`
**Requirement**: UIR-02 (AC1, AC2)

**Done when**:

- [x] C13, C14 tests green
- [x] Gate check passes: build (`cd daruma-web && pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma-web): buttons that press and a disabled state without opacity`

---

### T6: Panel tones and the feedback family

**What**: `Panel` gains `tone` (default gold inset, `danger`, `success`). `components/feedback/`: `Notice` (tone success/error, check/x icon, `role` status/alert, `title` + optional `detail`), `EmptyState`, `LoadingState` (replaces `LoadingView`: companion normal with a `steps(2)` blink, `role="status"` "Abrindo o Daruma…"), `LoadFailedView` keeps its job on `Notice` tone error. `Companion` falls back to the normal sprite on error (once) and `spritePath` lower-cases the mood. Stories and tests for each.
**Where**: `daruma-web/src/components/feedback/Notice.tsx`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `Panel`, `Companion`, `spritePath`, `LoadStates.tsx`
**Requirement**: UIR-02 (AC3, AC4, AC5, AC6, AC7)

**Done when**:

- [x] C15, C16, C17, C18, C19 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): panel tones, notice, empty and loading states`

---

### T7: Meter with semantic tones

**What**: `Meter` gains `tone: energy | health | habit | bad`, fill by tone on a `surface-sunken` track, `habit` at `value >= max` fills `good`; caption in the secondary role with tabular digits (Nunito). Callers pass their tone (Energia, Saúde, Fadiga, Estresse, habits, attributes = `habit`). Stories per tone; `Meter.test.tsx`.
**Where**: `daruma-web/src/components/meter/Meter.tsx`
**Depends on**: T6
**Reuses**: existing `Meter`
**Requirement**: UIR-02 (AC8)

**Done when**:

- [x] C20 test green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): meters coloured by meaning`

---

### T8: RatingField with a good end and a pressed choice

**What**: `RatingField` gains `goodEnd: "min" | "max"`; digits in the `option` role; the anchor of the good end in `text-good` (with its words, not colour alone); the selected option `pixel-pressed bg-accent text-accent-foreground`. Stories (empty, selected, error); `RatingField.test.tsx`.
**Where**: `daruma-web/src/components/form/RatingField.tsx`
**Depends on**: T7
**Reuses**: existing `RatingField`, `YesNoField` (same pressed look)
**Requirement**: UIR-02 (AC9, AC10)

**Done when**:

- [x] C21, C22 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): rating field with a coloured good end and a pressed choice`

---

### T9: Form fields

**What**: `FormField` and `SelectField` on the new tokens with `color-scheme: light` inside panels; `SelectField` `appearance-none` with the chevron-down `Icon`; new `TimeField` (type time, same look) used by the night and profile forms. Stories (empty, filled, error, disabled); `formFields.test.tsx`.
**Where**: `daruma-web/src/components/form/SelectField.tsx`
**Depends on**: T8
**Reuses**: existing `FormField`, `SelectField`
**Requirement**: UIR-02 (AC11)

**Done when**:

- [x] C23 test green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): themed form fields with a pixel chevron`

---

### T10: PageHeader, NavBar, ActionRow and the active tab

**What**: `components/navigation/`: `PageHeader` (`h1` headline title, optional back link with arrow-left named "Voltar para <label>"), `NavBar` (fixed bottom, full width, opaque `bg-background`, `border-on-night` top line, safe-area padding, the active tab `bg-accent` + `aria-current="page"`), `activeTab(pathname)` (`/noite`, `/checkin` → `/`; `/treino` → `/ficha`; `/perfil` → `/conta`), `ActionRow` (design "Components"). Stories and tests; `activeTab.test.ts`.
**Where**: `daruma-web/src/components/navigation/NavBar.tsx`
**Depends on**: T9
**Reuses**: `AppNav` tab list, `LinkButton` link styles
**Requirement**: UIR-02 (AC12, AC13, AC14)

**Done when**:

- [x] C24, C25, C26 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): page header, navigation bar and action rows`

---

### T11: Sparkline

**What**: `components/chart/Sparkline.tsx` replaces `AreaChart` per design: points without nulls (leading empty periods dropped by the caller helper `trimSeries` in the same folder), stepped columns with `crispEdges`, 48 px tall, y domain from `min − 10%` of the span, the first and last values written with the caller's `format` ("108 kg → 120 kg"), fewer than two points → only the formatted value. Callers in Ficha and Treino switch with the current copy (their final text lands in T26/T27). Stories (rising, flat, one point, empty); `Sparkline.test.tsx`.
**Where**: `daruma-web/src/components/chart/Sparkline.tsx`
**Depends on**: T10
**Reuses**: `AreaChart` scaling, `formatNumber`
**Requirement**: UIR-02 (AC15, AC16)

**Done when**:

- [x] C27, C28 tests green
- [x] `AreaChart.tsx` removed
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): pixel sparkline with its values at the ends`

---

### T12: Design system README and complete catalog

**What**: `src/components/README.md` per design (token groups with meanings, type roles, spacing roles, `--px`, elevation and pressed, icons, each component's props and use, the rules). Every remaining component without a story gets one (`HabitList`, `Companion`, `YesNoField`, `LinkButton`...), and the allowlist of T1 is emptied. `designSystem.test.ts` adds the README check.
**Where**: `daruma-web/src/components/README.md`
**Depends on**: T11
**Reuses**: design.md "Design system"
**Requirement**: UIR-01 (AC11, AC12)

**Done when**:

- [x] C11 (empty allowlist), C12 tests green
- [x] Gate check passes: build (`cd daruma-web && pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `docs(daruma-web): document the design system`

---

### T13: Check-in sleep quality read in the direction of its words

**What**: `checkin.model.SleepQualityScale` (`toStored`, `toTold`); `CheckinController` and `CheckinTools` convert on the way in, `CheckinResponse` on the way out; `RecordCheckinRequest`, `RecordCheckinCommand`, `CheckinInput` javadoc state each direction; `registrar_checkin` schema and description, and `DarumaNarration.checkin`, per spec UIR-03 AC5. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/checkin/model/SleepQualityScale.java`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `CheckinRecordIT`, `DarumaMcpToolsIT`, `DarumaNarrationTest`
**Requirement**: UIR-03 (AC1-AC5)

**Done when**:

- [x] C29, C30, C31, C32, C33 tests green
- [x] `DarumaOpenApiSnapshotIT` green with the regenerated snapshot
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): sleep quality grows with the quality`

---

### T14: Energia counts unrecorded nights by the player's mean (Rules v4)

**What**: `StatusEngine.energia` per design "Energia" with the first recorded v1 night passed in; `EnergiaState.imputedNights`; `Rules.CURRENT` version 4 and the golden test re-baselined; `character.model.Durations.hoursAndMinutes`; the Energia reason in `HomeResponse` writes "2 h 24" and the imputed note. Existing `StatusEngineTest`/`HomeIT` assertions that encoded "no debt" are updated to the new rule, never loosened.
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/StatusEngine.java`
**Depends on**: T13
**Reuses**: `StatusEngineTest`, `CharacterEngineGoldenTest`, `HomeIT`
**Requirement**: UIR-04 (AC1-AC6), UIR-11 (AC2)

**Done when**:

- [x] C36, C37, C38, C39, C40, C41, C83 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): unrecorded nights cost the player's mean debt`

---

### T15: Records answer with their effect

**What**: `character.service.RecordFeedbackService` (`recordNight`, `recordCheckin`) per design; `SleepRecordedResponse` gains Energia before/after, `shortfallMinutes`, `sleepWeek` (`SleepWeekResponse`); `CheckinResponse` gains `fadiga`, `estresse`; `SleepController`, `CheckinController`, `SleepTools`, `CheckinTools` call it; `DarumaNarration.sleep` adds "Energia a → b.". `ArchitectureTest` stays green (no cycle). OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/character/service/RecordFeedbackService.java`
**Depends on**: T14
**Reuses**: `CharacterService.view`, `SleepService.record`, `CheckinService.record`
**Requirement**: UIR-05 (AC1, AC2, AC7)

**Done when**:

- [x] C42, C43, C49 tests green; replay answers before = after (asserted in `SleepRecordIT#retryWithSameKeyStoresOneFact`)
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): night and check-in answers carry what they changed`

---

### T16: Home answers today, the mood's reason and named weeks

**What**: `HomeResponse.gameDay`; `TodayResponse` per design (expected night, any night, night times and rating, check-in object in the told scale, today's wake target, last sleep time, planned routine with name, workouts, pages); `CompanionResponse.reason` (U12) next to `Companion.mood`; `HabitResponse.name` from `Habit.displayName()`; GOOD_WEEK achievement "Semana de dd/MM: boa de <label>". OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/character/response/TodayResponse.java`
**Depends on**: T15
**Reuses**: `HomeResponse.of`, `CharacterService.home`, `TrainingConfigService` routine names
**Requirement**: UIR-05 (AC9), UIR-07 (AC2-AC7, AC9 data), UIR-08 (AC1, AC4, AC5 data)

**Done when**:

- [x] C50 test green; `HomeIT#todayCarriesWhatTheFormsAndRowsNeed` and `HomeIT#companionCarriesTheReasonOfItsMood` green
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): Início answers today's records, the mood's reason and named weeks`

---

### T17: Semana returns the week it names

**What**: `WeekResponse` per design "Week": `gameDay`, `current`, suggestions only when current, summary per week kind (current, closed, future), habits without a folga balance outside the current week, `DayNightResponse.wokeAt` and `wakeTarget` of the wake day, `WeekSummaryResponse.saudeAfter`. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/character/response/WeekResponse.java`
**Depends on**: T16
**Reuses**: `WeekIT`, `WeekEngine.saudeChange`
**Requirement**: UIR-06 (AC1, AC4, AC5, AC6; AC2, AC3 data)

**Done when**:

- [x] C51, C54, C55, C56 tests green; `WeekIT#closedWeekCarriesItsOwnSummary` and `WeekIT#currentWeekCarriesTheLastClosedSummary` green
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `fix(daruma): each week shows its own suggestions, summary, folgas and wake target`

---

### T18: Server sentences with relative days and real free days

**What**: `character.model.RelativeDay`; `ConditionEngine` exits and the Dor suggestion use it; `Suggestions.of` takes the plans and writes the training line per U10 with short weekday names; `CharacterEngine` passes plans and today.
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/Suggestions.java`
**Depends on**: T17
**Reuses**: `ConditionEngineTest`, `WeekEngineTest`/a new `SuggestionsTest`
**Requirement**: UIR-06 (AC10), UIR-11 (AC5)

**Done when**:

- [x] C60, C85 tests green
- [x] Gate check passes: build (`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`)

**Tests**: unit
**Gate**: build

**Commit**: `fix(daruma): relative days and planned or free days in the sentences`

---

### T19: daruma-web follows the new contract

**What**: `api/dtos.ts` mirrors every response change of T13-T18 (told `sleepQuality`, feedback fields, today, companion reason, habit name and nullable folgas, week fields); `*.handlers.ts` and `src/test/*Fixture.ts` updated; existing page tests adjusted to the new shapes without changing what they assert; screens compile against the new types with today's look (the new screens come in T20-T28).
**Where**: `daruma-web/src/api/dtos.ts`
**Depends on**: T18
**Reuses**: existing fixtures and handler factories
**Requirement**: UIR-05, UIR-06, UIR-07 (contract)

**Done when**:

- [x] Gate check passes: build (`cd daruma-web && pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `refactor(daruma-web): follow the new Daruma contract`

---

### T20: App shell with headers, fixed navigation and the brand on login only

**What**: `AppLayout` drops the "Daruma" header and the `VersionFooter`, renders `NavBar` fixed with `main` padded by its height plus the safe area; `AppNav` becomes the tab list on `NavBar` with `activeTab`; every page renders a `PageHeader` (titles per spec UIR-10 AC1; back links per AC2); `LoginView` shows "Daruma" in the display role; `LoadingState` replaces the loading text in `RequireSession`/pages; panels spaced `gap-6`.
**Where**: `daruma-web/src/app/layout/AppLayout.tsx`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `PageHeader`, `NavBar`, `activeTab`, `LoadingState`
**Requirement**: UIR-10 (AC1, AC2, AC3)

**Done when**:

- [x] C77, C78, C79 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): one screen skeleton with title, back and a fixed navigation`

---

### T21: Formatters for durations, units, points and record notices

**What**: `lib/duration.ts` (`formatDuration`, `nightDuration`, `withUnit` with U+00A0), `formatNumber` for integers, copy `pages` singular and through `formatNumber`, `lib/nights.ts` `nightPoints(points, good)`, `lib/recordedNotice.ts` `nightNotice(answer)` and `checkinNotice(answer)` returning `{ title, detail? }` and the router state carrying it. Unit tests.
**Where**: `daruma-web/src/lib/duration.ts`
**Depends on**: T20
**Reuses**: `lib/numbers.ts`, `lib/dates.ts`, `copy/pt-BR.ts`
**Requirement**: UIR-05 (AC3, AC4, AC5, AC8), UIR-11 (AC1, AC3, AC4)

**Done when**:

- [x] C44, C45, C46, C48, C82, C84, C86 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): durations, units, points and record notices in plain pt-BR`

---

### T22: Início leads with today's actions

**What**: `HomeView` order per UIR-07 AC1; `RecordedPanel` → success `Notice` with title and detail; `CompanionPanel` shows the mood label + reason and meters with tones; `TodayPanel` becomes `ActionRow`s (night recorded/not/never, check-in pending with the still questions under it or done with "Corrigir", planned routine, workouts, pages); `StillPanel` removed; conditions without the "até" label; habits by `name`; achievements as sent.
**Where**: `daruma-web/src/features/home/components/TodayPanel.tsx`
**Depends on**: T21
**Reuses**: `ActionRow`, `Notice`, `Meter`, `nightPoints`
**Requirement**: UIR-05 (AC6), UIR-07 (AC1-AC10)

**Done when**:

- [x] C47, C61-C70 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): Início leads with the day's actions`

---

### T23: Night form starts from what is known

**What**: `NightFormPage` reads the home query for today; `NightFormView` prefills per U14, names the night ("Noite de dom 06/12 → seg 07/12") with an "outra noite" link revealing the date field, shows the live duration, the replace notice and "Corrigir a noite" for a recorded night; `TimeField`s; Como acordou with `goodEnd="max"`; on success navigates with `nightNotice(answer)`.
**Where**: `daruma-web/src/features/sleep/NightFormView.tsx`
**Depends on**: T22
**Reuses**: `useHomeService`, `TimeField`, `RatingField`, `nightDuration`
**Requirement**: UIR-03 (AC7), UIR-05 (AC3 flow), UIR-08 (AC1-AC4)

**Done when**:

- [x] C35, C71, C72, C73, C74 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): night form prefilled, named and timed`

---

### T24: Check-in form in the new direction

**What**: `copy.checkin.anchors.sleepQuality` = péssima/muito bem with `goodEnd="max"`; Estresse/Fadiga/Dor `goodEnd="min"`; `CheckinFormPage` reads the home query and prefills today's check-in with the replace notice and "Corrigir o check-in"; sends `sleepQuality` as told; on success navigates with `checkinNotice(answer)`.
**Where**: `daruma-web/src/features/checkin/CheckinFormView.tsx`
**Depends on**: T23
**Reuses**: `RatingField`, `useHomeService`, `checkinNotice`
**Requirement**: UIR-03 (AC6), UIR-05 (AC5 flow), UIR-08 (AC5)

**Done when**:

- [x] C34, C75 tests green
- [x] Gate check passes: build (`cd daruma-web && pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma-web): check-in that reads like its words`

---

### T25: Semana as a grid of its own week

**What**: `features/week/utils/weekGrid.ts` (U9 marks + detail lines, the wake line with `formatDuration`) and `saudeLine.ts`; `AgendaPanel` renders rows as disclosure buttons with the four columns; `WeekView`: closed week = summary only, current week's summary titled "Semana passada (dd/mm)", suggestions only when sent; `HabitList` shows "guardada(s)" with a balance and "usada(s)"/"folga ganha" otherwise; `WeekNav` with chevrons and the range in the secondary role.
**Where**: `daruma-web/src/features/week/utils/weekGrid.ts`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `weekdayDay`, `formatDuration`, `HabitList`
**Requirement**: UIR-06 (AC2, AC3, AC7, AC8, AC9)

**Done when**:

- [x] C52, C53, C57, C58, C59 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): Semana as a week grid with its own summary`

---

### T26: Ficha with sparklines, units and a pressed companion choice

**What**: `AttributeCard` summary in the body role with the hero number in `stat`; Vigor "<v>/100", VO2max "ml/kg/min"; `Sparkline` per attribute with "Vigor 50 → 52" style ends; `CompanionPicker` chosen = accent pressed + `aria-pressed`; records with `withUnit`.
**Where**: `daruma-web/src/features/sheet/components/AttributeCard.tsx`
**Depends on**: T25
**Reuses**: `Sparkline`, `trimSeries`, `withUnit`
**Requirement**: UIR-09 (AC1), UIR-10 (AC6), UIR-11 (AC6)

**Done when**:

- [x] C76, C81, C87 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): Ficha with values on its charts and units on its numbers`

---

### T27: Treino progression with its values

**What**: `ProgressionPanel` uses `Sparkline` with "108 kg → 120 kg" ends; sets and loads through `withUnit` so "60 kg" never breaks.
**Where**: `daruma-web/src/features/training/components/ProgressionPanel.tsx`
**Depends on**: T26
**Reuses**: `Sparkline`, `withUnit`
**Requirement**: UIR-09 (AC2)

**Done when**:

- [x] C88 test green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): Treino progression shows from where to where`

---

### T28: Conta in panels and Perfil with one kind of button

**What**: `AccountView`: Perfil, Meus dados and Apagar meus dados each in a `Panel` (delete in `danger` tone), copy per UIR-12, the version line last; Perfil's four section buttons `outline`.
**Where**: `daruma-web/src/features/account/components/AccountView.tsx`
**Depends on**: T27
**Reuses**: `Panel`, `Button`, `copy.account`
**Requirement**: UIR-10 (AC4, AC5), UIR-12 (AC1, AC2)

**Done when**:

- [x] C92, C80, C89, C90 tests green
- [x] Gate check passes: build (`cd daruma-web && pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma-web): Conta in panels with honest export and delete texts`

---

### T29: Pixel app icon and the night theme colour

**What**: `.specs/features/daruma-ui-review/assets/icon/generate_icon.py` draws the Daruma doll on a 32×32 grid in the sprite generator's style (outline `3b2a2a`, rect runs) on `#1c1626`, writing `daruma-web/public/daruma-icon.svg`; `vite.config.ts` manifest colours, `pwa-assets.config.ts` background and the `theme-color` meta use `--background`; `src/appIcon.test.ts` checks the SVG (rects only, 32×32 viewBox, background rect) and that the three colours equal `--background` in `index.css`.
**Where**: `daruma-web/public/daruma-icon.svg`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `daruma-habitos/assets/sprites/generate.py`
**Requirement**: UIR-10 (AC7)

**Done when**:

- [x] C91 test green
- [x] Gate check passes: build (`cd daruma-web && pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma-web): pixel-art app icon on the night colour`

---

## Checks

**C1** - `index.css` defines the 21 semantic colour tokens, each with a distinct value (UIR-01, AC 1)
Proof: run daruma | ✓ design tokens > defines every semantic colour token with a distinct value

**C2** - Text tokens reach 4.5:1 on their surfaces and fills and `border-on-night` reach 3:1 on theirs (UIR-01, AC 2)
Proof: run daruma | ✓ design tokens > text tokens reach 4.5:1 and fills 3:1 on their surfaces

**C3** - The type scale holds size, line height and weight per role as listed, in `typeScale.ts` and `index.css` alike (UIR-01, AC 3)
Proof: run daruma | ✓ type scale > defines size, line height and weight per role as the spec lists

**C4** - `Text` uses Pixelify Sans only for display, headline, title and stat (UIR-01, AC 4)
Proof: run daruma | ✓ Text > uses the pixel font only for display, headline, title and stat

**C5** - `numeric` adds `tabular-nums` and leaves the family unchanged (UIR-01, AC 5)
Proof: run daruma | ✓ Text > numeric adds tabular digits without changing the family

**C6** - The pixel font has ligatures and synthetic bold off and only weight 400 is imported (UIR-01, AC 6)
Proof: run daruma | ✓ type scale > pixel font has ligatures and synthetic bold off and loads only weight 400

**C7** - Lint refuses `gap-5` and `p-1.5` and accepts `gap-6` and `p-4` (UIR-01, AC 7)
Proof: run daruma | ✓ spacing scale > refuses steps outside 0, 1, 2, 3, 4 and 6

**C8** - `--px` is 2px and the pixel utilities draw from it in solid `border` with no translucent black (UIR-01, AC 8)
Proof: run daruma | ✓ design tokens > draws pixel borders and the raised shadow from --px in solid border

**C9** - Each of the six icons is crisp rects on an 8×8 grid, `aria-hidden` unless labelled (UIR-01, AC 9)
Proof: run daruma | ✓ Icon > draws each icon as crisp rects on an 8 by 8 grid, hidden unless labelled

**C10** - The Storybook vitest project runs every story with a11y in error mode and passes (UIR-01, AC 10)
Proof: cd daruma-web && pnpm exec vitest run --project=storybook

**C11** - Every component file under `src/components/` has a sibling story (UIR-01, AC 11)
Proof: run daruma | ✓ design system files > every component under src/components has a sibling story

**C12** - The README names every token group, type role and component (UIR-01, AC 12)
Proof: run daruma | ✓ design system files > the README names every token group, type role and component

**C13** - A pressed button moves down two `--px` without its shadow; a disabled one is `surface-sunken`/`ink-muted` with no opacity class (UIR-02, AC 1)
Proof: run daruma | ✓ Button > sinks when pressed and greys out without opacity when disabled

**C14** - `Button` and `LinkButton` offer primary (`action`), outline (`surface`) and danger (`danger`) (UIR-02, AC 2)
Proof: run daruma | ✓ Button > offers primary, outline and danger in Button and LinkButton

**C15** - `Panel` draws the gold, danger and good insets by tone (UIR-02, AC 3)
Proof: run daruma | ✓ Panel > draws the default, danger and success insets

**C16** - A success `Notice` is `role="status"` with the check icon; an error one `role="alert"` with the x icon (UIR-02, AC 4)
Proof: run daruma | ✓ Notice > success is a status with a check and error an alert with an x

**C17** - `EmptyState` shows its sentence in the secondary role and its link (UIR-02, AC 5)
Proof: run daruma | ✓ EmptyState > shows the sentence and the next-step link

**C18** - `LoadingState` shows the normal companion with the blink class and a status "Abrindo o Daruma…" (UIR-02, AC 6)
Proof: run daruma | ✓ LoadingState > shows the blinking normal companion with the loading status

**C19** - A failed sprite falls back to `<animal>-normal.svg`, and `ORGULHOSO` builds `cat-orgulhoso.svg` (UIR-02, AC 7)
Proof: run daruma | ✓ Companion > falls back to the normal sprite and lower-cases the mood

**C20** - `Meter` fills `energy`, `health`, `habit`, `bad` by tone, and a habit at its target fills `good` (UIR-02, AC 8)
Proof: run daruma | ✓ Meter > fills with its tone and turns good when a habit reaches its target

**C21** - Rating digits use the option role and the good end's anchor is `text-good` for `goodEnd` min and max (UIR-02, AC 9)
Proof: run daruma | ✓ RatingField > draws digits in the option role and colours the good end

**C22** - Picking an option checks its radio and draws it pressed in accent (UIR-02, AC 10)
Proof: run daruma | ✓ RatingField > renders the selected option pressed and checked

**C23** - Form fields set `color-scheme: light` in panels and the select shows the chevron icon with `appearance-none` (UIR-02, AC 11)
Proof: run daruma | ✓ form fields > use the light colour scheme and a pixel chevron on the select

**C24** - `PageHeader` renders an `h1` in the headline role and a back link "Voltar para Início" with the arrow (UIR-02, AC 12)
Proof: run daruma | ✓ PageHeader > renders the title as h1 and the back link

**C25** - `NavBar` is `fixed bottom-0` full width on `bg-background` with safe-area padding (UIR-02, AC 13)
Proof: run daruma | ✓ NavBar > is fixed, full width and opaque at the bottom with safe-area padding

**C26** - `/noite` and `/checkin` mark Início, `/treino` Ficha, `/perfil` Conta, and a tab route itself (UIR-02, AC 14)
Proof: run daruma | ✓ activeTab > maps child routes to their parent tab

**C27** - With values 108 and 120 the Sparkline writes "108 kg → 120 kg" and its first column is the first value, leading empty months dropped (UIR-02, AC 15)
Proof: run daruma | ✓ Sparkline > writes first and last values and starts at the first value

**C28** - With one value the Sparkline shows only "120 kg" and no svg (UIR-02, AC 16)
Proof: run daruma | ✓ Sparkline > shows only the value with fewer than two points

**C29** - `POST /api/daruma/checkin` with `sleepQuality` 7 stores 1 (and 1 stores 7) (UIR-03, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#sleepQualityIsToldHighIsGoodAndStoredHooper' -Dsurefire.skip=true

**C30** - `registrar_checkin` with `qualidade_sono` 6 stores 2 (UIR-03, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarCheckinStoresEightMinusQualidadeSono' -Dsurefire.skip=true

**C31** - A row stored with `sleep_quality` 1 before the change is read as "muito bem" by the divergence notice (UIR-03, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#aStoredRowIsReadOnTheHooperScale' -Dsurefire.skip=true

**C32** - A stored 2 is answered as `sleepQuality` 6 (UIR-03, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#answerTellsTheStoredRatingBack' -Dsurefire.skip=true

**C33** - The tool schema says "Qualidade do sono: 1 péssima a 7 muito bem." and the narration reads "qualidade do sono 6 de 7 (7 é muito bem)" (UIR-03, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarCheckinDescribesAndNarratesQualityHighIsGood' -Dsurefire.skip=true

**C34** - The check-in form labels Qualidade do sono péssima/muito bem with 7 in good and the other three nenhum(a)/máximo(a) with 1 in good (UIR-03, AC 6)
Proof: run daruma | ✓ CheckinFormPage > labels each rating with its ends and colours the good one

**C35** - Como acordou reads péssimo at 1 and ótimo at 5, with 5 in good (UIR-03, AC 7)
Proof: run daruma | ✓ NightFormPage > labels Como acordou from péssimo to ótimo with ótimo in good

**C36** - An unrecorded night after the first record counts the window's mean debt (UIR-04, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#unrecordedNightCountsTheWindowMeanFromTheFirstRecord' -Dsurefire.failIfNoSpecifiedTests=true

**C37** - Nights before the first recorded v1 night add no debt (UIR-04, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#nightsBeforeTheFirstRecordAddNoDebt' -Dsurefire.failIfNoSpecifiedTests=true

**C38** - No recorded night in the last 7 gives "sem dados" even with older records (UIR-04, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#noRecordInTheLastSevenIsSemDados' -Dsurefire.failIfNoSpecifiedTests=true

**C39** - Recording a night no worse than the window's mean never lowers Energia; the spec's example gives 100 before and 97 after a 7 h 15 night only when it is worse than the mean (UIR-04, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#recordingANightNoWorseThanTheMeanNeverLowersEnergia' -Dsurefire.failIfNoSpecifiedTests=true

**C40** - The golden values hold under `Rules` version 4 (UIR-04, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#goldenValuesUnderRulesV4' -Dsurefire.failIfNoSpecifiedTests=true

**C41** - The Energia reason ends with "(2 noites sem registro contadas pela sua média)" and "(1 noite ...)" in the singular (UIR-04, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='HomeIT#energiaReasonNamesNightsCountedByTheMean' -Dsurefire.skip=true

**C42** - A night answer carries Energia before and after, `shortfallMinutes` 15 for 7 h 15 and the Sono week (start, done, target, good) (UIR-05, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#answerCarriesEnergiaShortfallAndSleepWeek' -Dsurefire.skip=true

**C43** - A check-in answer carries Fadiga and Estresse even when Início hides them (estresse 3 → 33) (UIR-05, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#answerCarriesFadigaAndEstresse' -Dsurefire.skip=true

**C44** - The night notice reads "Noite de 06/12 registrada · 2/3 · boa · semana de 30/11: sono 5/5" (UIR-05, AC 3)
Proof: run daruma | ✓ nightNotice > writes the points and the week the night counts in

**C45** - The second line reads "Energia 83 → 81 · faltaram 15 min", "· sono completo" at 0, and is absent while sem dados (UIR-05, AC 4)
Proof: run daruma | ✓ nightNotice > writes the Energia line with the shortfall or sono completo

**C46** - The check-in notice reads "Check-in registrado · Fadiga 35 · Estresse 33" (UIR-05, AC 5)
Proof: run daruma | ✓ checkinNotice > writes Fadiga and Estresse

**C47** - Início shows the record notice as a success status with the check icon (UIR-05, AC 6)
Proof: run daruma | ✓ HomePage > shows the record notice as a success status

**C48** - Points read "2/3 · boa" and "1/3 · abaixo da meta" (UIR-05, AC 8)
Proof: run daruma | ✓ nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta

**C49** - `registrar_noite` narration adds "Energia 83 → 81." (UIR-05, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#sleepNarrationAddsTheEnergiaChange' -Dsurefire.failIfNoSpecifiedTests=true

**C50** - A good week's achievement reads "Semana de 30/11: boa de sono" (UIR-05, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#goodWeekAchievementNamesItsWeek' -Dsurefire.failIfNoSpecifiedTests=true

**C51** - A past or future week answers no suggestions; the current week keeps them (UIR-06, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#otherWeeksCarryNoSuggestions' -Dsurefire.skip=true

**C52** - A closed week shows its summary and no "Hábitos da semana" panel nor Sugestões (UIR-06, AC 2)
Proof: run daruma | ✓ WeekPage > shows a closed week as its summary only

**C53** - The current week titles the summary "Semana passada (30/11)" (UIR-06, AC 3)
Proof: run daruma | ✓ WeekPage > titles the current week's summary Semana passada

**C54** - A future week answers `summary: null` (UIR-06, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#futureWeekHasNoSummary' -Dsurefire.skip=true

**C55** - Outside the current week every habit answers `folgas: null` with `folgaUsed`/`folgaEarned`; the current week answers the balance (UIR-06, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#otherWeeksCarryNoFolgaBalance' -Dsurefire.skip=true
Proof: run daruma | ✓ WeekPage > shows folgas used and earned, never kept, outside the current week

**C56** - Friday's night woken Saturday 06:25 answers `wokeAt` 06:25 and `wakeTarget` 08:00 (Saturday's), drift −95 (UIR-06, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#dayNightCarriesTheWakeTimeAndTargetOfTheWakeDay' -Dsurefire.skip=true

**C57** - `weekGrid` marks ✓, ✗, the routine letter, "–" and "F" as U9 decides, and the wake line reads "acordou 06:25 · alvo 08:00 · 1 h 35 antes" (UIR-06, AC 7)
Proof: run daruma | ✓ weekGrid > marks each column as decided
Proof: run daruma | ✓ weekGrid > writes the wake line against the target of the day the player woke

**C58** - Tapping a day expands its detail (`aria-expanded` true) and a second tap collapses it (UIR-06, AC 8)
Proof: run daruma | ✓ WeekPage > expands and collapses a day's detail

**C59** - Saúde reads "sem mudança (92/100)", "sem mudança (já no máximo)" at 100, and "+3 → 100/100" / "−8 → 92/100" (UIR-06, AC 9)
Proof: run daruma | ✓ saudeLine > writes no change, already at max and the signed change with the value

**C60** - The training suggestion reads "Faltam 4 treinos para a meta: planejados seg, qua, sex, sáb." and adds "; dias livres ter, qui" only when planned days are fewer than missing (UIR-06, AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SuggestionsTest#trainingLineListsPlannedThenFreeShortDays' -Dsurefire.failIfNoSpecifiedTests=true

**C61** - Início renders notice, companion, Hoje, Condições, Hábitos da semana and Conquistas in that order (UIR-07, AC 1)
Proof: run daruma | ✓ HomePage > orders the notice, companion, Hoje, Condições, Hábitos and Conquistas

**C62** - The companion panel shows "Orgulhoso · Semana de 30/11: boa de leitura", and only "Normal" without a reason (UIR-07, AC 2)
Proof: run daruma | ✓ HomePage > shows the mood with its reason

**C63** - A recorded night shows "Noite de 06/12 · 2/3 · boa" with the check and a "Corrigir" link to /noite (UIR-07, AC 3)
Proof: run daruma | ✓ HomePage > shows a recorded night with Corrigir

**C64** - An unrecorded night shows "Noite de 06/12 ainda sem registro" linking to /noite, and a new player "Nenhuma noite registrada ainda" (UIR-07, AC 4)
Proof: run daruma | ✓ HomePage > shows the expected night as not recorded, or no night at all for a new player

**C65** - A pending check-in is one "Fazer o check-in" link with the still question under it, and no "Ainda?" heading exists (UIR-07, AC 5)
Proof: run daruma | ✓ HomePage > shows one check-in row with the still questions under it

**C66** - A done check-in shows "Check-in feito" with the check and "Corrigir" to /checkin (UIR-07, AC 6)
Proof: run daruma | ✓ HomePage > shows a done check-in with Corrigir

**C67** - A planned routine shows "Hoje: rotina A · Empurrar" linking to /treino (UIR-07, AC 7)
Proof: run daruma | ✓ HomePage > shows today's planned routine

**C68** - Energia fills `energy`, Saúde `health`, Fadiga and Estresse `bad`, a habit at its target `good` (UIR-07, AC 8)
Proof: run daruma | ✓ HomePage > fills each bar with its meaning

**C69** - Habits read "Sono", "Treino", "Leitura" (UIR-07, AC 9)
Proof: run daruma | ✓ HomePage > shows habit names in sentence case

**C70** - A condition shows its end only inside its exit sentence; no "até dd/mm" label (UIR-07, AC 10)
Proof: run daruma | ✓ HomePage > states a condition's end once

**C71** - /noite prefills Acordou 06:30 from today's target and Dormiu 23:20 from the last night, empty when absent (UIR-08, AC 1)
Proof: run daruma | ✓ NightFormPage > prefills from today's wake target and the last sleep time

**C72** - The form names "Noite de dom 06/12 → seg 07/12" and "outra noite" reveals the date field (UIR-08, AC 2)
Proof: run daruma | ✓ NightFormPage > names the night and reveals the date on outra noite

**C73** - With 23:20 and 06:35 filled the form shows "7 h 15" (UIR-08, AC 3)
Proof: run daruma | ✓ NightFormPage > shows the duration while both times are filled

**C74** - A recorded night opens with its values, "Noite de 06/12 já registrada (23:20–06:35). Registrar de novo substitui." and "Corrigir a noite" (UIR-08, AC 4)
Proof: run daruma | ✓ NightFormPage > opens a recorded night with its values and the replace notice

**C75** - Today's check-in opens with its ratings, the replace notice and "Corrigir o check-in" (UIR-08, AC 5)
Proof: run daruma | ✓ CheckinFormPage > opens today's check-in with its ratings and the replace notice

**C76** - Ficha's attribute charts write their ends ("Vigor 50 → 52") over the months with data (UIR-09, AC 1)
Proof: run daruma | ✓ SheetPage > draws each attribute's sparkline with its first and last values

**C88** - Treino's progression writes "108 kg → 120 kg" (UIR-09, AC 2)
Proof: run daruma | ✓ TrainingPage > draws each progression with its first and last e1RM in kg

**C77** - Each signed-in route shows its `h1` title (Início, Ficha, Semana, Conta, Treino, Perfil, Registrar a noite, Check-in) (UIR-10, AC 1)
Proof: run daruma | ✓ AppRouter > shows each screen's title in its header

**C78** - Noite and Check-in link back to Início, Treino to Ficha, Perfil to Conta (UIR-10, AC 2)
Proof: run daruma | ✓ AppRouter > links secondary screens back to their parent

**C79** - "Daruma" appears in the display role on login and on no signed-in screen (UIR-10, AC 3)
Proof: run daruma | ✓ AppRouter > shows the Daruma brand only on the login screen

**C92** - Conta has three panels, Apagar in the danger tone, and the version line last; Início shows no version (UIR-10, AC 4)
Proof: run daruma | ✓ AccountPage > puts each section in a panel with delete in danger and the version last

**C80** - Perfil's four section buttons are outline; no screen has more than one primary (UIR-10, AC 5)
Proof: run daruma | ✓ ProfilePage > uses outline buttons for its four sections
Proof: run daruma | ✓ AppRouter > gives every signed-in screen at most one primary button

**C81** - The chosen companion is `aria-pressed` with the accent pressed style, never `bg-action` (UIR-10, AC 6)
Proof: run daruma | ✓ SheetPage > marks the chosen companion pressed in accent

**C91** - The icon is a 32×32 SVG of rects only with a background rect in `--background`, and the manifest, `pwa-assets` and `theme-color` colours equal `--background` (UIR-10, AC 7)
Proof: run daruma | ✓ app icon > is 32 by 32 rects on the background colour and the theme colour matches

**C82** - `formatDuration` writes 45 → "45 min", 95 → "1 h 35", 144 → "2 h 24", 180 → "3 h" (UIR-11, AC 1)
Proof: run daruma | ✓ formatDuration > writes 45 min, 1 h 35, 2 h 24 and 3 h

**C83** - The Energia reason reads "Faltaram 2 h 24 de sono nas últimas 7 noites." (UIR-11, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='HomeIT#energiaReasonWritesHoursAndMinutes' -Dsurefire.skip=true

**C84** - `withUnit` joins "60" and "kg" with U+00A0 (UIR-11, AC 3)
Proof: run daruma | ✓ withUnit > joins number and unit with a no-break space

**C86** - Copy writes "1 página" and "1.234 páginas" (UIR-11, AC 4)
Proof: run daruma | ✓ copy > writes 1 página and 1.234 páginas

**C85** - A Dor muscular ending tomorrow exits "Passa amanhã, ou quando você disser no check-in que a dor passou." and today's "Passa hoje, ..." (UIR-11, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#dorExitNamesTheEndRelativeToToday' -Dsurefire.failIfNoSpecifiedTests=true

**C87** - Ficha writes "Vigor 52/100" and "VO2max 51,3 ml/kg/min" (UIR-11, AC 6)
Proof: run daruma | ✓ SheetPage > writes Vigor out of 100 and VO2max with its unit

**C89** - Meus dados reads the export sentence of UIR-12 AC1 (UIR-12, AC 1)
Proof: run daruma | ✓ AccountPage > says export covers everything Daruma keeps

**C90** - Apagar meus dados reads the delete sentence of UIR-12 AC2 (UIR-12, AC 2)
Proof: run daruma | ✓ AccountPage > says delete covers everything and keeps the account

---

## Handoff

The feature's live state, written as it happens - a compaction gives no warning.

**Settled mid-build:** B1 (taken on the user's behalf): (1) Tailwind 4.3.5 supports `--text-<role>--font-weight`, so the type roles are `text-<role>` classes with size, line height and weight from `@theme` tokens; `mergeClasses.ts` registers the roles as a `font-size` group in tailwind-merge (else `text-secondary text-muted` loses the size). (2) Token values moved from the design's start values where the contrast test demanded: `ink-muted #5a4432`, `health #2f6b4a`, `energy #a04e0b`, `habit #2f5f9a`, `good #356c10`, `bad #7a3d8a`; `border #30211f` and `ring #fff9ee` changed so all 21 tokens are distinct. The test also holds `ink-muted` on `surface-sunken`, `danger` and `good` on `surface` to 4.5:1. (3) Spacing: `gap-5`/`gap-8` became `gap-6`, `gap-0.5` `gap-1`, `gap-1.5`/`mb-1.5` `gap-2`/`mb-2`. (4) Storybook: no chromatic addon, telemetry off, port 6007, stories exempt from the i18next literal rule; CI `daruma-web` job got the cached Playwright steps; `pnpm install` deduped some unrelated entries of `pnpm-lock.yaml`. (5) `WeekNav` uses `Link` + `buttonVariants` + `Icon` because `LinkButton` only takes string children; T10/T25 may revisit. (6) Button disabled/pressed use `not-disabled:active:pixel-pressed` (works for `<a>` too). (7) `designSystem.test.ts` allowlist now lists what still has no story; each task that adds a story removes its entry (T5 removed Button, LinkButton). B2 (taken on the user's behalf): (8) `Panel` tone is a `--panel-inset` custom property read by `pixel-panel` (gold when unset); `LoadStates.tsx` is gone, replaced by `feedback/LoadingState.tsx` and `feedback/LoadFailedView.tsx` (error `Notice` plus retry button); the five pages import them. `animate-blink` is a `--animate-blink` theme token (`steps(2, jump-none)`, off under `motion-reduce`). (9) `Companion` falls back per wanted path (state keyed by the failed path, so one fallback and no loop); `spritePath` takes `Mood | Uppercase<Mood>`. (10) `Meter.tone` is required; callers pass energy/health/bad/habit. A habit-tone meter at `value >= max` fills `good`. (11) `RatingField.goodEnd` is required: check-in ratings pass `"min"` TODAY (the anchors still read "muito bem" at 1 for sleepQuality) and Noite passes `"max"`; T24 must flip sleepQuality to `"max"` together with its anchors. `YesNoField` got the pressed look too. (12) Form fields share `fieldClassName.ts` (`scheme-light`, disabled look); `TimeField` wraps `FormField type="time"` and replaced the two Noite time fields and the seven wake fields of Perfil; `FormField`/`SelectField` gained `disabled`. (13) `NavBar`, `PageHeader`, `activeTab` live in `components/navigation/`, `ActionRow` in `components/list/` (as design says); `AppNav` is untouched until T20, `copy.app.nav.backTo` added. (14) `Sparkline` + `trimSeries` replace `AreaChart` (deleted); Ficha callers use `formatNumber`, Treino `copy.chart.kg`; T26/T27 set the final copy. `copy.chart.range` writes "first → last". (15) HomePage.test waited on `findByRole("img")`, which the loading companion now satisfies: it waits for the "Hoje" heading instead (no assertion weakened). (16) `designSystem.test.ts` has no allowlist any more (C11 plain); it also holds the README check (C12). Storybook's first run after a dependency change can print one transient browser error; a rerun is clean. B3 (taken on the user's behalf): (17) `RecordFeedbackService` is two services, `sleep.service.SleepFeedbackService` and `checkin.service.CheckinFeedbackService`: `ArchitectureTest` bars a `character.service` class from touching `sleep.response`/`checkin.response`; each calls `CharacterService.view` before and after its write inside one transaction, and both have a `(ref, command, now)` overload for tests. `SleepRecordedResponse.of` computes `shortfallMinutes` itself; `withFeedback` adds Energia and the Sono week. (18) Energia: `imputedNights` counts only nights costing a mean above 0; the reason ends ". (n noites sem registro contadas pela sua média)" ("1 noite sem registro contada" singular); `StatusEngine.energia` has a 3-arg overload taking the first recorded night from the map. Golden test keeps its v3 entries and adds v4 (values equal, suggestions text changed in T18). (19) `Durations.hoursAndMinutes` ("2 h 24", "45 min", "3 h") is on the backend; `Habit.displayName()`; `RelativeDay.of/in` ("hoje", "amanhã", "dd/MM", "em dd/MM"); `SettingsHistory.wakeTarget(day)`; `WeekEngine.saudeAfter`; `Companion.reason`. (20) API shapes for B4: `HomeResponse.gameDay`, `companion.reason`, `today` = {expectedNight, anyNight, night{night,points,good,sleptAt,wokeAt,wakeFeeling}, checkin (a `CheckinResponse` in the told scale or null), wakeTarget, lastSleptAt, routine{code,name}, workouts, pages}; `HabitResponse.name`, `folgas` null outside the current week; `WeekResponse.gameDay/current`, `days[].night.wokeAt/wakeTarget`, `summary.saudeAfter`; `SleepRecordedResponse.energiaBefore/energiaAfter/shortfallMinutes/sleepWeek{weekStart,done,target,good}`; `CheckinResponse.fadiga/estresse`. Rules version is 4 (stamped on new facts; the ITs that asserted 3 now assert 4). (21) T19 already flipped the check-in form's Qualidade do sono (anchors péssima/muito bem, `goodEnd="max"` for it only) because the API now reads the told direction; T24 keeps that and adds the rest. The folga balance is `?? 0` in `HabitList` until T25.
(22) B4 (T20-T24, T24 finished by a second worker after the first was OOM-killed): T24 kept `goodEnd` per field (`max` for sleepQuality, `min` for the rest, already so since T19); the form's Panel lost its title because the shell header (T20) names the screen, as Noite did; `emptyCheckinForm` became `checkinFormDefaults(questions, recorded)`; copy gained `checkin.alreadyDone` and `checkin.correct`; the still answers stay empty on a corrected check-in. The check-in page test used `findByRole("group", { name: "Fadiga" })` as its ready signal and timed out now and then: findByRole recomputes the accessible tree of the whole DOM on every poll, and under load that alone outlasted the 1000 ms default while the home answer was already in. The load itself came from `vite.config.ts`: `pnpm test` ran one jsdom worker per core beside the Storybook Chromium and starved `findBy*` polls in several files at random (Week, Training, Início failed in different runs); `maxWorkers` is now `process.env.CI ? 2 : "25%"` as in the findraco frontend, and three full runs were green. It now waits on `findByText("Fadiga")` (cheap) and queries roles once afterwards; no timeout changed. B5 note: other page tests that wait with `findByRole(..., { name })` as the ready signal can flake the same way. (23) B5 (T25-T29, taken on the user's behalf): `weekGrid` also reads a legacy day (`FIZ` → ✓, `FALHEI` → ✗ in Noite) and lets a folga "F" override the mark of its habit's column; the day detail shows the wake line only when the day has a night (else "acordar hh:mm" of the plan). The agenda row is a button with `aria-expanded`; the detail list is unmounted while closed. `WeekView` shows "Hábitos da semana" only for the current week and titles the summary "Semana passada (dd/mm)" when the week is current and not Sunday; Sunday keeps "Resumo da semana que termina", other weeks "Resumo da semana fechada". `HabitList` prints "n folga(s) guardada(s)" with a balance, "n folga(s) usada(s)" without. `Sparkline` got an optional `name` ("Vigor 50 → 52"); `AttributeCard.summary` is `{ before, hero, after }` with the hero number in `stat`. `copy.chart.kg` joins with NBSP and also writes session loads and the e1RM of a lift. The `CompanionPicker` stays `outline` and takes the pressed look from `aria-pressed:` classes. Conta's Perfil panel has the link "Abrir o perfil" (the panel title is "Perfil"); `VersionFooter` is deleted and the login screen no longer shows the version either (U21: Conta only). Icon: `generate_icon.py` writes `public/daruma-icon.svg`, background `#1c1626` (`--pal-night`), the manifest, pwa-assets and `theme-color` follow; the old ink `#1b1412` is gone. Page tests of Semana, Ficha and Perfil now wait on `findByText`.
**Deferred by Lucas (2026-12-07):** Verifier finding 1 (UIR-04 AC4) stays open in behaviour: recording a night older than the first recorded v1 night moves the mean-imputation boundary back and can lower Energia (throwaway: 92 → 68). Only bites in a player's first 14 nights and only on backfill. Lucas keeps the mean rule and will decide the boundary later (options weighed: count from account creation; revert to not imputing).
**Dispatched:** B1 (T1–T5) worker; B2 (T6–T12) worker; B3 (T13–T19) worker; B4 (T20–T24) worker; B5 (T25–T29) worker
**Walked:** 2026-12-07, Chromium 390×844 (Playwright, DPR 1), the branch's backend (`spring-boot:run`, own Postgres 16 container, port 3100) behind a static build of `daruma-web` on 5180; every PNG in `walk/` (an `-end` file is the same screen scrolled to the bottom) was read and the DOM was audited by script (pixel-font text with a digit under 24 px, `h1`, `aria-current` tab, last content against the nav top, `.bg-action` count, scroll width). Data: two accounts made through `POST /api/findraco/user`. `new` has nothing recorded. `full` was seeded by SQL into schema `daruma` (the app has no REST write for history or training): dog companion, born 1990-05-10, wake 06:30 on weekdays and 08:00 on weekends, 25 nights from 09/11 to 05/12 (a third of them late, two missing), check-ins on alternate days and daily from 01/12, gym Smart Fit with routines A, B, C planned Mon/Wed/Fri, 11 sessions in the four weeks from 09/11, 23 days of reading of a 220-page book, weights, one VO2max. Game day Monday 07/12; the expected night 06/12 and today's check-in were left empty, then recorded through the app's own forms (night 4 of 5, check-in 6/3/2/2). States: login empty `01-login`; Início new player `02-inicio-novo` (as `new`); Início populated `03-inicio-populado`; Noite empty and prefilled (23:00, 06:30) `04-noite-vazia`; Início after the night with the notice `05-noite-resposta`, and the next visit without it `07-inicio-apos-noite`; Noite recorded `06-noite-registrada`; Check-in empty `08-checkin-vazio`; Início after the check-in with the notice `14-checkin-resposta` and without `15-inicio-apos-checkin`; Check-in done `09-checkin-feito`; Semana current `10-semana-atual`, previous closed `11-semana-anterior` (30/11), two back `12-semana-duas-atras` (23/11, a good week in green), next `13-semana-proxima`, each reached by `?start=`; Ficha `20-ficha`; Treino `21-treino`; Conta `22-conta`; Perfil `23-perfil`. Result: all 17 states pass every criterion. No digit in the pixel font is under 24 px (the sizes in use are 24, 32 and 48; every smaller digit is Nunito). Every screen has an `h1` and a lit tab (Início, Ficha, Semana or Conta; Noite and Check-in light Início, Treino lights Ficha, Perfil lights Conta); the login has neither by design. Nothing sits under the nav: at the end of the scroll the last content ends 16 to 58 px above it, and no page scrolls sideways (scrollWidth 390). One primary button at most: login "Entrar", Noite "Registrar" or "Corrigir a noite", Check-in "Registrar o check-in" or "Corrigir o check-in"; Início, Semana, Ficha, Treino, Conta and Perfil have none (the Perfil buttons are outline). The good end of every rating scale is green: "ótimo" on Como acordou, "muito bem" on Qualidade do sono, "nenhum(a)" on Estresse, Fadiga and Dor muscular. Semana's five columns (day, Noite, Check-in, Treino, Leitura) fit at 390 px with the chevron; only the header "Check-in" wraps to "Check-/in". Minor, not fixed: that wrapped header; the Energia meter is orange (its own token, U16) and not green at a high value; "Semana de dd/mm" repeats under a summary title that already names the week. No fix commit was needed.

---

## Phase Execution Map

```
Phase 1 → Phase 2 → Phase 3 → Phase 4 → Phase 5 → Phase 6

Phase 1:  T1 → T2 → T3 → T4 → T5
Phase 2:  T6 → T7 → T8 → T9 → T10 → T11 → T12
Phase 3:  T13 → T14 → T15 → T16 → T17 → T18 → T19
Phase 4:  T20 → T21 → T22 → T23 → T24
Phase 5:  T25 → T26 → T27 → T28
Phase 6:  T29
```

Execution is strictly sequential. Batches B1-B5 as in the Execution Plan; the Verifier runs after T29 and `check_proofs.py`.
