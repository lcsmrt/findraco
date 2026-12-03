# Import Review Clarity Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path.

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/import-review-clarity/spec.md` (approved 2026-12-02). Design skipped: the change sits on the import-review design (`.specs/features/import-review/design.md`); the notes per task are the design.
**Status**: Done
**Approved**: 2026-12-02 - user: "Yes"
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd frontend && pnpm lint; cd frontend && pnpm build
**Run unit**: cd frontend && pnpm exec vitest run --project=unit --reporter=verbose src/features/imports

---

## Test Coverage Matrix

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Import services and endpoints | integration (`*IT`) | One IT per AC through the endpoint, asserting fields, status and problem `type` | `backend/src/test/java/com/lcs/findraco/transaction/Import*IT.java` | `./mvnw -B verify -Dit.test=<Class>` |
| Business rule (`importCounts.ts`) | unit | Counts and wording per action mix | sibling `*.test.ts` | Run unit |
| Presentational views and sheet | story per state | Each state the spec names; a11y clean | sibling `*.stories.tsx` | storybook project |
| Container (`ImportPage`) | flow (MSW) | Each decision a member takes: near match, sheet choices, empty file | `ImportPage.test.tsx` | Run unit |
| DTO types, openapi.json, i18n, problems copy, prerelease bump | none | build gate only | - | Build |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Each task: its own tests | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test=<Class> -Dsurefire.skip=true`; `cd frontend && pnpm exec vitest run --project=unit <files>` |
| Full | n/a | - |
| Build | Last task of each phase | Phase 1: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; Phase 2: the `**Build**:` line + `cd frontend && pnpm exec vitest run --project=unit --project=storybook src/features/imports src/i18n` |

---

## Execution Plan

### Phase 1: Backend

```
T1 → T2 → T3
```

### Phase 2: Frontend and release

```
T4 → T5 → T6 → T7
```

---

## Task Breakdown

### T1: The row carries its recorded transaction and its near matches

**What**: `ImportDraftRowResponse` gains `linked` (the chosen target as `ImportLinkCandidateResponse`, which grows `status` and `people`) and `nearMatches` (same shape). `ImportLinkMatcher.nearMatches(plan, rows)`: one query over the draft's date range ±30 days, same type and amount, 4–30 days away, no bank ref or text, not trashed, not the target of another row of the draft, closest first, at most 3; only for IMPORT rows. Wired into `open`, `get` and `changeRow`. Commit unchanged: a near-match target that is gone imports as new through the existing re-check.
**Where**: `backend/.../transaction/service/ImportLinkMatcher.java`, `ImportDraftService.java`, `response/ImportDraftRowResponse.java`, `response/ImportLinkCandidateResponse.java`, `backend/openapi.json`
**Depends on**: None
**Reuses**: `ImportLinkMatcher.candidates` query and `offered(...)`
**Requirement**: IRC-01, IRC-03, IRC-04, IRC-20, IRC-22, IRC-23, IRC-50, IRC-51

**Done when**:

- [x] C1, C2, C3, C4, C5, C6 pass

**Tests**: integration
**Gate**: quick

---

### T2: A near match can be chosen

**What**: `changeRow` accepts as LINK target a near match of the row (today only a candidate within 3 days); anything else stays 422 `import-row-invalid`.
**Where**: `backend/.../transaction/service/ImportDraftService.java`
**Depends on**: T1
**Reuses**: `linkable` checks
**Requirement**: IRC-21

**Done when**:

- [x] C7 passes

**Tests**: integration
**Gate**: quick

---

### T3: An empty statement is refused

**What**: `open` refuses a parsed file with no rows with 422 `import-file-empty` (new `ProblemType` slug, nested exception), storing no draft; copy in `problems.ts`, en and pt-BR ("Este extrato não tem movimentações"); `openapi.json` regenerated.
**Where**: `backend/.../transaction/service/ImportDraftService.java`, `exception/TransactionExceptions.java`, `shared/error/ProblemType.java`, `frontend/src/api/problems.ts` (+ dto union), i18n
**Depends on**: T2
**Reuses**: existing import problems
**Requirement**: IRC-30

**Done when**:

- [x] C8 passes; phase build gate green

**Tests**: integration
**Gate**: build

---

### T4: DTOs and the confirm wording

**What**: DTO types for `linked`/`nearMatches`/`status`/`people`; `importCounts.ts` returns new, matched and ignored counts and the control reads "Adicionar N · confirmar M" plus " · ignorar K" only when K > 0 (i18n plurals); MSW factories updated.
**Where**: `frontend/src/api/dtos/import.ts`, `frontend/src/api/services/import.handlers.ts`, `frontend/src/features/imports/utils/importCounts.ts` (+ test), i18n
**Depends on**: Phase 1 complete
**Reuses**: `importCounts`
**Requirement**: IRC-05

**Done when**:

- [x] C9 passes

**Tests**: unit
**Gate**: quick

---

### T5: Review cards say what will happen

**What**: `ImportReviewView` card per action: matched → title = recorded description, date · category · people, badge "Já registrado", "data vai para <bank date>" when dates differ, "previsto → confirmado" when FORECAST/PENDING, bank text small below; new → badge "Novo", kind · category · people with "sugerido" marks, "Sem categoria · toque para completar" when neither; near match → "Parecido com <descrição> (<data>)" + "É esse" (calls the row change with LINK to that id). Stories per state; flow tests in `ImportPage.test.tsx`.
**Where**: `frontend/src/features/imports/components/ImportReviewView.tsx` (+ stories), `useImportPage.ts`, `ImportPage.test.tsx`, i18n
**Depends on**: T4
**Reuses**: `Money`, badges, `formatDate`
**Requirement**: IRC-01, IRC-02, IRC-03, IRC-04, IRC-10, IRC-11, IRC-12, IRC-21

**Done when**:

- [x] C10, C11, C12, C13 pass; stories cover matched (same date, moved date, forecast), new (suggested kind, no category), near match; a11y clean

**Tests**: flow (MSW), story per state
**Gate**: quick

---

### T6: The matched row's sheet

**What**: `ImportRowSheet` for a LINK row: recorded transaction read-only, radio of candidates plus near matches, "Não é este, adicionar como novo" (switches to the IMPORT form of today) and "Ignorar"; no description/category/people/kind fields in that mode.
**Where**: `frontend/src/features/imports/components/ImportRowSheet.tsx` (+ stories), `importRowForm.ts` (+ test), `ImportPage.test.tsx`, i18n
**Depends on**: T5
**Reuses**: today's sheet fields for the IMPORT mode
**Requirement**: IRC-40, IRC-41, IRC-42, IRC-43

**Done when**:

- [x] C14, C15, C16 pass; stories cover matched with one and several candidates

**Tests**: flow (MSW), story per state
**Gate**: quick

---

### T7: Release

**What**: `chore(release): 1.0.0-beta.47` in `frontend/package.json`; phase build gate.
**Where**: `frontend/package.json`
**Depends on**: T6
**Reuses**: -
**Requirement**: -

**Done when**:

- [x] Phase build gate green

**Tests**: none
**Gate**: build

---

## Checks

**C1** - A LINK row answers its recorded transaction (description, date, category, people, status) apart from the bank text (IRC-01, P1 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#linkedRowCarriesTheRecordedTransaction' -Dsurefire.skip=true

**C2** - A new row with the same type and amount as a transaction 4–30 days away, with no bank data and not trashed, lists it as a near match (IRC-20, P3 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#distantSameAmountIsANearMatch' -Dsurefire.skip=true

**C3** - A near match never becomes the row's action by itself: the row stays IMPORT with no link target (IRC-22, P3 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchIsNeverLinkedAlone' -Dsurefire.skip=true

**C4** - With four qualifying transactions the row lists the three closest dates, closest first (IRC-23, P3 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchesAreTheThreeClosest' -Dsurefire.skip=true

**C17** - A near match that another row of the import already links is not offered, and the row still lists the next three closest (IRC-20, IRC-23, P3 AC 1 + AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchesSkipTheTargetOfAnotherRow' -Dsurefire.skip=true

**C5** - A near match chosen and then linked by another commit makes the row import as new (IRC-50, edge)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchLinkedElsewhereImportsAsNew' -Dsurefire.skip=true

**C6** - A row chosen through a near match and set back to IMPORT lists that near match again (IRC-51, edge)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchIsOfferedAgain' -Dsurefire.skip=true

**C7** - Choosing a near match by PATCH makes the row LINK to it, and the commit confirms that transaction with the bank date (IRC-21, P3 AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#chosenNearMatchIsLinked' -Dsurefire.skip=true

**C8** - Uploading a statement with no movements answers 422 `import-file-empty` and stores no draft (IRC-30, P4 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#emptyStatementIsRefused' -Dsurefire.skip=true

**C9** - The confirm control reads "Adicionar N · confirmar M" and appends " · ignorar K" only when K > 0 (IRC-05, P1 AC 5)
Proof: run unit | ✓ importCounts > words the confirm control by what happens

**C10** - A matched row shows the recorded description, "Já registrado", and the bank text below (IRC-01, IRC-02, P1 AC 1–2)
Proof: run unit | ✓ ImportPage > shows a matched row as the recorded transaction

**C11** - A matched row says the date moves to the bank date and that a forecast becomes confirmed (IRC-03, IRC-04, P1 AC 3–4)
Proof: run unit | ✓ ImportPage > says what a match changes

**C12** - A new row shows "Novo", its suggested kind and category, or "Sem categoria · toque para completar" (IRC-10, IRC-11, IRC-12, P2 AC 1–3)
Proof: run unit | ✓ ImportPage > shows a new row as the transaction it creates

**C13** - "É esse" on a near match turns the row into "Já registrado" (IRC-21, P3 AC 2)
Proof: run unit | ✓ ImportPage > links a near match when the member confirms it

**C14** - Opening a matched row shows no description, category or people field and lists the other candidates (IRC-40, IRC-41, P5 AC 1–2)
Proof: run unit | ✓ ImportPage > shows only choices for a matched row

**C15** - Choosing another candidate in the sheet links the row to it (IRC-41, P5 AC 2)
Proof: run unit | ✓ ImportPage > picks another candidate for a matched row

**C16** - "Não é este, adicionar como novo" turns the row into "Novo" with its fields editable (IRC-42, P5 AC 3)
Proof: run unit | ✓ ImportPage > adds a matched row as new instead

**C18** - "Ignorar" in the sheet of a matched row ignores it (IRC-42, P5 AC 3)
Proof: run unit | ✓ ImportPage > ignores a matched row from its sheet

**C19** - The empty-statement refusal shows "Este extrato não tem movimentações." and stays on the upload screen (IRC-30, P4 AC 1)
Proof: run unit | ✓ ImportPage > stays on the upload screen when the statement has no movements

---

## Handoff

**Settled mid-build:** none
**Dispatched:** batch (Phases 1–2, T1–T7), Sonnet, returned; walk worker (Sonnet) at 63e77532; Verifier (Opus) at 63e77532, returned (FAIL, 4 findings); fix worker (Sonnet) at 63e77532, returned (3f54ca9f); Verifier round 2 (same agent) at 3f54ca9f, returned PASS
**Walked:** local stack at 63e77532 (findraco-walk-pg 5434 db walk; backend local profile 3000 with throwaway OAUTH_SIGNING_KEY; pnpm dev 5173), Playwright pt-BR 390x844 and 1280x800, walker@example.com, plan 10 "Casa Walk", /import. P1 PASS (Táxi forecast: "Já registrado", "data vai para 14/11/2026", "previsto → confirmado"; same-date row no change line; "Adicionar 3 · confirmar 3" → "Adicionar 2 · confirmar 3 · ignorar 1", no ignorar at 0). P2 PASS ("Fatura (sugerido)", "Sem categoria · toque para completar"). P3 PASS ("Parecido com Pagamento de Michael (29/11/2026)" → "É esse" → Já registrado; offered again after "adicionar como novo"). P4 PASS (header-only CSV → toast "Este extrato não tem movimentações.", 422, no draft). P5 PASS (read-only sheet, Opção A/B, pick B → moved date, "Não é este" → new form, "Ignorar"). Commit: 2 created, 3 linked, 1 ignored; Michael confirmed on 14/11, no duplicate. No overflow, no untranslated keys
