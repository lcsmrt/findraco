# Daruma Níveis Tasks

**Approved**: 2026-12-09 - user: "segue com as specs da U3, que aí você vai executando enquanto eu durmo"

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-niveis/spec.md` (approved 2026-12-09)
**Design**: `.specs/features/daruma-niveis/design.md`
**Status**: Draft
**Build**: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; pnpm --filter daruma-web run lint; pnpm --filter daruma-web run build
**Run daruma**: cd daruma/web && pnpm exec vitest run --project=unit --reporter=verbose

**Proofs:**

- Backend proofs are lone Maven commands that each select one test method. They use the exact
  `-Dtest='Class#method'` / `-Dit.test='Class#method'` form, so `check_proofs.py` reuses fresh reports and batches
  them into one build. Surefire and failsafe fail when the filter selects nothing.
- daruma-web proofs read the `Run daruma` output: `✓ <describe> > <it>`.
- The test class and method names, and the `describe`/`it` texts, are the ones the Checks name. A worker that
  renames one, or finds that the reporter prints the line in another shape, updates its check in the same commit.
- Several checks may cite the same test when that test asserts each of their claims; it must fail if any one of
  them is false.

**Constraints:**

- Machine limits: 7.5 GB RAM. Never run two test runners at once (Maven and Vitest, or two Maven builds). A worker
  waits for one run to end before it starts the next.
- Never push. Never touch `main`.
- Lean tests (user): only the tests the Checks name, plus the existing tests that the change breaks, which are
  updated. No test repeats another layer's claim, and no trivial tests.

**Resolved in design (no product question left):**

- Every rules number (tier starts, Força top 1.5 × Elite, VO2max floor 15 and top 1.5 × p95, the pages cut points)
  is in design "Rules v6". They are provisional.
- The 30-day change is removed everywhere.
- Resistência asks for the profile only when sex or birth date is missing, before VO2MAX.
- Two months in the same division read "estável em X desde <mês>".
- Sabedoria joins the monthly series.

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, `daruma-forca-progressao/tasks.md` (Daruma's matrix), AD-033. Lean testing (user preference): test only behaviour that would really break; no trivial or duplicated tests.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma pure logic (`character.model`: `Ladder`, `Ruler`, `AttributeEngine`) | unit (`*Test`, no Spring) | 1:1 to the criteria the Checks assign; the spec's edge cases; a golden entry per rules version | `daruma/api/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma endpoints, MCP tools, responses | integration (`*IT`, `AbstractDarumaIT`) | One IT per rule the Checks assign: body fields, narration text | `daruma/api/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Contract snapshot | integration (existing) | Regenerated in the task that changes the contract | `DarumaOpenApiSnapshotIT` | `-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true` |
| daruma-web business rules (`features/*/utils/`) | unit | The Checks' criteria | `daruma/web/src/**/*.test.ts` | Run daruma |
| daruma-web containers (pages) and the feature components they render | flow (`renderWithProviders`, MSW only, no `vi.mock` of our modules; ready signal by `findByText`) | The page's decisions the Checks assign | `daruma/web/src/**/*Page.test.tsx` | Run daruma |
| Copy, DTO types, response records, package version | none | build gate; behaviour proven by the tests above | - | Build |

## Gate Check Commands

> Gate policy (user): per task, only the tests of the files it touched (quick). The whole suite runs once, at the end of each phase (build). One runner at a time.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; daruma-web: `cd daruma/web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Full | n/a - folded into Build at phase end | - |
| Build | Last task of each phase | Phase 1: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; phase 2: `cd daruma/web && pnpm lint && pnpm build && pnpm test` |

---

## Execution Plan

Phases are ordered and run sequentially - each phase completes before the next begins, and tasks within a phase execute in order.

**Batches** (one worker per batch, whole phases, run in sequence):

| Batch | Phases | Tasks | Suggested model | Why |
| ----- | ------ | ----- | --------------- | --- |
| B1 | 1 | T1-T3 | Sonnet | Backend: every number and formula is fixed in design, with worked values |
| B2 | 2 | T4-T6 | Sonnet | daruma-web follows the contract, plus the release bump |
| Verifier | - | after T6 | Opus | Author ≠ verifier |

Model rule (user): workers run on Sonnet. Opus is used only for the Verifier or for an ambiguous batch.

### Phase 1: The ladder in the backend

**Tier**: core

```
T1 → T2 → T3
```

### Phase 2: The Ficha and release

**Tier**: mechanical

```
T4 → T5 → T6
```

---

## Task Breakdown

### T1: The ladder and the ruler (pure)

**What**: Add `Ladder`, `Level` and `Ruler` per design "Backend: the ladder", with `LadderTest` (C1, C2). Nothing
uses them yet. Tier starts are a parameter, so `Rules` is untouched in this task.

**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/Ladder.java`
**Depends on**: None
**Reuses**: The `Tiering.rank` loop shape (the tier is the last start ≤ value)
**Requirement**: NIV-01 (AC1, AC2, edges "exactly on a tier start", "capped at 100")

**Done when**:

- [x] C1, C2 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): one ladder of eight tiers with four divisions each`

---

### T2: Every attribute ranked on the ladder, with its next measure (Rules v6)

**What**: Per design "Backend: positions and next measures", "Backend: responses", "Data Models" and "Worked values".

- **Rules v6**: `version` 6; `attributes.vigorTiers` removed; `Levels` added with the design's values.
- **Engine**: `AttributeEngine` ranks Vigor, each Força lift, Força overall (the mean of the positions), Resistência
  and Sabedoria (pages in the last 365 days) through `Ruler` and `Ladder`. It computes `nextValue`, `nextKg`,
  `nextVo2max` and `nextPages`. `monthlySeries` holds levels and adds Sabedoria. `changes()`, `AttributeChanges` and
  `CharacterState.changes` are removed. `Tiering`, `Tier` and the three tier-name lists are deleted.
- **Model records**: as in the design.
- **Responses**: the design's response records. `SheetResponse.of` maps `LevelResponse`, `LadderResponse` and
  `LevelMissing`; `profileMissing` and every `change30d` leave.
- **Narration**: `DarumaNarration.sheet`/`lift` only compile against the new records (level name where the tier was,
  no change part). Its wording is T3.
- **Contract**: `daruma/api/daruma-openapi.json` is regenerated in this commit.
- **Golden**: `CharacterEngineGoldenTest` gets entry 6 per scenario with the design's summary format, and is renamed
  `goldenValuesUnderRulesV6`.
- **Unit tests** in `AttributeEngineTest` (C3-C7, C18, C20, C31). The tests of the 30-day change and of the old
  tiers are replaced, because that behaviour is removed.
- **IT tests**: `SheetIT` (C9, C30). `rulesVersion` asserts move to 6 in `SheetIT`, `HomeIT`, `CharacterReadsIT`,
  `DarumaMcpServerIT`, `DarumaToolScopeIT` and `DarumaAccountIT` (read version only).
  `SheetIT#missingProfileShowsTheSetWithoutTier` asserts `forca.missing = PROFILE` in place of `profileMissing`.

**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/AttributeEngine.java`
**Depends on**: T1
**Reuses**: `detrainedEstimate`, `bodyweightOn`, `latestWeight`, `ageOn`, `rules.progression().stepKg()`, golden pattern of c2b46fe4
**Requirement**: NIV-01 (AC2, AC6, edges), NIV-02 (AC3), NIV-05 (AC4), NIV-06 (AC5-7), NIV-07 (AC2-5, edge "some lifts")

**Done when**:

- [x] C3-C9, C18, C20, C30, C31 tests green
- [x] Snapshot regenerated in the same commit
- [x] Gate check passes: quick (`AttributeEngineTest`, `CharacterEngineGoldenTest`, `SheetIT`, `DarumaOpenApiSnapshotIT` and the ITs whose `rulesVersion` moved)

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): every attribute on the ladder with the measure that reaches its next division`

---

### T3: `ver_ficha` speaks the ladder

**What**: `DarumaNarration.sheet` and `lift` per the design's narration table: tier and division names, the "why"
measure, the next step with its measure, "topo da escada", the missing reasons, each lift's next load, and the
closing "Escada: …" sentence. The "Faltam peso…" sentence is removed. The existing
`DarumaMcpToolsIT#verFichaNarratesRatiosAndRecordsWithoutEstimatedKg` is updated to the new lift wording, and a new
test is added for C13.

**Where**: `daruma/api/src/main/java/com/lcs/daruma/mcp/tool/DarumaNarration.java`
**Depends on**: T2
**Reuses**: `decimal()`, `Kg.format`, `dayAndMonth`
**Requirement**: NIV-03 (AC7)

**Done when**:

- [x] C13 test green
- [x] Gate check passes: build (phase end, full `./mvnw -B verify` in `daruma/api`)

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): ver_ficha names each attribute's tier, division and next step`

---

### T4: The Ficha's honest chart rules

**What**: Per design "daruma-web: the Ficha", `seriesView` and `LadderChart`:

- `features/sheet/utils/seriesView.ts` (pure) with its types (`SeriesPoint` declared locally until T5 moves it to
  `dtos.ts`), and its rules none / stable / text / chart with slots and heights.
- `seriesView.test.ts` (C33-C35).
- `features/sheet/components/LadderChart.tsx` renders a `SeriesView`: viewBox `0 0 {months} 100`, reference lines at
  the tier starts, fixed column width 0.7 per slot, and `<title>` per column. Nothing renders it until T5.

**Where**: `daruma/web/src/features/sheet/utils/seriesView.ts`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `monthName`, `Text`, the `Sparkline` svg conventions (`crispEdges`, `role="img"`)
**Requirement**: NIV-08 (AC1-4)

**Done when**:

- [x] C33-C35 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): the Ficha chart draws positions on a fixed ladder scale`

---

### T5: One line per attribute, the ladder and the why on tap

**What**: Per design "daruma-web: the Ficha":

- **Data**: `dtos.ts` follows the contract (`LevelResponse`, `LadderResponse`, `LevelMissing`, `SeriesPoint`;
  `TierFields` removed), and `sheetFixture.ts` gets the design's default player.
- **New components**: `AttributesPanel`, `AttributeRow` (disclosure with `aria-expanded`/`aria-controls`),
  `LadderList` and the four details, which use `LadderChart`.
- **Lines**: empty lines with links to `PATHS.profile`; "topo da escada"; no `Meter` and no percentage.
- **Removed**: `SheetView` loses the profile notice, and `AttributeCard.tsx` and `AttributePanels.tsx` are deleted.
- **Copy**: `copy/pt-BR.ts` `sheet` keys added and removed per the design.
- **Tests**: `SheetPage.test.tsx` is rewritten for the Checks (C10-C12, C14-C17, C19, C21-C29, C32). Tests of
  removed behaviour (bar, 30-day change, sparkline ends) go.

**Where**: `daruma/web/src/features/sheet/components/AttributesPanel.tsx`
**Depends on**: T4
**Reuses**: `AgendaPanel.DayRow` disclosure, `Panel`, `Text`, `Icon`, `PATHS.profile`, `formatNumber`, `formatRatio`, `copy.chart.kg`
**Requirement**: NIV-02 (AC3-5), NIV-04 (AC1, AC2, AC8), NIV-05 (AC3, AC4), NIV-06 (AC5-7), NIV-07 (AC1-6), NIV-08 (AC1)

**Done when**:

- [x] C10-C12, C14-C17, C19, C21-C29, C32 tests green
- [x] Gate check passes: quick (plus `pnpm build` in `daruma/web`: the dto change must type-check)

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): one ladder line per attribute that opens where you are, why and what is next`

---

### T6: Release daruma-web 0.2.0-beta.6

**What**: Bump `daruma/web/package.json` from `0.2.0-beta.5` to `0.2.0-beta.6` in its own commit. The PWA shows it
through `__APP_VERSION__`.

**Where**: `daruma/web/package.json`
**Depends on**: T5
**Reuses**: precedent `c75ec207`
**Requirement**: NIV-02, NIV-04, NIV-05, NIV-06, NIV-07, NIV-08 (ships the frontend change)

**Done when**:

- [x] Version reads `0.2.0-beta.6`
- [x] Gate check passes: build (phase end: `pnpm lint && pnpm build && pnpm test` in `daruma/web`)

**Tests**: none
**Gate**: build

**Commit**: `chore(release): daruma-web 0.2.0-beta.6`

---

## Checks

**C1** - The ladder has 8 tiers in the order Iniciante, Praticante, Intermediário, Experiente, Avançado, Mestre, Grão-mestre, Lenda, each with divisions IV, III, II, I (IV lowest): step 0 is "Iniciante IV", step 31 "Lenda I" with no next, step 5 "Praticante III" with next "Praticante II" (NIV-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='LadderTest#theLadderHasEightTiersOfFourDivisionsFromIvToI' -Dsurefire.failIfNoSpecifiedTests=true

**C2** - Positions map by the starts 0, 20, 50, 65, 80, 95, 99, 99.5 and equal quarters: 0 → Iniciante IV, 7.258 → Iniciante III, 20 → Praticante IV, 43.02 → Praticante I, 50 → Intermediário IV, 97.5 → Mestre II, 99 → Grão-mestre IV, 99.5 → Lenda IV, 100 and 120 → Lenda I (NIV-01, AC 2; edges "exactly on a tier start", "capped at 100")
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='LadderTest#positionMapsToTierByStartsAndToDivisionByQuarters' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - Male, 80 kg, 30 years: supino 65 kg × 5 is position 31.875, Praticante III; agachamento 110 kg × 5 is position 54.17, Intermediário III; Força is their mean position 43.02, Praticante I (NIV-01, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaRanksEachLiftOnTheLadderAndTheAttributeOnTheMeanPosition' -Dsurefire.failIfNoSpecifiedTests=true

**C4** - Above Elite the ratio extrapolates to 100 at 1.5 × Elite: supino 200 kg × 1 at 80 kg (ratio 2.5) is Mestre II, 240 kg × 1 and 250 kg × 1 are Lenda I with no next load (NIV-01, edge "above the last extrapolated point")
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aboveEliteTheRatioExtrapolatesToOneHundredAndCapsAtLendaI' -Dsurefire.failIfNoSpecifiedTests=true

**C5** - Male, 30-39 band: VO2max 42.5 is Intermediário IV, 25.0 is Iniciante I, 15 or less is Iniciante IV, 81 or more is Lenda I (NIV-01, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#resistenciaRanksVo2maxBetweenTheFloorTheCooperPointsAndTheTop' -Dsurefire.failIfNoSpecifiedTests=true

**C6** - Vigor's position is its score: 7 nights of 2 points (66.7) are Experiente IV. Sabedoria counts the pages of the last 365 days only: 600 pages inside and 300 pages 400 days before are 600, Praticante III; no page is Iniciante IV (NIV-01, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorIsItsOwnPositionAndSabedoriaRanksThePagesOfTheLastYear' -Dsurefire.failIfNoSpecifiedTests=true

**C7** - The same supino 65 kg × 5 read 63 days later (detraining 0.91) falls from Praticante III to Praticante IV; nothing is stored (NIV-01, AC 6; edge "detraining lowers")
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aLevelFallsWhenDetrainingLowersItsMeasure' -Dsurefire.failIfNoSpecifiedTests=true

**C8** - Rules are v6 and the golden scenarios' levels are pinned under v6 (NIV-01, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#goldenValuesUnderRulesV6' -Dsurefire.failIfNoSpecifiedTests=true

**C9** - GET sheet for a male of 30 at 80 kg with supino 65 kg × 5 answers `forca.level.name` "Praticante III", `next` "Praticante II", the lift's `nextKg` 70, the ladder's 8 tiers, `rulesVersion` 6 and no `change30d` field (NIV-02, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#sheetCarriesEachAttributesLevelAndNextStep' -Dsurefire.skip=true

**C10** - The Ficha shows one line per attribute, such as "Força · Praticante I · próximo: Intermediário IV" and "Vigor · Experiente III · próximo: Experiente II" (NIV-02, AC 3)
Proof: run daruma | ✓ SheetPage > shows one line per attribute with its tier, division and next step

**C11** - An attribute at Lenda I reads "· topo da escada" and no "próximo" (NIV-02, AC 4)
Proof: run daruma | ✓ SheetPage > says topo da escada at Lenda I

**C12** - No line shows a percentage or a progress bar next to the level (NIV-02, AC 5)
Proof: run daruma | ✓ SheetPage > shows one line per attribute with its tier, division and next step

**C13** - `ver_ficha` for supino 65 kg × 5 (male, 30, 80 kg) says "Força Praticante III (acima de ~31% de quem treina; próximo: Praticante II)", the lift "Supino reto com barra Praticante III, ×0,95 do peso, estimado de 65 kg × 5; 70 kg × 5 → Praticante II", "Vigor sem nível: registre 7 noites (0/7)" and the "Escada: Iniciante, …, Lenda, cada um de IV a I" sentence (NIV-03, AC 7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verFichaNamesEachAttributesTierDivisionAndNextStep' -Dsurefire.skip=true

**C14** - Tapping Força's line sets `aria-expanded` true and lists the 8 tiers in order, with "Praticante I" as the one `aria-current="step"` item (NIV-04, AC 1)
Proof: run daruma | ✓ SheetPage > opening a line lists the eight tiers with the player's tier and division marked

**C15** - The open details say "Acima de ~43% de quem treina" (Força), "Acima de ~51% das pessoas do seu sexo e idade" (Resistência), "Vigor 72,4/100 em 40 noites" and "600 páginas nos últimos 365 dias · 2 livros terminados" (NIV-04, AC 2)
Proof: run daruma | ✓ SheetPage > each detail says what the position means for that attribute

**C16** - Tapping an open line again sets `aria-expanded` false and removes its detail (NIV-04, AC 8)
Proof: run daruma | ✓ SheetPage > opening a line lists the eight tiers with the player's tier and division marked

**C17** - Força's detail lists each lift as "Supino reto com barra · Praticante III · ×0,95 do peso, estimado de 65 kg × 5", and a lift with only long sets as "… · Faça uma série de até 10 repetições para medir" (NIV-05, AC 3)
Proof: run daruma | ✓ SheetPage > lists each lift with its level, ratio, source set and the load for its next division

**C18** - The next load is the source set's reps load that reaches the next division, rounded up to 2.5 kg: 65 × 5 at 80 kg, 30 years → 70; at 50 years → 72.5; barra fixa 0 kg × 8 at 80 kg → 5 added; Lenda I → none (NIV-05, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#nextLoadIsTheSourceRepsLoadThatReachesTheNextDivisionRoundedUp' -Dsurefire.failIfNoSpecifiedTests=true

**C19** - Força's detail says "70 kg × 5 → Praticante II" under the lift, and "peso do corpo + 5 kg × 8 → Praticante II" for barra fixa (NIV-05, AC 4)
Proof: run daruma | ✓ SheetPage > lists each lift with its level, ratio, source set and the load for its next division

**C20** - The next measures round up to the next division's start: VO2max 42.5 (male 30) → 43.0; Vigor 66.7 → 68.8; Sabedoria 600 pages → 875, 0 pages → 63 (NIV-06, AC 5-7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#nextVo2maxVigorAndPagesReachTheNextDivision' -Dsurefire.failIfNoSpecifiedTests=true

**C21** - Resistência's detail shows "VO2max 42,5 ml/kg/min · teste de Cooper, 03/10/2026 · medida antiga" and "VO2max 43 → Intermediário III" (NIV-06, AC 5)
Proof: run daruma | ✓ SheetPage > each detail shows its measure and the measure that reaches the next division

**C22** - Vigor's detail shows "Vigor 72,4/100 em 40 noites" and "Vigor 72,5 → Experiente II" (NIV-06, AC 6)
Proof: run daruma | ✓ SheetPage > each detail shows its measure and the measure that reaches the next division

**C23** - Sabedoria's detail shows "600 páginas nos últimos 365 dias · 2 livros terminados" and "875 páginas em 365 dias → Praticante II" (NIV-06, AC 7)
Proof: run daruma | ✓ SheetPage > each detail shows its measure and the measure that reaches the next division

**C24** - A player with 3 nights sees "Vigor · Registre 7 noites para ganhar o primeiro nível (3/7)" and no Vigor button (NIV-07, AC 1)
Proof: run daruma | ✓ SheetPage > a new player's Ficha says what earns each first level

**C25** - With the profile missing, Força and Resistência each show "Complete o perfil (peso, nascimento, sexo)" as a link to /perfil (NIV-07, AC 2)
Proof: run daruma | ✓ SheetPage > a new player's Ficha says what earns each first level

**C26** - With a profile and no ruler set, Força shows the six ruler lifts and "até 10 repetições" (NIV-07, AC 3)
Proof: run daruma | ✓ SheetPage > with a profile it asks for a ruler set and a VO2max

**C27** - With a profile and no VO2max, Resistência shows "Registre um VO2max no Perfil" as a link to /perfil (NIV-07, AC 4)
Proof: run daruma | ✓ SheetPage > with a profile it asks for a ruler set and a VO2max

**C28** - With no page in 365 days, Sabedoria shows "Iniciante IV" and "Cada página lida conta" (NIV-07, AC 5)
Proof: run daruma | ✓ SheetPage > a new player's Ficha says what earns each first level

**C29** - A new player's Ficha never shows "Sem nível ainda" (NIV-07, AC 6)
Proof: run daruma | ✓ SheetPage > a new player's Ficha says what earns each first level

**C30** - GET sheet answers `forca.missing` PROFILE and `resistencia.missing` PROFILE with no profile, then RULER_SET and VO2MAX with a profile and no ruler set or VO2max; Vigor carries `nights` and `minNights` 7; Sabedoria is Iniciante IV at 0 pages (NIV-07, AC 1-5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#missingReasonsFollowTheProfileTheRulerSetsAndTheVo2max' -Dsurefire.skip=true

**C31** - With supino ranked and terra only in 12-rep sets, Força's level is supino's alone and terra keeps `needsShortSet` with no level (NIV-07, edge "some lifts with a level")
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaRanksEachLiftOnTheLadderAndTheAttributeOnTheMeanPosition' -Dsurefire.failIfNoSpecifiedTests=true

**C32** - The Ficha chart is an svg of viewBox "0 0 12 100" with a reference line per tier start above 0, and a column of height equal to each month's position (NIV-08, AC 1)
Proof: run daruma | ✓ SheetPage > draws each month's position on a fixed 0-100 scale with the tier starts

**C33** - Two months in different divisions read "nov Praticante II → dez Intermediário IV" and draw no chart; one month reads "dez Praticante II" (NIV-08, AC 2)
Proof: run daruma | ✓ seriesView > fewer than three months read as text

**C34** - Every month in the same division reads "estável" with that division, from 2 months on, and draws no chart (NIV-08, AC 3)
Proof: run daruma | ✓ seriesView > the same division in every month reads stable

**C35** - Columns sit on their month's slot among all 12 months, whatever the count: 68,4 → 70 → 71,8 in Oct-Dec give slots 9, 10 and 11 with heights 68.4, 70 and 71.8 (NIV-08, AC 4)
Proof: run daruma | ✓ seriesView > each column keeps its month's slot and its position as height

**C36** - With sex, birth date and VO2max but no bodyweight, GET sheet answers `forca.missing` PROFILE and Resistência keeps its level (NIV-09, AC 7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#resistenciaKeepsItsLevelWithoutBodyweightWhileForcaAsksForTheProfile' -Dsurefire.skip=true

---

## Handoff

The feature's live state, written as it happens - a compaction gives no warning.

**Settled mid-build:** none
**Dispatched:** B1 (T1-T3, sonnet) from 20594eb4 - returned; B2 (T4-T6, sonnet) from 99da4d31 - returned; Verifier (opus) at 19e0dc1b - returned (3 findings, closed in e9fb195a, a35291c0)
**Walked:** e2e stack (e2e/stack, `pnpm stack:up`), review seed via /tmp scratch run.sh: P1 one ladder - Ficha showed "Vigor · Experiente III · próximo: Experiente II", Força Praticante III, Resistência Intermediário I, Sabedoria Praticante IV; P1 detail - tapping Força listed the 8 tiers with Praticante III marked, six lifts with ratio, source set and next load ("80 kg × 9 → Praticante IV"); P2 first level - new player showed "Registre 7 noites… (0/7)", "Complete o perfil" links on Força and Resistência, Sabedoria Iniciante IV "Cada página lida conta"; P2 charts - Força with 2 months showed "nov Praticante IV → dez Praticante III" as text. Fixed after the walk: lines wrapped a lone division (d25b0368).

---

## Phase Execution Map

```
Phase 1 → Phase 2

Phase 1:  T1 ------→ T2 ------→ T3
Phase 2:  T4 ------→ T5 ------→ T6
```

Execution is strictly sequential - there is no intra-phase parallelism.
