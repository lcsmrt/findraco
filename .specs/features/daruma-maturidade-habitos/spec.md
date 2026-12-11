# Daruma: habit maturity and focus habit Specification

**Approved**: 2026-12-11 - user: "Cara, pode seguir até o final. Não precisa ficar me perguntando, não. Amanhã eu vejo como é que ficou e é isso aí. Pode seguir, taca o pau." (rows marked `n` are defaults the user delegated; he reviews the result after)

## Problem Statement

Daruma judges habits through Saúde, which reads every week without records as a failure since the oldest record:
logging 2025 books dropped Saúde from 100 to 3. Habit formation, the app's core purpose ("facilitar a consistência,
incentivar os hábitos, freiar os ciclos de excesso e falta"), has no mechanism of its own, and the player's pain is
the boom-bust cycle of starting every habit at once. This feature gives each habit a maturity built from repetitions
done and logged on time, and a focus habit that holds the player's attention on one habit until it is stable.
Decisions and evidence: `../daruma-formacao-habitos/context.md` (F1-F19).

## Goals

- [ ] Each of the three habits (Sono, Treino, Leitura) shows a maturity stage recomputed from the facts.
- [ ] The player has one focus habit, and adds another only once every focus is Estável.
- [ ] No number on screen or in Claude's answers comes from Saúde.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Daily questions and the late-record window | Low-friction logging is its own feature (draft on hold: `../daruma-janela-registro/spec.md`) |
| SRBAI questionnaire at Consolidado | Later step of F9; Consolidado is reached by points here |
| Agenda with planned durations | The capacity root of excess (F14), its own feature |
| Saúde redesign | Its own topic; here it is only hidden |
| Suggesting the old context when a habit returns (F15) | Next step, once maturity exists |
| Feedback "+1 maturidade" after each record | Belongs to U1 (answer every record with its effect) |
| Habits beyond Sono, Treino, Leitura | Habits are coded; a catalogue is another feature |
| Reward for opening the app daily, combos, bets | Exploratory, later |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| What counts as a repetition | The day counts for the habit's weekly goal today without a folga: a good night (Sono), a day with a session (Treino), a day with at least one page (Leitura) | Reuses the rules the weeks already judge by | user delegated |
| "Em dia" | The fact was first recorded before the end of the game day after the fact's day (game day rolls over at 04:00) | F17: "Até o fim do dia seguinte" | y |
| Correcting a record | A correction (same key resent) keeps the on-time status of the first recording; a removed fact stops counting | A correction must not turn an on-time record late, nor a late one on time | user delegated |
| Reference per week | Sono 7, Treino 4, Leitura 7, in `Rules` | F18 (Lucas 2026-12-11) | y |
| Scoring | Each repetition done and logged on time +1, no cap; at the week's close each missed reference opportunity -1; the result never goes below 0 | F13 revision | y |
| Folga | A folga spent on a day of the week covers one missed opportunity of that habit (no -1) and adds no point | F11 | y |
| Stages | Novo 0-9, Em formação 10-29, Estável 30-65, Consolidado 66+, in `Rules` | F10; calibrated later | y |
| Consolidado without SRBAI | Reached by points alone in this feature | SRBAI is out of scope | user delegated |
| The focus when maturity falls | A focus that drops below Estável keeps the foci added after it | Taking back an unlock punishes twice; the score already fell | user delegated |
| Leaving the focus | The player can remove a focus at any time; a habit that reaches Consolidado leaves the focus by itself | F10: Consolidado leaves the focus | user delegated |
| No focus chosen | The Início invites the player to choose one; nothing is chosen for them | The choice is the commitment | user delegated |
| History | Maturity is computed from every fact, the past included; a late fact gives no point | F3: late records never rewarded; the floor at 0 keeps long absences from piling up | y |
| What the focus changes for other habits | Nothing but the highlight: they keep targets, logging and maturity | F19 "Só destaque" | y |
| Where maturity shows | In Início's Hábitos panel, beside the focus; Semana unchanged | Início already lists the habits; Semana has no habit list of its own | user delegated |
| Saúde | Hidden from Início, the week summary and Claude's answers; still computed, not shown | F16 "Esconder" | y |

**Open questions:** none - the rows marked `user delegated` are defaults Lucas reviews after the run.

---

## User Stories

### P1: Maturity per habit ⭐ MVP

**User Story**: As a player, I want each habit to show how mature it is so that I see consistency grow from
repetitions logged on time.

**Why P1**: The habit mechanism the app lacks (F2, F7).

**Acceptance Criteria**:

1. HAB-01: The system SHALL give each habit a maturity score recomputed from the facts and the rules in force, starting at 0.
2. HAB-02: WHEN a repetition of a habit is recorded on time THEN the system SHALL add 1 to that habit's score.
3. HAB-03: IF a repetition was first recorded after the end of the game day after its day THEN the system SHALL add nothing to the score for it.
4. HAB-04: WHEN a week closes THEN the system SHALL subtract from each habit's score the reference per week minus the repetitions done on time minus the folgas spent on that habit that week, when that difference is positive.
5. HAB-05: IF a week's subtraction would take a score below 0 THEN the system SHALL set the score to 0.
6. HAB-06: The system SHALL name the stage of a score as Novo (0-9), Em formação (10-29), Estável (30-65) or Consolidado (66 or more).
7. HAB-07: WHEN a recorded fact is corrected under the same key THEN the system SHALL judge it on time by its first recording.
8. HAB-08: WHEN the player opens Início THEN the system SHALL show each habit's stage and its points to the next stage.
9. HAB-09: WHEN Claude reads the character THEN the system SHALL answer each habit's stage and score.

**Independent Test**: Log three on-time sessions and one late session in a week with no folga, close the week:
Treino scores 3 - (4 - 3) = 2 and shows Novo, 8 points to Em formação.

---

### P1: Focus habit ⭐ MVP

**User Story**: As a player, I want to pick one habit to focus on so that I stop trying to form every habit at once.

**Why P1**: The core pain is the boom-bust cycle of "muitos hábitos, muita exigência" (F6).

**Acceptance Criteria**:

1. HAB-10: WHEN the player chooses a focus habit and every current focus is Estável or above THEN the system SHALL add it to the foci.
2. HAB-11: IF the player chooses a focus habit while a current focus is below Estável THEN the system SHALL refuse with "Seu foco atual ainda não está Estável."
3. HAB-12: IF the player chooses a habit that is already a focus THEN the system SHALL keep the foci unchanged.
4. HAB-13: WHEN the player removes a focus THEN the system SHALL drop it from the foci.
5. HAB-14: WHEN a focus habit reaches Consolidado THEN the system SHALL drop it from the foci.
6. HAB-15: WHILE the player has a focus the Início SHALL show each focus habit with its stage and its points to the next stage.
7. HAB-16: WHILE the player has no focus the Início SHALL invite the player to choose one.
8. HAB-17: The system SHALL keep targets, logging and maturity of habits that are not a focus unchanged.
9. HAB-18: WHEN Claude is asked to set or remove a focus THEN the system SHALL apply HAB-10 to HAB-13 and answer the resulting foci.

**Independent Test**: With no focus, choose Treino; try Leitura and see the refusal; remove Treino and choose Leitura.

---

### P1: Saúde hidden

**User Story**: As a player, I want no Saúde number while it is being redesigned so that a wrong value does not
judge me.

**Why P1**: Today it shows 3 because of the bug that opened this feature.

**Acceptance Criteria**:

1. HAB-19: The Início SHALL show no Saúde meter.
2. HAB-20: The week summary SHALL show no Saúde change.
3. HAB-21: Claude's answers SHALL contain no Saúde value or change.

**Independent Test**: Open Início and a closed week, ask Claude for the character: no "Saúde".

---

## Edge Cases

- HAB-22: WHEN the current week is still open THEN the system SHALL count its on-time repetitions and apply no subtraction for it.
- HAB-23: IF a habit has no fact at all THEN the system SHALL show it as Novo with score 0.
- HAB-24: IF the rules change a reference or a stage bound THEN the system SHALL recompute every score under the new rules.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| HAB-01 | P1: Maturity per habit | Design | Pending |
| HAB-02 | P1: Maturity per habit | Design | Pending |
| HAB-03 | P1: Maturity per habit | Design | Pending |
| HAB-04 | P1: Maturity per habit | Design | Pending |
| HAB-05 | P1: Maturity per habit | Design | Pending |
| HAB-06 | P1: Maturity per habit | Design | Pending |
| HAB-07 | P1: Maturity per habit | Design | Pending |
| HAB-08 | P1: Maturity per habit | Design | Pending |
| HAB-09 | P1: Maturity per habit | Design | Pending |
| HAB-10 | P1: Focus habit | Design | Pending |
| HAB-11 | P1: Focus habit | Design | Pending |
| HAB-12 | P1: Focus habit | Design | Pending |
| HAB-13 | P1: Focus habit | Design | Pending |
| HAB-14 | P1: Focus habit | Design | Pending |
| HAB-15 | P1: Focus habit | Design | Pending |
| HAB-16 | P1: Focus habit | Design | Pending |
| HAB-17 | P1: Focus habit | Design | Pending |
| HAB-18 | P1: Focus habit | Design | Pending |
| HAB-19 | P1: Saúde hidden | Design | Pending |
| HAB-20 | P1: Saúde hidden | Design | Pending |
| HAB-21 | P1: Saúde hidden | Design | Pending |
| HAB-22 | Edge cases | Design | Pending |
| HAB-23 | Edge cases | Design | Pending |
| HAB-24 | Edge cases | Design | Pending |

**Coverage:** 24 total, 0 mapped to tasks.

## Sources

- `../daruma-formacao-habitos/context.md` - decisions F1-F19 and the evidence behind them.
- `../daruma-janela-registro/spec.md` - draft on hold; the late-record window is not part of this feature.

## Success Criteria

- [ ] Lucas's Início shows his focus habit's stage instead of Saúde 3.
- [ ] Logging the 2025 books changed no habit's maturity.
