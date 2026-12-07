# Daruma: edit the profile in the app Tasks

**Approved**: 2026-12-07 - user: "Ta, e a parte de fazer pelo app?" (unattended run delegated: "Não quero decidir nada")

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-perfil-app/spec.md` (approved 2026-12-07, unattended run)
**Design**: none (Medium: the design is inline in the spec's decisions U1-U17 and in the task `What` lines)
**Status**: Done
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; pnpm --filter daruma-web run lint; pnpm --filter daruma-web run build
**Run daruma**: cd daruma-web && pnpm exec vitest run --reporter=verbose

Backend proofs are lone Maven commands selecting one IT method in the exact `-Dit.test='Class#method'` form. Test class and method names, and the daruma-web `describe`/`it` texts, are the ones the Checks name: an implementer who renames one updates its check in the same commit.

Unattended run (user, 2026-12-07): no stop for approval; every gray area found during Execute is decided in favour of the spec and written under Handoff `**Settled mid-build:**` as "taken on the user's behalf". Work stays on branch `feat/daruma-perfil-app`; no push, no PR. Each backend task that changes the contract regenerates `backend/daruma-openapi.json` in its commit (`./mvnw verify -Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true`), and runs `./mvnw spotless:apply` first.

---

## Test Coverage Matrix

> Generated from codebase, project guidelines and spec. Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, `daruma-habitos/tasks.md` (Daruma's own matrix: pt-BR only, no Storybook). Lean testing (user preference): only behaviour that would really break.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma endpoints (controller + service + request/response) | integration (`*IT`, extends `AbstractDarumaIT`) | Each criterion of PERF-01 and PERF-02: happy path and each refusal, asserting status, problem type and the rows | `backend/src/test/java/com/lcs/daruma/profile/ProfileAppIT.java` | `./mvnw -B -q verify -Dit.test='ProfileAppIT' -Dsurefire.skip=true` |
| OpenAPI snapshot | integration (existing) | Regenerated with the contract, never weakened | `DarumaOpenApiSnapshotIT` | `./mvnw -B -q verify -Dit.test=DarumaOpenApiSnapshotIT -Dsurefire.skip=true` |
| daruma-web service hooks | unit through MSW | One test per endpoint: method, URL, body | `daruma-web/src/api/services/*.test.ts` | Run daruma |
| daruma-web business rules (`xxxForm.ts`, `lib/`) | unit | Each branch of a parser | `daruma-web/src/**/*.test.ts` | Run daruma |
| daruma-web containers (pages) | flow (`renderWithProviders`, MSW only, no `vi.mock` of our modules) | The decisions the Checks assign | `daruma-web/src/**/*Page.test.tsx`, `AppRouter.test.tsx` | Run daruma |
| daruma-web presentational components | none (no Storybook, D15) | - | - | - |
| Copy, paths, DTO types | none | build gate | - | Build |

## Gate Check Commands

> Gate policy (user, lean execute): per task only the tests of the files it touched (quick); the whole suite once at the end of each phase (build).

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT,DarumaOpenApiSnapshotIT' -Dsurefire.skip=true`; daruma-web: `cd daruma-web && pnpm exec vitest run <changed test files>` |
| Full | n/a - folded into Build at phase end | - |
| Build | Last task of each phase | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` (Phase 1); `pnpm --filter daruma-web run lint && pnpm --filter daruma-web run build && cd daruma-web && pnpm exec vitest run` (Phase 2) |

---

## Execution Plan

### Phase 1: API

```
T1 → T2 → T3 → T4 → T5
```

### Phase 2: App

```
T6 → T7 → T8 → T9 → T10 → T11
```

---

## Task Breakdown

### T1: Read the profile

**What**: `GET /api/daruma/profile` answers `ProfileDetailResponse` (U2-U4): a `ProfileReadService.profile(ref, zoneHeader)` read-only service that reads the profile, the targets row in force on the game's today (defaults when none, `effectiveFrom` null), the latest effective weight and the latest effective VO2max with its Cooper distance (new `MeasurementRepository` query), plus the route constant and the controller method; creates `ProfileAppIT` with the read tests.
**Where**: `backend/src/main/java/com/lcs/daruma/profile/service/ProfileReadService.java`
**Depends on**: None
**Reuses**: `CharacterService.home` read pattern, `SettingsHistory`, `ProfileResponse`, `WeightResponse`, `Vo2maxResponse`, `TargetsResponse`
**Requirement**: PERF-01

**Done when**:

- [x] C1-C4 pass
- [x] `backend/daruma-openapi.json` regenerated
- [x] Gate check passes: the quick backend gate
- [x] Test count: 4 tests in `ProfileAppIT`

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): read the whole profile in one call`

---

### T2: Write birth date and sex

**What**: `PUT /api/daruma/profile` with `UpdateProfileRequest(birthDate, sex)` (both nullable, `Sex` enum, an unknown sex is unreadable → 400) calling `ProfileService.configure(player, birthDate, sex, null, zone, now)` and answering `ProfileResponse`.
**Where**: `backend/src/main/java/com/lcs/daruma/profile/controller/ProfileController.java` (modify)
**Depends on**: T1
**Reuses**: `ProfileService.configure`, `UpdateCompanionRequest` style
**Requirement**: PERF-02 (AC1-AC3)

**Done when**:

- [x] C5-C7 pass
- [x] `daruma-openapi.json` regenerated
- [x] Gate check passes: the quick backend gate
- [x] Test count: 7 tests in `ProfileAppIT`

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): save birth date and sex from the app`

---

### T3: Write the targets

**What**: `PUT /api/daruma/profile/targets` with `UpdateTargetsRequest(trainingPerWeek, readingDaysPerWeek, wake)` (`@Min(1) @Max(7)` nullable integers, `Map<DayOfWeek, @Nullable LocalTime>` defaulting to empty) calling `ProfileService.setTargets` with a `TargetsCommand` whose `effectiveFrom` is null (this week's Monday) and answering `TargetsResponse`.
**Where**: `backend/src/main/java/com/lcs/daruma/profile/request/UpdateTargetsRequest.java`
**Depends on**: T2
**Reuses**: `ProfileService.setTargets`, `TargetsCommand`
**Requirement**: PERF-02 (AC4-AC6)

**Done when**:

- [x] C8-C10 pass
- [x] `daruma-openapi.json` regenerated
- [x] Gate check passes: the quick backend gate
- [x] Test count: 10 tests in `ProfileAppIT`

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): save the targets from the app`

---

### T4: Record the weight

**What**: `POST /api/daruma/profile/weight` with `RecordWeightRequest(kg, day)` (`@NotNull` kg, nullable day) calling `MeasurementService.recordWeight(..., NightSource.PWA, now)` and answering `WeightResponse`; the IT adds the read-only-token case.
**Where**: `backend/src/main/java/com/lcs/daruma/profile/request/RecordWeightRequest.java`
**Depends on**: T3
**Reuses**: `MeasurementService.recordWeight`, `SleepController` write pattern
**Requirement**: PERF-02 (AC7-AC9, AC13)

**Done when**:

- [x] C11-C13 and C17 pass
- [x] `daruma-openapi.json` regenerated
- [x] Gate check passes: the quick backend gate
- [x] Test count: 14 tests in `ProfileAppIT`

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): record the weight from the app`

---

### T5: Record the VO2max

**What**: `POST /api/daruma/profile/vo2max` with `RecordVo2maxRequest(source, value, cooperDistanceMeters, day)` (`source` `@Pattern(lab|watch|cooper)`, distance `@Min(500) @Max(5000)`) calling `MeasurementService.recordVo2max(..., NightSource.PWA, now)` and answering `Vo2maxResponse`. Last task of the phase: the build gate runs the whole backend `verify`.
**Where**: `backend/src/main/java/com/lcs/daruma/profile/request/RecordVo2maxRequest.java`
**Depends on**: T4
**Reuses**: `MeasurementService.recordVo2max`, `Vo2Source.parse`
**Requirement**: PERF-02 (AC10-AC12)

**Done when**:

- [x] C14-C16 pass
- [x] `daruma-openapi.json` regenerated
- [x] Gate check passes: the build backend gate (`./mvnw -B verify`)
- [x] Test count: 17 tests in `ProfileAppIT`

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): record the VO2max from the app`

---

### T6: The profile API in the app

**What**: DTO types (`ProfileDetailResponse` and the four write bodies/responses) in `dtos.ts`, `PROFILE_KEY` in `queryKeys.ts`, and `useProfileService` hooks `useGetProfile`, `useSaveProfile`, `useSaveTargets`, `useRecordWeight`, `useRecordVo2max` (each write invalidates `DARUMA_KEY`), with the MSW handlers `profile.handlers.ts`.
**Where**: `daruma-web/src/api/services/useProfileService.ts` (modify)
**Depends on**: Phase 1 complete
**Reuses**: `useChooseCompanion`, `useHomeService`, `sheet.handlers.ts`
**Requirement**: PERF-03, PERF-04

**Done when**:

- [x] `useProfileService.test.ts` has one test per route (GET, PUT profile, PUT targets, POST weight, POST vo2max): method, path, body, and the invalidation of the `daruma` queries after a write
- [x] Gate check passes: the quick web gate
- [x] Test count: 6 tests in `useProfileService.test.ts` (the companion test stays)

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): add the profile API hooks`

---

### T7: Form building blocks and copy

**What**: `SelectField` in `components/form`, `inputMode` on `FormField`, `parseDecimal` in `lib/numbers.ts` (comma or dot, empty or non-numeric → `NaN`), `PATHS.profile = "/perfil"`, and every Perfil text under `copy.profile` in `pt-BR.ts` (sections, labels, buttons, feedback sentences, validation messages, "Último" lines, weekday names).
**Where**: `daruma-web/src/components/form/SelectField.tsx`
**Depends on**: T6
**Reuses**: `FormField`, `Text`, `numbers.ts`
**Requirement**: PERF-03, PERF-04

**Done when**:

- [x] `numbers.test.ts` covers `parseDecimal`: "82,5" and "82.5" give 82.5, "" and "abc" give NaN
- [x] Gate check passes: the quick web gate, plus lint and build
- [x] Test count: `numbers.test.ts` gains 1 test

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): add the select field, decimal parsing and Perfil copy`

---

### T8: The Perfil page: load, Dados and Peso

**What**: `ProfilePage` (container: `useGetProfile`, loading and load-failed states, the four mutations), `ProfileView` (stacks the panels), `DadosPanel` and `PesoPanel` with `profileForms.ts` (zod schemas and mappers), each panel an independent form with its own button and feedback (U7, U8); the route is added in T11. Metas and VO2max panels follow in T9 and T10.
**Where**: `daruma-web/src/features/profile/ProfilePage.tsx`
**Depends on**: T7
**Reuses**: `NightFormView` form pattern, `recordErrorMessage`, `LoadStates`, `Panel`, `FormField`, `SelectField`
**Requirement**: PERF-03

**Done when**:

- [x] C19-C23 and C30-C32 pass (the refusal, offline and independence checks run on the Peso and Dados panels, the two that exist now)
- [x] Gate check passes: the quick web gate
- [x] Test count: 8 tests in `ProfilePage.test.tsx`

**Tests**: flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the Perfil page with Dados and Peso`

---

### T9: Metas

**What**: `MetasPanel` (training/week, reading days/week, seven wake times) and its schema/mapper in `profileForms.ts`, mounted in `ProfileView`.
**Where**: `daruma-web/src/features/profile/components/MetasPanel.tsx`
**Depends on**: T8
**Reuses**: `DadosPanel` pattern, `FormField` type time
**Requirement**: PERF-04

**Done when**:

- [x] C25-C26 pass
- [x] Gate check passes: the quick web gate
- [x] Test count: 10 tests in `ProfilePage.test.tsx`

**Tests**: flow
**Gate**: quick

**Commit**: `feat(daruma-web): edit the targets on Perfil`

---

### T10: VO2max, errors and independence

**What**: `Vo2maxPanel` (source select; value or Cooper distance by source) and its schema/mapper, mounted in `ProfileView`; the prefill and four-sections tests.
**Where**: `daruma-web/src/features/profile/components/Vo2maxPanel.tsx`
**Depends on**: T9
**Reuses**: `PesoPanel` pattern, `SelectField`
**Requirement**: PERF-04

**Done when**:

- [x] C18, C24 and C27-C29 pass (C18 and C24 need all four panels)
- [x] Gate check passes: the quick web gate
- [x] Test count: 15 tests in `ProfilePage.test.tsx`

**Tests**: flow
**Gate**: quick

**Commit**: `feat(daruma-web): record the VO2max on Perfil`

---

### T11: Route and links

**What**: the `/perfil` route inside `RequireSession`, a "Perfil" `LinkButton` on Conta, a "Completar o perfil" link under the Ficha's notice. Last task of the phase: the build gate runs lint, build and the whole web suite.
**Where**: `daruma-web/src/app/routing/AppRouter.tsx`
**Depends on**: T10
**Reuses**: `LinkButton`, `AccountView`, `SheetView`
**Requirement**: PERF-05

**Done when**:

- [x] C33-C35 pass
- [x] Gate check passes: the build web gate
- [x] Test count: +1 in `AccountPage.test.tsx`, +1 in `SheetPage.test.tsx`, 1 in the new `AppRouter.test.tsx`

**Tests**: flow
**Gate**: build

**Commit**: `feat(daruma-web): open Perfil from Conta and Ficha`

---

## Checks

**C1** - `GET /api/daruma/profile` answers birth date, sex, companion, the targets row in force (effective-from, training, reading, wake), the latest weight and the latest VO2max as stored (PERF-01, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#readsEverythingTheFormShows' -Dsurefire.skip=true

**C2** - A player with nothing stored reads nulls, companion `cat`, the default targets, a null effective-from and an empty wake (PERF-01, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#nothingStoredReadsNullsAndDefaults' -Dsurefire.skip=true

**C3** - A targets row that starts after today is not read; the newest row already started is (PERF-01, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#targetsReadAreTheRowAlreadyInForce' -Dsurefire.skip=true

**C4** - The VO2max read carries the Cooper distance for a Cooper run and null for another source (PERF-01, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#vo2maxReadCarriesTheCooperDistanceOnlyForCooper' -Dsurefire.skip=true

**C5** - `PUT /api/daruma/profile` with only `sex` stores it and keeps the birth date and the companion (PERF-02, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#putProfileChangesOnlyWhatIsSent' -Dsurefire.skip=true

**C6** - A birth date after today is refused with 422 `validation-failed` "Data de nascimento no futuro." and stores nothing (PERF-02, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#aBirthDateInTheFutureIsRefused' -Dsurefire.skip=true

**C7** - A sex other than M or F is refused with 400 and stores nothing (PERF-02, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#anUnknownSexIsRefused' -Dsurefire.skip=true

**C8** - `PUT .../targets` with only the training target stores a row from this week's Monday that copies reading and wake and leaves the older row unchanged (PERF-02, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#putTargetsStoresARowFromMondayCopyingTheRest' -Dsurefire.skip=true

**C9** - A training or reading target of 0 or 8 is refused with 422 and stores nothing (PERF-02, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#targetsOutOfRangeAreRefused' -Dsurefire.skip=true

**C10** - A wake time sent as null clears that weekday and keeps the others (PERF-02, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#aNullWakeTimeClearsThatDay' -Dsurefire.skip=true

**C11** - `POST .../weight` without a day stores the kg for today with source `pwa` and answers day and kg (PERF-02, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#weightIsStoredForTodayFromThePwa' -Dsurefire.skip=true

**C12** - 29 and 301 kg are refused with 422 "Peso inválido: use de 30 a 300 kg." and store nothing; 30 and 300 are accepted (PERF-02, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#weightOutsideTheRangeIsRefused' -Dsurefire.skip=true

**C13** - A weight for a day after today is refused with 422 "Esse dia ainda não chegou." and stores nothing (PERF-02, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#weightOfAFutureDayIsRefused' -Dsurefire.skip=true

**C14** - A `lab` VO2max of 48.2 is stored with source `lab` and answered as 48.2 (PERF-02, AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#vo2maxLabStoresTheValue' -Dsurefire.skip=true

**C15** - A Cooper run of 2800 m stores 51.3 with the distance 2800 (PERF-02, AC 11)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#cooperDistanceIsConverted' -Dsurefire.skip=true

**C16** - Cooper without a distance, a distance of 499 or 5001, a value of 9 or 91 and the source `treadmill` are each refused with 422 and store nothing (PERF-02, AC 12)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#vo2maxRefusalsStoreNothing' -Dsurefire.skip=true

**C17** - A token with only the read scope gets 403 on a write route (PERF-02, AC 13)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#aReadOnlyTokenCannotWrite' -Dsurefire.skip=true

**C18** - Opening Perfil fills birth date, sex, both targets and the seven wake times from the profile and shows "Último: 82,5 kg · 06/12" and "Último: 51,3 (teste de Cooper, 2800 m) · 01/12" (PERF-03, AC 1)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > fills every section and shows the latest weight and VO2max

**C19** - While loading the page shows "Abrindo o Daruma…"; a failed load shows the notice and "Tentar de novo" loads it again (PERF-03, AC 2)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > shows the load-failed notice and loads again on retry

**C20** - "Salvar dados" sends only the filled fields to `PUT /api/daruma/profile` and shows "Dados salvos." (PERF-03, AC 3)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > saves only the filled fields of Dados

**C21** - Empty Dados shows "Informe o nascimento ou o sexo." and sends nothing (PERF-03, AC 4)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > asks for the birth date or the sex when Dados is empty

**C22** - "Registrar peso" with "82,5" posts 82.5, shows "Peso de 82,5 kg registrado." and the new "Último" line (PERF-03, AC 5)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > records the weight typed with a comma and updates the last weight

**C23** - An empty weight, 29 and 301 show "Use de 30 a 300 kg." and send nothing (PERF-03, AC 6)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > refuses a weight outside 30 to 300 before sending

**C24** - The Dados, Peso, Metas and VO2max sections are four separate panels each with its own button (PERF-03, AC 3, AC 5)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > shows four sections with their own buttons

**C25** - "Salvar metas" sends both targets as numbers and the seven wake times (empty as null) and shows "Metas salvas. Valem a partir de segunda, 07/12." (PERF-04, AC 7)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > saves the targets with the seven wake times and names the Monday

**C26** - An empty target or 0 or 8 shows "Use de 1 a 7." and sends nothing (PERF-04, AC 8)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > refuses a target outside 1 to 7 before sending

**C27** - A watch source with 48,2 posts source `watch` and value 48.2 and shows "VO2max de 48,2 registrado." (PERF-04, AC 9)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > records a VO2max from the watch

**C28** - Picking Cooper swaps the value for the distance, posts `cooper` and 2800 and shows "VO2max de 51,3 registrado (teste de Cooper, 2800 m)." (PERF-04, AC 10)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > asks for the Cooper distance and shows the converted value

**C29** - A value of 9 or 91 shows "Use de 10 a 90." and a distance of 499 or 5001 shows "Use de 500 a 5000 m."; nothing is sent (PERF-04, AC 11)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > refuses a VO2max or a distance out of range before sending

**C30** - A refusal shows the rule's text in an alert and the typed values stay (PERF-04, AC 12)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > shows the rule's text when the API refuses a save and keeps the values

**C31** - An unreachable API shows "Sem conexão — nada foi registrado." and the typed values stay (PERF-04, AC 12)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > shows the offline notice when the API is unreachable

**C32** - Saving one section leaves what was typed and unsaved in another section as typed (PERF-04, AC 13)
Proof: run daruma | ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > keeps the unsaved values of the other sections

**C33** - Conta's "Perfil" link opens `/perfil` (PERF-05, AC 1)
Proof: run daruma | ✓ src/features/account/AccountPage.test.tsx > AccountPage > opens Perfil from the link

**C34** - The Ficha's "Complete o perfil" notice offers "Completar o perfil" to `/perfil` (PERF-05, AC 2)
Proof: run daruma | ✓ src/features/sheet/SheetPage.test.tsx > SheetPage > links the missing-profile notice to Perfil

**C35** - A visitor without a session at `/perfil` is sent to sign-in (PERF-05, AC 3)
Proof: run daruma | ✓ src/app/routing/AppRouter.test.tsx > AppRouter > keeps Perfil behind the session

**C37** - A player with a session who opens `/perfil` sees the Perfil page (PERF-05, AC 3)
Proof: run daruma | ✓ src/app/routing/AppRouter.test.tsx > AppRouter > opens Perfil at its address for a player with a session

**C36** - Perfil at 390 px is one column of panels, every control at least 44 px tall, no horizontal scroll (PERF-04, AC 14)
Proof: walk - Perfil opened in a 390 px window shows four stacked panels, buttons and fields tall enough for a thumb and the page does not scroll sideways

---

## Handoff

**Settled mid-build:** none yet
**Dispatched:** none (no sub-agents: the orchestrator executes inline by the user's instruction)
**Walked:** Perfil in a 390 px mobile window against a stand-in API (the real routes are proven by the ITs): Conta, tap Perfil, `/perfil` shows Dados, Peso, Metas and VO2max stacked in one column; scrollWidth 390 = viewport, no input, select or button under 44 px. Dados (nascimento + sexo) saved with "Dados salvos."; Peso "82,5" posted 82.5 and the Último line read "82,5 kg · 07/12"; Metas (4/semana, segunda 06:30) saved with the Monday sentence and the other six days sent as null; VO2max Teste de Cooper 2800 posted and showed "VO2max de 51,3 registrado (teste de Cooper, 2800 m)."; reload prefilled birth date, targets and Monday. Reach: sign-in (session hint + refresh) then Conta > Perfil, or the Ficha notice when the profile is missing.

---

## Phase Execution Map

```
Phase 1 → Phase 2

Phase 1:  T1 → T2 → T3 → T4 → T5
Phase 2:  T6 → T7 → T8 → T9 → T10 → T11
```

Execution is strictly sequential, inline.
