# Series Items & MCP Capture Specification

**Date:** 2026-12-01
**Approved**: 2026-12-01 - user: "Aprovo"
**Status:** Approved.

## Problem Statement

A series (installment or recurring) carries no line items. Its definition stores none, and the series edit form hides the field and sends an empty list, so a fixed breakdown such as "subscription = internet (Home) + streaming (Leisure)" cannot be recorded. The MCP connector creates one-off transactions only: it cannot create an installment or recurring series, takes no line items, and changes only one occurrence of a series. Both gaps block capture through Claude before the import work (C10/R4) starts.

## Goals

- [ ] A series carries items that every occurrence copies, editable with the usual scopes in the app.
- [ ] Claude creates installment and recurring series through MCP, items included.
- [ ] Claude reads, adds and replaces the items of any transaction, and edits a series occurrence with a scope.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Rescaling items when a confirmation or an edit lowers the amount | D4: refused, as today. |
| Keeping one occurrence's own items through a later "This and following"/"All" edit | Existing series-edit rule (series-edit D9): a bulk edit overwrites occurrences in its scope. |
| Backfilling items into existing series | They have none today; nothing to migrate. |
| Item-level attribution to one member | Existing AD-008: items follow the transaction's shares. |
| Series with a kind (TRANSFER, REFUND, REPAYMENT…) through MCP | A series carries no kind today; unchanged. |
| Non-monthly intervals | Only MONTHLY exists. |

---

## Decisions (Discuss)
### D1: Series items live on the series template
- **Asked**: 2026-12-01. "Where should a series' items live?"
- **Answer**: On the series (user: "Na série (Recomendado)").
- **Meaning**: The items are part of the series definition, like the participants, and every generated occurrence gets a copy. A series edit applies to them with the usual scope (This one / This and following / All), so changing one month only is the "This one" scope. For an installment series, item amounts are per parcel.
- **Rejected**: items on single occurrences only (cheaper, but a fixed breakdown must be redone every month and future occurrences come out empty).

### D2: A separate MCP tool creates series
- **Asked**: 2026-12-01. "How should Claude (via MCP) create installments/recurring series and pass items?"
- **Answer**: A new tool (user: "Ferramenta nova (Recomendado)").
- **Meaning**: A new `create_series` tool takes either installments (N parcels, current parcel k) or a monthly recurrence (optional end date), plus items. `create_transaction` and `update_transaction` also take items. `create_transaction` stays one-off only.
- **Rejected**: repetition fields on `create_transaction` (a long description full of "X only with Y", and invalid mixes such as a recurring REPAYMENT).

### D3: An MCP edit of a series occurrence takes a scope
- **Asked**: 2026-12-01. "When Claude edits a transaction that belongs to a series, how far does the change reach?"
- **Answer**: Claude chooses (user: "Claude escolhe (Recomendado)").
- **Meaning**: `update_transaction` gains an optional scope for an occurrence of a series: THIS_ONE (default), THIS_AND_FOLLOWING or ALL, the same scopes the app offers. Claude asks the user when the reach is unclear.
- **Rejected**: this occurrence only (safer against a wrong bulk edit, but series items and price changes could not be made through Claude).

### D4: Confirming below the items' sum is refused, as today
- **Asked**: 2026-12-01. "A recurring bill with items is confirmed with a real amount below its items' sum. What happens?"
- **Answer**: Refuse, as today (user: "Recusar (como hoje)").
- **Meaning**: The confirmation answers 422 and the items stay. The user (or Claude) edits the items first, then confirms.
- **Rejected**: rescaling the items to the confirmed amount, either only when they cover the whole amount or always.

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| How MCP `items` changes a transaction | Passing `items` replaces the whole list; `removeItems: true` clears it; omitting both keeps the stored items | A full list is unambiguous and matches the API; Claude reads the current items first (SITM-10) | n |
| Item bounds on a series | Same as a one-off: at most 100 items, each positive with at most 2 decimals, sum at most the occurrence amount (per parcel for installments) | One rule for every transaction | n |
| `create_series` attribution and confirmation | `attributedTo` as in `create_transaction` (one name = all, two or more = equal split); `requiresConfirmation` optional, default true as in the app | Same behavior as the existing tools and the app | n |
| `scope` on a transaction outside a series | Ignored | Same as `delete_transaction` | n |
| Which items the series edit form shows | The items of the occurrence being edited | That occurrence is what the user opened; the chosen scope then decides where they apply | n |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Items on a series in the app ⭐ MVP

**User Story**: As a plan member, I want to give a series line items once and have every occurrence carry them, so that a fixed breakdown is not retyped each month.

**Why P1**: The base for the MCP stories; without it Claude has nowhere to put a series' items.

**Acceptance Criteria**:

1. WHEN a member creates a series with items THEN the system SHALL store a copy of those items, with description, amount, category and quantity, on every generated occurrence.
2. WHEN an open-ended recurring series generates new occurrences past its horizon THEN the system SHALL give each new occurrence the series' current items.
3. WHEN a member edits a series with items under scope This one THEN the system SHALL replace the items of the pivot occurrence only.
4. WHEN a member edits a series with items under scope This and following THEN the system SHALL replace the items of the pivot and every later occurrence, and future generated occurrences SHALL carry the new items.
5. WHEN a member edits a series with items under scope All THEN the system SHALL replace the items of every occurrence of the series.
6. IF the items of a series request sum to more than the per-occurrence amount THEN the system SHALL answer 422 with the existing items-exceed-amount problem type and change nothing.
7. IF an occurrence's confirmation amount is below the sum of its items THEN the system SHALL answer 422 with the existing items-exceed-amount problem type and keep the occurrence unconfirmed with its items.
8. WHEN a member opens the create form with repetition turned on THEN the frontend SHALL show the items field.
9. WHEN a member opens the edit form of a series occurrence THEN the frontend SHALL show the items field loaded with that occurrence's items.
10. The category breakdown SHALL count series occurrence items exactly as one-off items (AD-007 partition).
11. The system SHALL list every occurrence's items in the order they were given. (Added at the walk, W1.)

**Independent Test**: Create a monthly series of R$ 100 with items R$ 70 Home + R$ 30 Leisure; every occurrence lists both items and the dashboard puts R$ 70 in Home and R$ 30 in Leisure for each month.

---

### P2: Create a series through MCP

**User Story**: As the user talking to Claude, I want Claude to record "12x of R$ 50 at the store" or "Netflix R$ 40 every month", so that I do not open the app for it.

**Why P2**: The first capture gap the user named.

**Acceptance Criteria**:

1. WHEN Claude calls `create_series` with mode INSTALLMENT, a parcel count N and an optional current parcel k (default 1) THEN the system SHALL create parcels k..N as the app does (AD-003).
2. WHEN Claude calls `create_series` with mode RECURRING and an optional end date THEN the system SHALL create a monthly series, open-ended when the end date is omitted.
3. WHEN Claude calls `create_series` with items THEN the system SHALL store them on the series as P1-1 does.
4. WHEN `create_series` succeeds THEN the tool SHALL return the series' description, amount, mode, first and last occurrence dates (no last date when open-ended), number of occurrences created and the items.
5. IF `create_series` names an unknown category, member or contact THEN the tool SHALL return the same error message the existing tools give for that name, and create nothing.
6. IF `create_series` breaks a series rule (N outside 2..120, k above N, end date before start, items above the amount) THEN the tool SHALL return an error that names the rule, and create nothing.

**Independent Test**: Ask Claude to record "fone 10x R$ 30, já paguei 3"; the plan gets parcels 4/10..10/10 of R$ 30.

> Corrected at verification (finding 4): the first wording said 3/10..10/10, which contradicts "already paid 3". Per AD-003 the current parcel k is the one due in the start month, so three paid parcels mean k = 4; the `create_series` description maps it that way.

---

### P3: Items and scoped edits through MCP

**User Story**: As the user talking to Claude, I want Claude to add items to any transaction and change a series from one month onward, so that captures and price changes go through the chat.

**Why P3**: Builds on P1 and P2.

**Acceptance Criteria**:

1. WHEN Claude calls `create_transaction` with items THEN the system SHALL store them on the transaction.
2. IF `create_transaction` passes items with a kind that takes none (TRANSFER, CARD_BILL_PAYMENT, SAVINGS, REPAYMENT) THEN the tool SHALL return an error and create nothing.
3. WHEN Claude calls `update_transaction` with items THEN the system SHALL replace the transaction's items with them.
4. WHEN Claude calls `update_transaction` with `removeItems` true THEN the system SHALL leave the transaction with no items.
5. WHEN Claude calls `update_transaction` with neither items nor `removeItems` THEN the system SHALL keep the stored items.
6. WHEN Claude calls `update_transaction` on a series occurrence with no scope THEN the system SHALL change only that occurrence.
7. WHEN Claude calls `update_transaction` on a series occurrence with scope THIS_AND_FOLLOWING THEN the system SHALL apply the change to that occurrence, every later one and the series' future occurrences.
8. WHEN Claude calls `update_transaction` on a series occurrence with scope ALL THEN the system SHALL apply the change to every occurrence of the series.
9. IF a scoped `update_transaction` breaks a series edit rule (for example a new date under ALL) THEN the tool SHALL return an error that names the rule, and change nothing.
10. The `list_transactions` rows SHALL include each transaction's items with description, amount and category.
11. The `update_transaction` description SHALL tell Claude to ask the user which scope applies when the request does not say.

**Independent Test**: Ask Claude "a assinatura subiu pra R$ 110 a partir deste mês"; this month's and later occurrences become R$ 110, earlier ones stay R$ 100.

---

## Edge Cases

- IF a series edit lowers the per-occurrence amount below the sum of the items THEN the system SHALL answer 422 and change nothing.
- WHEN a series edit sends an empty items list THEN the system SHALL remove the items from the occurrences in scope.
- IF a member without edit rights on the row calls any of these tools THEN the system SHALL refuse as the existing edit endpoints do.
- WHEN an occurrence in the trash is restored THEN the system SHALL restore it with the items it had.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| SITM-01 | P1-1 create with items | - | Pending |
| SITM-02 | P1-2 top-up copies items | - | Pending |
| SITM-03 | P1-3..5 scoped item edits | - | Pending |
| SITM-04 | P1-6, edge cases: sum bound | - | Pending |
| SITM-05 | P1-7 confirm refused | - | Pending |
| SITM-06 | P1-8..9 form shows items | - | Pending |
| SITM-07 | P1-10 breakdown | - | Pending |
| MCPS-01 | P2-1..2 create_series modes | - | Pending |
| MCPS-02 | P2-3..4 items and answer | - | Pending |
| MCPS-03 | P2-5..6 errors | - | Pending |
| MCPS-04 | P3-1..2 create_transaction items | - | Pending |
| MCPS-05 | P3-3..5 update items | - | Pending |
| MCPS-06 | P3-6..9, P3-11 scoped update | - | Pending |
| SITM-10 | P3-10 list shows items | - | Pending |
| SITM-11 | P1-11 item order kept (walk W1) | - | Pending |

**Coverage:** 15 total, 0 mapped to tasks.

---

## Success Criteria

- [ ] A series with items shows them on every occurrence and in the dashboard breakdown.
- [ ] Claude records installment and recurring series, with items, in one tool call.
- [ ] Claude applies a price change "from this month on" in one tool call.
