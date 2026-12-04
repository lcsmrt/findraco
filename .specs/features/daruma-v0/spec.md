# Daruma v0 — The Ritual and Sleep — Specification

**Date:** 2026-12-02
**Approved**: 2026-12-02 - user: "pode corrigir e pode marcar a spec como aprovada também"
**Status:** Approved.

## Problem Statement

Lucas tracks his life in Markdown (`~/dev/raifu`) and reports to Claude every night, but chronic habits break the same way: a month of good streaks, one bad night, then "taco foda-se e paro". Sleep is the habit that drags the others down: in weeks 7–8 he slept at 1h–4h, often after programming in hyperfocus. Daruma is a gamified, RPG-flavoured personal app whose v0 tests one hypothesis: **a ritual with a scoreboard makes him come back after failing**, on the most important habit, sleep.

## Goals

- [ ] The nightly ritual happens on 5 of 7 nights in 4 of 5 weeks (paused nights excluded).
- [ ] After a failed night, a "fiz" night follows within 2 days.
- [ ] Stop rule: if after 5 weeks the app does not beat the Markdown report, it is reviewed before v0.5.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Attributes with decay, named levels, weekly XP cap per area | v0.5 "Forma". |
| Training (sheets, progression, records), Traços, pacts, finance missions | v1. |
| A second habit in focus, habit lifecycle foco → consolidando → manutenção | v1, after sleep consolidates. |
| Calling findraco (finance data) | Finanças has no points in v0 (D3); the contract arrives with finance missions. |
| Agenda, phone notifications, gold/shop, themes, narrative, party | v2+. |
| Public sign-up, other users | Single user in v0; the model is multi-user ready (owner on every row). |
| A separate authentication service | Future; v0 only makes the issuer swappable (D1). |
| A technical lock on programming after 22h45 | D9: discipline, not code. |
| Encrypted off-VPS backup | Done in the VPS migration (2026-12-05/06), a prerequisite for deploy, not code in this feature. |

---

## Decisions (Discuss)

Gathered 2026-12-02 in the requirements interview; full record in `context.md`.

- **D1 — Lives in findraco, separate to the user.** A module of the findraco backend: own Postgres schema and role, own PWA, own MCP connector, boundary enforced by ArchUnit. Moves to its own service at the first external user or if findraco deploys break Daruma often. User: "Vamos fechar com a opção A."
- **D2 — Distinct products.** Daruma and findraco look like different products; the login is a neutral-brand account; if a hub ever exists it is Daruma. User: "precisa ser totalmente separado, distinto. Visualmente..."
- **D3 — Areas Corpo and Finanças.** Finanças shows with no points ("em breve"). User: "Só Corpo e Finanças"; "Aparece, ainda sem pontos".
- **D4 — Game rules are global.** Formulas and rules are versioned, change any time for balance and realism, and the player does not edit them. User: "tem que ser a qualquer momento. O critério tem que ser mais pra balanceamento e realismo".
- **D5 — Sleep "fiz"** = in bed by 23h30.
- **D6 — One goal: 5 nights a week.** The minimum of 3 was dropped on 2026-12-03 once modo fôlego and the 3-night bonus were gone. Baseline seen before deciding: ~22% of recorded nights on time, no week above 2 known. User: "Mantém 5 e 3", then "Deixa so uma meta mesmo. Mais simples".
- **D7 — When to record:** at bedtime or any time later, with no damage for lateness. User: "Na hora de deitar OU no dia seguinte."
- **D8 — Domains:** no new domain; two hosts under `lcsmrt.com`: `findraco.lcsmrt.com` (unchanged, login screen untouched) and `daruma.lcsmrt.com`. Each front has its own login screen; both call the same authentication backend. User: "a gente não pode ter uma tela de login diferente para cada... consumiriam o mesmo back-end de autenticação"; "eu não quero mudar a tela do Findraco".
- **D11 — Product name: Daruma.** The Japanese doll that always stands back up; one eye painted when a goal is set, the other when it is reached. The Markdown life system keeps the name raifu. User: "Bora de daruma".
- **D9 — No technical time lock.**
- **D10 — Folga (provisional):** 1 per week, marked before 23h30 of that night, never counts as "fiz"; it only spares the night's HP loss. User: "pode ser, depois a gente discute. Eu vou decidir melhor usando do que filosofando".
- **D13 — Recording window and silence.** A night can be recorded or corrected until its week closes: 23:59 of the Monday after that week's Sunday; after that it is final. While nights are open and unrecorded, the screen and every Claude reply warn which ones and the deadline. A week with any night left `sem registro` earns no weekly bonus; silence is not punished otherwise. User: "faz sentido ficar até o fechamento da semana, com aviso" (2026-12-03, replacing "até o fim do dia seguinte").
- **D14 — Folga can be planned ahead** for a future night, and removed until 23:30 of that night; still 1 per week. User: "Pode marcar com antecedência".
- **D15 — Daruma front: pt-BR only, no Storybook in v0**; copy in one keyed file; the other findraco front rules apply. User: "Só pt-BR, sem Storybook na v0".
- **D12 — No modo fôlego, no wager, no minimum bonus in v0.** Relief is the folga, chosen by the player; nothing lowers the goal on its own and nothing pays for 3 nights. The only weekly bonus is +30 at 5 nights. User: "Sem aposta agora, só folga e bônus padrão"; "não entendi isso de bonus com 3 dias, pra mim não tem sentido".

---

## Assumptions & Open Questions

Game numbers are global rules (D4): these are starting values, tuned by use.

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Night identity | A night is named by the calendar date it starts (night of 2026-12-02 = evening of the 2nd). | Matches "dormi tarde ontem". | n |
| Day rollover | 04:00 in the user's timezone (America/Sao_Paulo); stored per fact. | Foundation 4. | y |
| Week | Monday–Sunday, by night date. | ISO week; Sunday is the checkpoint day in daruma. | n |
| Earliest record of a night | "fiz"/"falhei" for night N accepted from 20:00 of day N; never for a future night. | Allows bedtime recording (D7), blocks pre-claiming. | n |
| Correction | A new fact for the same night supersedes the previous one; both are kept. | Foundation 2 (immutable facts). | y |
| XP | +10 per "fiz"; +10 return bonus on the first "fiz" within 2 nights after a "falhei", at most once per week; +30 when the week reaches 5 nights. | Milkman 2021 (return bonus); D12. The weekly cap stops farming. | y |
| Level | Growing curve: going from level n to n+1 costs 50 × n XP (level 2 at 50, level 5 at 500, level 10 at 2,250); level never falls, even if a rule change lowers recomputed XP. | Early levels easy, later ones harder (user, 2026-12-02). At ~80 XP/week: level 5 in ~6 weeks, level 10 in ~7 months. | n |
| HP | 100 − 15 × "falhei" nights among the last 7 nights; folga and "sem registro" cost nothing. | HP reflects the week; retroactive logging has no damage. | n |
| Pause | A planned date range, created before it starts; paused nights neither count nor cost; that week's goals scale to `round(goal × unpaused nights / 7)`. | Holidays from 15/12 to 29 or 30/12 (end date to confirm) count as pause. | n |
| Sensitivity | Every item has a sensitivity level; the sleep habit is `normal`. Scope `daruma.sensitive` exists and no v0 tool needs it. | Foundation 7; sleep is self-tracked behaviour, not a medical record. | n |
| Paused night at week close | A paused night counts as recorded for the "all 7 nights recorded" rule. | Pause is a planned record, not silence (D13). | n |
| Fully paused week | A week whose scaled goal is 0 earns no weekly bonus. | Otherwise pause becomes an XP source (design Q2). | y |
| Recording on a paused night | Rejected with "Essa noite está em pausa." | Accepting and ignoring confuses (design Q3). | n |
| Export and delete | On a "Conta" screen of the PWA; delete requires typing APAGAR; not MCP tools. | Destructive action stays out of chat (design Q5). | n |
| Domain | `daruma.lcsmrt.com`. The OAuth consent for the Daruma Claude connector stays on the existing issuer (shown once, when connecting). | D8, D11. | y |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Record a night through Claude ⭐ MVP

**User Story**: As Lucas, I want to tell Claude how I slept so that the nightly report also scores the habit, without opening an app.

**Acceptance Criteria**:

1. WHEN the `registrar_noite` MCP tool is called with a night date and a result `fiz`, `falhei` or `folga` THEN the system SHALL store an immutable fact with owner, night date, result, recorded-at instant, timezone and schema version.
2. WHEN the tool is called without a night date THEN the system SHALL record the most recent night that already started (after 20:00 of day N it is night N; before 04:00 it is still night N−1).
3. IF a `fiz` or `falhei` is recorded for a future night, or for today before 20:00, THEN the system SHALL reject the call with the message "Essa noite ainda não começou." and store nothing.
4. WHEN a second fact is recorded for the same night THEN the system SHALL use the newest one for scoring and keep the older one.
5. IF a `folga` is recorded after 23:30 of its night THEN the system SHALL reject it with "Folga só vale marcada até 23h30 da própria noite."
5b. WHEN a `folga` is recorded for a future night THEN the system SHALL accept it, and SHALL let it be removed until 23:30 of that night.
6. IF a `folga` is recorded in a week that already has one THEN the system SHALL reject it with "Já existe uma folga nesta semana."
7. WHILE a night has no fact the system SHALL report it as `sem registro`, never as `falhei`.
8. WHEN a night is recorded late, up to 23:59 of the Monday after its week, THEN the system SHALL score it exactly as if it had been recorded on time.
11. IF a night is recorded or corrected after 23:59 of the Monday after its week THEN the system SHALL reject it with "O prazo dessa noite acabou." and the night stays as it was.
12. WHILE any night of an open week is `sem registro` the tool response SHALL list those nights and the deadline (e.g. "2 noites sem registro (sex 11, sáb 12) · prazo seg 14/12 23h59").
9. WHEN a call succeeds THEN the tool SHALL return the structured result (night, result, XP gained, level, HP, week progress) and a narration built from a fixed template, never free text.
10. IF the token lacks scope `daruma.write` THEN the system SHALL answer 403 and store nothing.

**Independent Test**: In Claude, "dormi às 23h ontem" → the tool records night N−1 as `fiz` and replies with XP, HP and "3/5 nesta semana".

---

### P1: See the character and the week ⭐ MVP

**User Story**: As Lucas, I want one phone screen with my character and this week's nights so that I see progress at a glance and can record without Claude.

**Acceptance Criteria**:

1. WHEN Lucas opens the Daruma PWA signed in THEN the system SHALL show level, XP toward the next level, HP, the habit in focus (sono, área Corpo) and this week's seven nights with their states (`fiz`, `falhei`, `folga`, `pausa`, `sem registro`).
2. The screen SHALL show week progress as "N/5".
3. The screen SHALL show the area Finanças with the label "em breve" and no score.
4. WHEN Lucas taps `fiz`, `falhei` or `folga` THEN the system SHALL record it for the night selected by rule 2 of the previous story and show "Noite de <dd/mm> registrada" with the result.
5. WHEN tonight (or the night selected by default) already has a fact THEN the screen SHALL show it as registered and offer to change it.
5b. WHILE any night of an open week is `sem registro` the screen SHALL show those nights and the deadline to record them.
6. IF the API cannot be reached THEN the screen SHALL show "Sem conexão — nada foi registrado." and keep the buttons enabled for a retry.
7. WHILE nobody is signed in the PWA SHALL send the user to the account sign-in and show no data.
8. The PWA SHALL use Daruma's own name, icon, colours and domain, sharing no visual identity with findraco.

**Independent Test**: On the phone, tap `fiz` → the night turns green-equivalent (not red/green coded failure), XP rises, "Noite de 02/12 registrada" appears.

---

### P1: Score computed from facts ⭐ MVP

**User Story**: As Lucas, I want the score computed by fixed, versioned rules so that it feels like a game rule and not a mood.

**Acceptance Criteria**:

1. The system SHALL compute XP, level, HP, week progress and weekly bonus from the stored facts and the current rules version, never from stored totals.
2. WHEN the rules version changes THEN the system SHALL recompute everything from the facts with the new rules.
3. IF a recomputation gives a lower level than the highest level ever reached THEN the system SHALL keep showing the highest level reached.
4. WHEN the first `fiz` within 2 nights after a `falhei` is recorded THEN the system SHALL add the return bonus, unless that week already has one.
5. WHEN a week reaches its goal THEN the system SHALL add the weekly bonus (+30) once, even if a later correction is recorded for another night of that week that keeps the goal.
5a. IF any night of the week ends its recording window as `sem registro` THEN the system SHALL give that week no weekly bonus; nightly XP stays.
6. IF a later correction drops a week below its goal THEN the system SHALL remove that week's bonus from XP (level still never falls, rule 3).
7. Every response carrying a score SHALL carry the rules version used.
8. WHILE a user has up to 3,650 facts (10 years of nights) the system SHALL answer the score in under 200 ms at p95 on the production host, computing from facts.

**Independent Test**: Seed facts for two weeks, compute; bump the rules version with a different XP per fiz; the score changes and the level never drops below its prior maximum.

---

### P1: Separate identity, token and data ⭐ MVP

**User Story**: As Lucas, I want Daruma isolated from findraco so that one product cannot read the other's data and I can split them later.

**Acceptance Criteria**:

1. The authorization server SHALL issue tokens per resource: a token for the Daruma MCP resource carries Daruma's audience and `daruma.*` scopes; a findraco token carries findraco's.
2. IF a findraco token is presented to a Daruma endpoint THEN the system SHALL answer 401, and IF a Daruma token is presented to a findraco endpoint THEN the system SHALL answer 401.
3. The Daruma MCP endpoint SHALL publish its own protected-resource metadata (RFC 9728) at Daruma's domain.
4. The Daruma PWA SHALL have its own login screen on the Daruma host, calling the shared authentication backend, and the session it gets SHALL be valid for Daruma only: a findraco session SHALL NOT open Daruma and a Daruma session SHALL NOT open findraco.
5. The system SHALL identify the Daruma user by the pair (issuer, subject), with no foreign key to findraco's user table.
6. Daruma data SHALL live in the Postgres schema `daruma`, accessed by a database role with no privileges on findraco's schema, with its own migration history.
7. The build SHALL fail if any Daruma class depends on a findraco module class or vice versa, except through a declared contract package.
8. The application logs SHALL contain no fact content (results, notes), only metadata (route, status, duration, user id).
9. The existing findraco web login and MCP connector SHALL keep working unchanged.

**Independent Test**: Contract tests: cross-audience tokens are refused both ways; ArchUnit fails on a planted import; the `daruma` role cannot `SELECT` a findraco table.

---

### P2: Plan a pause

**User Story**: As Lucas, I want to plan a pause (holidays from 15/12) so that nights off by design do not count against me.

**Acceptance Criteria**:

1. WHEN `planejar_pausa` is called with a start and end date, start not before tomorrow, THEN the system SHALL store the pause and mark those nights `pausa`.
2. IF the start date is today or earlier THEN the system SHALL reject it with "Pausa precisa começar a partir de amanhã."
3. WHILE a night is inside a pause the system SHALL neither count it toward the goal nor reduce HP.
4. WHEN a week contains paused nights THEN the system SHALL scale its goal to `round(5 × unpaused nights / 7)`.
5. WHEN a pause is cancelled before it starts THEN the system SHALL remove it; IF it already started THEN the system SHALL end it today.

**Independent Test**: Plan 15–29/12; the week of 22–28/12 shows 7 `pausa` nights and goal 0/0, with no HP change.

---

### P2: Export and delete my data

**User Story**: As Lucas, I want to export and erase my Daruma data so that "facts are immutable" never means "kept forever".

**Acceptance Criteria**:

1. WHEN export is requested THEN the system SHALL return every Daruma fact and pause of the user as JSON, with rules version and timezone per fact.
2. WHEN deletion is confirmed THEN the system SHALL delete every Daruma row of the user and leave the account and findraco data untouched.

**Independent Test**: Export, delete, export again → empty; findraco still works.

---

## Edge Cases

- WHEN a night crosses the 04:00 rollover unrecorded THEN it SHALL stay `sem registro` with no penalty.
- WHEN the timezone of a fact differs from the user's current one THEN the system SHALL judge the night by the timezone stored on the fact.
- IF the same MCP call is retried with the same idempotency key THEN the system SHALL store one fact and return the same result.
- WHEN no fact exists at all THEN the screen SHALL show level 1, 0 XP, 100 HP and seven `sem registro` nights.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| DARUMA-01 | P1: Record a night through Claude | Design | Pending |
| DARUMA-02 | P1: See the character and the week | Design | Pending |
| DARUMA-03 | P1: Score computed from facts | Design | Pending |
| DARUMA-04 | P1: Separate identity, token and data | Design | Pending |
| DARUMA-05 | P2: Plan a pause | Design | Pending |
| DARUMA-06 | P2: Export and delete my data | Design | Pending |

**Coverage:** 6 total, 0 mapped to tasks.

---

## Sources

- Requirements page "Levantamento do Raifu App" v19 — https://claude.ai/artifact/4GVGphnDCHrPnSKjtgvoaH — needs, foundations, rascunho v2, both deliberations.
- `~/dev/raifu/semanas/2026-11-30-semana-09.md` — fixed routine (celular fora 22h45, cama 23h30), holidays (now 15/12 to 29 or 30/12, per the user on 2026-12-02).
- `context.md` — decisions D1–D15 in the user's words.

---

## Success Criteria

- [ ] 4 of 5 weeks with the ritual on 5 of 7 nights (pause excluded).
- [ ] Every `falhei` followed by a `fiz` within 2 nights in most cases.
- [ ] Recording a night takes one MCP call or one tap.
