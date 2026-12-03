# Import Review Clarity Specification

**Date:** 2026-12-02
**Approved**: 2026-12-02 - user: "Sim"
**Status:** Approved.

## Problem Statement

Testing the review on a real November statement (2026-12-02), the user could not tell what "Vincular" does: whether their description, amount, category or person would be replaced. The row's title is the bank text and the user's own transaction appears only after "Vinculada a"; a new row shows neither its kind nor its category, so a card bill payment looks like an expense; the confirm control "Importar 33" counts 29 rows that create nothing; a payment recorded 15 days off the bank date showed as new and would have been stored twice; an empty statement opened an empty review; and a matched row's sheet offers fields the commit never applies.

## Goals

- [ ] Each row says in plain words what confirming will do to it, without opening it.
- [ ] A payment recorded with a date far from the bank's is flagged before it is stored twice.
- [ ] Nothing on the review promises a change that does not happen.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Grouping the review into sections | Option not chosen (D1); can follow later. |
| Linking automatically beyond 3 days | Rejected in D3: round, repeated amounts would link the wrong transaction. |
| Editing a recorded transaction from the review | Rejected in D5: undo would have to revert those edits. |
| Card bill import (R5) | Next feature. |

---

## Decisions (Discuss)

### D1: A matched row shows the user's own transaction, with the bank as confirmation

User 2026-12-02: "Seu lançamento em destaque (Recomendado)".

- Title: the user's description, with their category and person; the bank text small underneath.
- Badge "Já registrado" instead of "Vincular"; when the link changes something, the row says what ("data vai para
  14/11", "previsto → confirmado").
- Confirm control counts what happens: "Adicionar N · confirmar M" (ignored rows counted apart).

### D2: A new row shows the transaction it will create

User 2026-12-02: "Mostrar como vai entrar (Recomendado)".

- Badge "Novo" instead of "Importar".
- The card shows kind (Fatura, Entre membros…), category and person, with "sugerido" next to what the app guessed.
- Missing category reads "Sem categoria · toque para completar".

### D3: A near match is offered, never linked on its own

User 2026-12-02: "Avisar e oferecer (Recomendado)".

- A new row whose amount and type match a transaction with no bank data dated 4–30 days away shows
  "Parecido com <descrição> (<data>)" and an "É esse" control that turns the row into a match of that transaction.
- It is never chosen automatically (round, repeated amounts would link the wrong one).
- Found case: "Pagamento de Michael" R$ 6,66 recorded 29/11, bank 14/11.

### D4: A statement with no movements opens no review

User 2026-12-02: "Avisar e não abrir (Recomendado)".

- Uploading a file with no rows answers "Este extrato não tem movimentações" and creates no draft; the page stays on
  the upload screen.

### D5: A matched row's sheet offers only choices that happen

User 2026-12-02: "Só escolhas claras (Recomendado)".

- The sheet shows the recorded transaction read-only, with the other candidates to pick from, plus
  "Não é este, adicionar como novo" and "Ignorar".
- No description, category or people fields on a matched row (the commit never applied them); editing the recorded
  transaction stays in Transactions.

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Near-match window (D3) | Same type and amount to the cent, 4 to 30 days either way, no bank reference or bank text, not trashed, not already the target of another row of the review; closest date first, at most 3 shown | Wide enough for the found case (15 days), small enough to stay readable | y (D3 question) |
| What "changes" a matched row lists | The date when the bank's differs; "previsto → confirmado" when the transaction is a forecast or pending; nothing else (description, category, people and amount never change) | Those are the only fields the link writes | y (D1 question) |
| Counts on the confirm control | "Adicionar N · confirmar M"; when ignored or already-imported rows exist, " · ignorar K" is appended | Each word is what happens to that many rows | y (D1 question) |
| Copy of the actions | "Novo", "Já registrado", "Ignorar", "Já importada" | Plain words for what the member sees | y (D1, D2) |
| Who reports an empty file | The server refuses the upload with a new 422 problem (`import-file-empty`), so no draft is stored | A rule that changes what the user sees runs where the ITs reach it | n |

Open questions: none.

---

## User Stories

### P1: A matched row shows what the member recorded ⭐ MVP

**User Story**: As a plan member, I want a bank row that matches something I already recorded to show my own transaction, so that I know confirming keeps what I wrote.

**Why P1**: D1; the doubt that stopped the first real import.

**Acceptance Criteria**:

1. WHEN a row's action is the match of a recorded transaction THEN the system SHALL show as its title that transaction's description, with its date, category and people, and the bank text in smaller type below.
2. The system SHALL label such a row "Já registrado".
3. WHEN the bank date differs from the recorded transaction's date THEN the row SHALL say the date moves to the bank date.
4. WHEN the recorded transaction is a forecast or pending THEN the row SHALL say it becomes confirmed.
5. The system SHALL show the confirm control as "Adicionar N · confirmar M", where N counts new rows and M matched rows, followed by " · ignorar K" only when K ignored or already-imported rows exist.

**Independent Test**: Record "Táxi" R$ 21,00 on 12/11 as a forecast; upload a statement with that Pix on 13/11; the row reads "Táxi", "Já registrado", the move to 13/11 and "previsto → confirmado", and the button reads "Adicionar 0 · confirmar 1".

---

### P2: A new row shows the transaction it will create

**User Story**: As a plan member, I want a new row to show its kind, category and person, so that I see what will be stored without opening every row.

**Why P2**: D2.

**Acceptance Criteria**:

1. The system SHALL label a row that creates a transaction "Novo".
2. The row SHALL show its kind when it has one, its category and its people, each marked "sugerido" when the app filled it.
3. WHEN a new row has no category and no kind THEN the row SHALL read "Sem categoria · toque para completar".

**Independent Test**: Upload a statement with a "Pagamento de fatura" row and an unknown Pix; the first reads "Novo", "Fatura (sugerido)"; the second "Sem categoria · toque para completar".

---

### P3: A near match is offered, never linked on its own

**User Story**: As a plan member, I want the review to point out a recorded transaction with the same amount but a distant date, so that I do not store a payment twice.

**Why P3**: D3; "Pagamento de Michael" R$ 6,66 recorded 29/11, bank 14/11.

**Acceptance Criteria**:

1. WHEN a new row has the same type and amount as a recorded transaction dated 4 to 30 days away that has no bank data, is not trashed and is not the target of another row THEN the row SHALL show "Parecido com <descrição> (<data>)" and an "É esse" control.
2. WHEN the member uses "É esse" THEN the system SHALL turn the row into a match of that transaction, as P1 shows it.
3. The system SHALL NOT turn a row into a match of a near-match transaction without the member's action.
4. WHEN several transactions qualify THEN the system SHALL offer the closest dates first, at most 3.

**Independent Test**: Record "Pagamento de Michael" R$ 6,66 on 29/11; upload a statement with R$ 6,66 received on 14/11; the row is "Novo" with "Parecido com Pagamento de Michael (29/11)"; "É esse" turns it into "Já registrado" and the button counts it as confirmed.

---

### P4: An empty statement opens no review

**User Story**: As a plan member, I want an empty statement to be refused with a clear message, so that no empty review stays waiting for me.

**Why P4**: D4.

**Acceptance Criteria**:

1. WHEN a member uploads a valid statement with no movements THEN the system SHALL refuse it with "Este extrato não tem movimentações", store no draft, and stay on the upload screen.

**Independent Test**: Upload a statement with only the header line; the message shows, and opening Import again shows the upload screen, not "Continuar revisão".

---

### P5: A matched row's sheet offers only choices that happen

**User Story**: As a plan member, I want the sheet of a matched row to offer only what confirming will do, so that I do not edit fields that are thrown away.

**Why P5**: D5.

**Acceptance Criteria**:

1. WHEN a member opens a matched row THEN the sheet SHALL show the recorded transaction without editable description, category, people or kind fields.
2. The sheet SHALL list the other match candidates to choose from, and the near matches of P3 when there are any.
3. The sheet SHALL offer "Não é este, adicionar como novo" and "Ignorar".
4. WHEN the member chooses "Não é este, adicionar como novo" THEN the row SHALL become "Novo" with the fields of P2 editable.

**Independent Test**: Open a "Já registrado" row; no text or category field shows; choose another candidate and save, the row shows that transaction; choose "adicionar como novo", the row becomes "Novo".

---

## Edge Cases

- WHEN a near-match transaction is linked by another commit before this one THEN the system SHALL import the row as new, as an ordinary link target that is gone.
- WHEN a row chosen through "É esse" is set back to new THEN the system SHALL offer the near match again.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| IRC-01 | P1-1 | - | Pending |
| IRC-02 | P1-2 | - | Pending |
| IRC-03 | P1-3 | - | Pending |
| IRC-04 | P1-4 | - | Pending |
| IRC-05 | P1-5 | - | Pending |
| IRC-10 | P2-1 | - | Pending |
| IRC-11 | P2-2 | - | Pending |
| IRC-12 | P2-3 | - | Pending |
| IRC-20 | P3-1 | - | Pending |
| IRC-21 | P3-2 | - | Pending |
| IRC-22 | P3-3 | - | Pending |
| IRC-23 | P3-4 | - | Pending |
| IRC-30 | P4-1 | - | Pending |
| IRC-40 | P5-1 | - | Pending |
| IRC-41 | P5-2 | - | Pending |
| IRC-42 | P5-3 | - | Pending |
| IRC-43 | P5-4 | - | Pending |
| IRC-50 | Edge: near match linked meanwhile | - | Pending |
| IRC-51 | Edge: near match offered again | - | Pending |

**ID format:** P1-n → IRC-0n, P2-n → IRC-1(n-1), P3-n → IRC-2(n-1), P4-n → IRC-3(n-1), P5-n → IRC-4(n-1), edge cases → IRC-50..51.

**Coverage:** 19 total, 0 mapped to tasks.

---

## Sources

- `.specs/features/import-review/spec.md` - the review this changes.
- Owner test on the real November statement and answers 2026-12-02 (D1–D5).

---

## Success Criteria

- [ ] The next real import is confirmed without asking what a row will do.
- [ ] No payment recorded by hand is stored twice by an import.
