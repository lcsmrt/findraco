# Import Review Specification

**Date:** 2026-12-01
**Approved**: 2026-12-01 - user: "Sim"
**Status:** Approved.

## Problem Statement

Importing a bank statement writes every row at once, with no preview. Rows come in uncategorised and attributed to the importer. A purchase or Pix already sent through Claude, or a forecast occurrence of a series, is stored a second time. One wrong file means deleting rows one by one. This is phase 3 of `DESIGN-PLAN.md` (C10 import review and R4 category memory), and the card bill import (R5) will be built on the same review.

## Goals

- [ ] Nothing from a statement reaches the plan's totals before a member has reviewed it on a review screen.
- [ ] A row that matches an existing transaction confirms that transaction instead of creating a second one.
- [ ] A row whose bank text appeared before comes in with the category and the person chosen last time.
- [ ] A whole import can be undone in one action.
- [ ] A review survives closing the app and continues on any device.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Card bill import (R5) | Next feature; it reuses this review. |
| Other banks or formats | Only the Nubank account statement parser exists; the review is format-agnostic. |
| Import through MCP / Claude | Claude captures one purchase at a time; files are imported in the app. |
| Fuzzy text matching for suggestions | D3 memory is deterministic: same normalised bank text. |
| Splitting one bank row into several transactions, or items during review | Edit the transaction after import, as today. |
| Undo of an import made before this feature | Those rows carry no import batch. |
| Category memory for transactions typed by hand | They have no bank text; they start feeding the memory once linked (D2). |

---

## Decisions (Discuss)

### D1: The review happens on a screen before anything is saved
- **Asked**: 2026-12-01. "Quando você sobe o extrato, a revisão das linhas acontece onde?"
- **Answer**: "Tela antes de gravar (Recomendado)".
- **Meaning**: Uploading a file opens a review of its rows. Nothing is written to the plan's transactions until the member confirms with "Importar N · ignorar M".
- **Rejected**: store everything at once as "to review" and work through a queue later (unreviewed rows and duplicates would count in the totals meanwhile).

### D2: A row matching an existing transaction is linked to it by default
- **Asked**: 2026-12-01. "Uma linha do extrato parece ser um lançamento que já existe (mesmo valor e tipo, data até ~3 dias de diferença)… O que a revisão propõe por padrão?"
- **Answer**: "Vincular (Recomendado)".
- **Meaning**: The bank row creates nothing. The existing transaction keeps its category, items and people, and takes the bank's reference and text, so later imports recognise it. If it was not yet actual (a forecast or one waiting for confirmation), it becomes confirmed with the bank's date and amount. The member can switch the row to "import as new" or "ignore".
- **Rejected**: just ignore the bank row (a forecast would stay unconfirmed and a later import of the same period would ask again).

### D3: Suggestions fill in the category and the person
- **Asked**: 2026-12-01. "Quando o texto do banco já apareceu antes… a revisão já vem preenchida com o que você escolheu da última vez. Preenche o quê?"
- **Answer**: "Categoria e pessoa (Recomendado)".
- **Meaning**: The most recent transaction in the plan with the same normalised bank text supplies the row's category and its people (members or contacts), marked as suggested. With no history the row has no category and is attributed to the importer, as today.
- **Rejected**: category only.

### D4: Undoing an import reverts the whole batch
- **Asked**: 2026-12-01. "Desfazer uma importação inteira (ex.: subiu o arquivo errado). Como funciona?"
- **Answer**: "Desfaz tudo do lote (Recomendado)".
- **Meaning**: Each import is a batch listed under past imports. "Desfazer importação" moves the transactions the batch created to the trash (restorable for 30 days, as any deletion). Each transaction the batch linked returns to what it was before: bank reference and text removed, and status, date and amount back to their earlier values.
- **Rejected**: trash only the created rows and keep the links; no batch undo at all.

### D5: An unfinished review is kept as a draft
- **Asked**: 2026-12-01. "Se você fechar o app no meio da revisão (ex.: no celular, 60 linhas), o que acontece?"
- **Answer**: "Guarda o rascunho (Recomendado)".
- **Meaning**: The review and every choice made in it are stored on the server as they change. Opening Import again offers "Continuar revisão" with how many rows were already looked at, on any device. The draft disappears when it is imported or discarded.
- **Rejected**: lose it and start over.

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| What counts as a match (D2) | Same plan, same type (money in / out), same amount to the cent, date within 3 days either way, the transaction has no bank reference yet, is not in the trash, and is not already linked by another row of the same review | The window the user saw in the D2 question; amount and type exact so no false link changes money | y (D2 question) |
| Several transactions match one row | Propose the one with the closest date (then the earliest created); the member can pick another candidate or switch the row | Deterministic and visible | n |
| Status after linking a forecast | Confirmed (actual) with the bank's date; the amount is equal by the match rule | A bank row proves it happened | y (D2) |
| Normalised bank text for D3 | Lower case, accents kept, runs of spaces collapsed, leading and trailing spaces trimmed; otherwise exact | Nubank texts carry the payee's name and document, stable per payee; fuzzy rules are out of scope | n |
| Where the memory reads from | The plan's non-trashed transactions that carry bank text, the most recently created one with the same normalised text | No new table; linked transactions start feeding it (D2) | n |
| Kind proposals during review | A row the importer recognises as a card bill payment, or a Pix to or from a plan member (existing AD-030 rules), comes with that kind suggested and can be changed | Reuses the neutral-movement rules; the old "Revisar movimentos" list stays for older rows | n |
| A row already imported (same bank reference stored in a live, not trashed, transaction of the plan, or repeated in the file; user 2026-12-02: "Liberar para reimportar") | Shown as "já importada", not importable, counted in "ignorar" | Same rule as today's import | n |
| Who owns a draft | The member who uploaded it, one open draft per member and plan; another member's draft is not shown | Two people reviewing the same rows would collide; the commit re-checks bank references anyway | n |
| Uploading while a draft exists | Asks: continue the draft, or discard it and review the new file | One draft per member and plan | n |
| Draft expiry | A draft untouched for 30 days is deleted | Same horizon as the trash | n |
| Rows changed between draft and commit | At commit, rows whose bank reference was stored meanwhile are skipped; a linked transaction that was deleted, trashed or linked meanwhile makes that row import as new | Commit must not double count or fail on stale choices | n |
| Undo window | Any batch, any time, while it has something to revert | No reason to expire it | n |
| Undo when a created row was edited after import | It still goes to the trash (restorable) | The batch created it; the trash keeps the edit | n |
| Undo when a linked transaction was edited after import | Only what the link changed is reverted (bank reference, bank text, status, date, amount); other later edits stay. If the amount was edited after the link, the amount is kept | Do not throw away the member's own later work | n |
| Who may import, review and undo | Members who can create transactions (owner, editor), as today; a viewer gets 404/403 as for the current import | Existing role rule | n |
| Bounds | Same file limits as today (size, rows, error cap); a review holds at most the parser's row cap | Existing `ImportProperties` | n |
| Rate limit | The existing per-user import limit applies to uploads, not to edits of a draft | Edits are many small requests | n |
| Concurrency of commit | The existing per-plan import lock is held during commit | Two commits never store the same bank row twice | n |
| Observability | No new metric; the batch row records who imported, when, the file name and the counts | Enough to audit an undo | n |
| External-dependency failure | N/A because the import calls no external service | — | n |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Review a statement before it is saved ⭐ MVP

**User Story**: As a plan member, I want to see every row of a statement and decide what happens to it before anything is saved, so that duplicates and wrong rows never reach my totals.

**Why P1**: D1, the base of every other story.

**Acceptance Criteria**:

1. WHEN a member uploads a valid statement THEN the system SHALL show a review listing each row with its date, bank text, amount, direction and proposed action, and SHALL NOT create any transaction.
2. The system SHALL give each row exactly one proposed action among "importar" (new transaction), "vincular" (link to an existing transaction), "ignorar" and "já importada".
3. WHEN a row's bank reference is already stored in the plan, or repeats an earlier row of the same file, THEN the system SHALL propose "já importada" for it and SHALL NOT let it be imported.
4. WHEN a member changes a row's action, category, people or description in the review THEN the system SHALL keep that choice for the row.
5. The system SHALL show the confirm control as "Importar N · ignorar M", where N counts the rows to import or link and M the rows ignored or already imported.
6. WHEN the member confirms THEN the system SHALL create one transaction per "importar" row with the chosen description, category, people and kind, apply each "vincular" row (P2), and record the batch.
7. WHEN the commit finishes THEN the system SHALL show how many transactions were created, linked and ignored, and the transaction list SHALL include the created rows.
8. IF the uploaded file is invalid THEN the system SHALL refuse it with the existing problem types and open no review.

**Independent Test**: Upload a 5-row statement into an empty plan, change one row to "ignorar" and one category, confirm; 4 transactions exist with the chosen category on one of them, and none existed before the confirmation.

---

### P2: Link a row to the transaction it already is

**User Story**: As a plan member who sends purchases through Claude and has series forecasts, I want a matching bank row to confirm the existing transaction, so that it is not counted twice.

**Why P2**: D2; double counting is the main harm of today's import.

**Acceptance Criteria**:

1. WHEN a row matches an existing transaction (same type, same amount, date within 3 days, no bank reference, not trashed) THEN the system SHALL propose "vincular" to it and show the transaction's description, date and category.
2. WHEN several transactions match a row THEN the system SHALL propose the closest date (ties: the earliest created) and SHALL let the member choose another of the candidates.
3. The system SHALL NOT propose the same transaction for two rows of one review.
4. WHEN a "vincular" row is committed THEN the system SHALL keep the transaction's category, items, people and description, and SHALL store the row's bank reference and bank text on it.
5. WHEN a "vincular" row is committed onto a transaction that is not actual THEN the system SHALL make it actual with the row's date.
6. WHEN a member switches a "vincular" row to "importar" THEN the system SHALL create a new transaction for it at commit and leave the matched one unchanged.
7. IF the matched transaction was deleted, trashed or linked by another import between the review and the commit THEN the system SHALL import the row as new.

**Independent Test**: A forecast occurrence of R$ 120,00 on the 5th and a bank row of R$ 120,00 on the 7th: the review proposes "vincular"; after the commit the plan still has one transaction for it, actual, dated the 7th, with the bank reference.

---

### P3: Category and person suggested from history

**User Story**: As a plan member, I want rows I have seen before to come in with the category and person I chose last time, so that I only correct what changed.

**Why P3**: D3; most rows repeat every month.

**Acceptance Criteria**:

1. WHEN an "importar" row's normalised bank text equals that of a non-trashed transaction in the plan THEN the system SHALL prefill the row's category and people from the most recently created such transaction, marked as suggested.
2. WHEN no such transaction exists THEN the system SHALL leave the row without category and attributed to the importer.
3. WHEN the suggested category is archived or deleted, or a suggested person is no longer a member or an active contact THEN the system SHALL leave that field as in P3-2.
4. WHEN a row matches a card bill payment or a Pix between members (AD-030 rules) THEN the system SHALL propose that kind for the row, with no category.
5. WHEN the member changes a suggested field THEN the system SHALL drop its suggested mark.

**Independent Test**: Commit a row "PIX ENEL" as "Contas de casa" for Lívia; a new statement with "pix  ENEL" shows that row with "Contas de casa" and Lívia marked as suggested.

---

### P4: Undo an import

**User Story**: As a plan member, I want to undo a whole import in one action, so that a wrong file costs one tap.

**Why P4**: D4.

**Acceptance Criteria**:

1. The system SHALL list the plan's past imports with date, who imported, file name and counts created / linked / ignored.
2. WHEN a member uses "Desfazer importação" on a batch and confirms THEN the system SHALL move every transaction the batch created to the trash.
3. WHEN a batch is undone THEN the system SHALL remove the bank reference and bank text from each transaction it linked and restore the status and date it had before the link.
4. IF a linked transaction's amount was edited after the link THEN undoing SHALL keep that amount; otherwise it SHALL restore the amount from before the link.
5. WHEN a batch has been undone THEN the system SHALL show it as undone and SHALL NOT offer "Desfazer importação" again.
6. WHEN a created transaction is restored from the trash after an undo THEN the system SHALL restore it as a normal transaction.
7. IF a viewer calls the undo THEN the system SHALL refuse it as the import is refused today.
8. WHEN a batch has been undone THEN the system SHALL NOT count its trashed transactions as already imported, so the same file imports again.
9. IF a trashed transaction is restored while a live transaction in the plan holds its bank reference THEN the system SHALL refuse the restore rather than store the bank row twice.

**Independent Test**: Import 3 rows, one of them linking a forecast; undo; the 2 created rows are in the trash and the forecast is back to forecast with its old date and no bank reference.

---

### P5: Continue a review later

**User Story**: As a plan member on the phone, I want an unfinished review to wait for me, so that a long statement can be reviewed in parts.

**Why P5**: D5.

**Acceptance Criteria**:

1. WHEN a member changes a row in a review THEN the system SHALL store the change on the server before reporting it saved.
2. WHEN a member who has an open draft in the plan opens Import THEN the system SHALL offer "Continuar revisão" with the file name and how many rows were changed or looked at.
3. WHEN the member continues THEN the system SHALL show every choice made before, on any device.
4. WHEN a member with an open draft uploads another file THEN the system SHALL ask to continue the draft or discard it, and SHALL keep the draft until the member decides.
5. WHEN a draft is committed or discarded THEN the system SHALL delete it.
6. WHEN a draft has not changed for 30 days THEN the system SHALL delete it.
7. The system SHALL show a member's draft only to that member.

**Independent Test**: Upload a 10-row file, change two rows, reload the app on another browser; "Continuar revisão" shows the two changes.

---

## Edge Cases

- WHEN a statement has only already-imported rows THEN the system SHALL show the review with "Importar 0 · ignorar M" and the confirm control disabled.
- IF the commit fails THEN the system SHALL store nothing of that commit and keep the draft.
- WHEN two members commit reviews of the same rows THEN the system SHALL store each bank row once.
- WHEN the importer is no longer a member at commit THEN the system SHALL refuse the commit (404).

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| IMPR-01 | P1-1 | - | Pending |
| IMPR-02 | P1-2 | - | Pending |
| IMPR-03 | P1-3 | - | Pending |
| IMPR-04 | P1-4 | - | Pending |
| IMPR-05 | P1-5 | - | Pending |
| IMPR-06 | P1-6 | - | Pending |
| IMPR-07 | P1-7 | - | Pending |
| IMPR-08 | P1-8 | - | Pending |
| IMPR-10 | P2-1 | - | Pending |
| IMPR-11 | P2-2 | - | Pending |
| IMPR-12 | P2-3 | - | Pending |
| IMPR-13 | P2-4 | - | Pending |
| IMPR-14 | P2-5 | - | Pending |
| IMPR-15 | P2-6 | - | Pending |
| IMPR-16 | P2-7 | - | Pending |
| IMPR-20 | P3-1 | - | Pending |
| IMPR-21 | P3-2 | - | Pending |
| IMPR-22 | P3-3 | - | Pending |
| IMPR-23 | P3-4 | - | Pending |
| IMPR-24 | P3-5 | - | Pending |
| IMPR-30 | P4-1 | - | Pending |
| IMPR-31 | P4-2 | - | Pending |
| IMPR-32 | P4-3 | - | Pending |
| IMPR-33 | P4-4 | - | Pending |
| IMPR-34 | P4-5 | - | Pending |
| IMPR-35 | P4-6 | - | Pending |
| IMPR-36 | P4-7 | - | Pending |
| IMPR-37 | P4-8 | C54 | Pending |
| IMPR-38 | P4-9 | C55 | Pending |
| IMPR-40 | P5-1 | - | Pending |
| IMPR-41 | P5-2 | - | Pending |
| IMPR-42 | P5-3 | - | Pending |
| IMPR-43 | P5-4 | - | Pending |
| IMPR-44 | P5-5 | - | Pending |
| IMPR-45 | P5-6 | - | Pending |
| IMPR-46 | P5-7 | - | Pending |
| IMPR-50 | Edge: only already-imported rows | - | Pending |
| IMPR-51 | Edge: failed commit keeps draft | - | Pending |
| IMPR-52 | Edge: concurrent commits | - | Pending |
| IMPR-53 | Edge: importer left the plan | - | Pending |

**ID format:** P1-n → IMPR-0n, P2-n → IMPR-1(n-1), P3-n → IMPR-2(n-1), P4-n → IMPR-3(n-1), P5-n → IMPR-4(n-1), edge cases → IMPR-50..53.

**Coverage:** 38 total, 0 mapped to tasks.

---

## Sources

- `.specs/project/DESIGN-PLAN.md` - C10, R4, R5 and the phase 3 sequence.
- `.specs/STATE.md` AD-030 - neutral kinds and the import's card bill rule.
- Owner answers 2026-12-01 (D1–D5).

---

## Success Criteria

- [ ] A monthly statement goes in with no duplicate of anything sent through Claude or forecast by a series.
- [ ] From the second month, most rows need no change before "Importar".
- [ ] A wrong import is undone in one action.
