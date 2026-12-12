# Daruma: correct workout loads Specification

**Approved**: 2026-12-12 - user: "Sim"

## Problem Statement

The Evolução and Força read wrong loads. Each set stores the bar or machine base of the day it was recorded, so
correcting a base leaves the past wrong: Lucas fixed the supino bar to 18 kg and 01/12 still reads 20 + 5 = 25 kg; the
agachamento of 08/12 reads 15 kg because its bar had no weight yet (12 kg). And "por lado" is chosen per set and starts
off, so a dumbbell exercise recorded without it reads as a two-arm load and splits from the per-side sets: Elevação
lateral 4 kg (01/12) and 4-5 kg por lado (12/12) are two lines that never show the increase.

## Goals

- [ ] Every set's total uses its machine's current base.
- [ ] A set starts "por lado" or not from its exercise's default.
- [ ] Lucas's past sets read what he lifted: supino 01/12 at 23 kg, agachamento 08/12 at 27 kg, elevação lateral 01/12 por lado.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Evolução comparing load with reps, the repeated name in Evolução and Recordes | Theme B, its own feature (Lucas: "O mais importante agora é o A") |
| One bar shared by several exercises in a gym | Today a bar is a machine bound to one exercise; sharing is a model change, not needed to fix the loads |
| Editing a past session's sets on a screen | Corrections of past sets go through Claude (remover and registrar) |
| A "por lado" default per machine | An articulated machine is per side while the exercise is not; the set toggle covers it for now |
| Keeping a history of base changes | A base edit is a correction of the same equipment; another bar is another machine |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| What a base edit changes | Every set recorded on that machine, past included, bars too | Lucas: "Se eu editar um peso base de uma máquina... tem que afetar todos os registros que estão vinculados àquela máquina... o mesmo tem que valer para a barra" | y |
| Where "por lado" comes from | Each exercise in the catalog has a default; the set starts with it and the player can still change it per set | Lucas: "o exercício tem que vir com valores padrão" | y |
| Which exercises default to "por lado" | Every dumbbell (halter) exercise; machine, cable, barbell and bodyweight default to both sides together | Lucas: "Caso 1, sim" | y |
| Past dumbbell sets recorded without "por lado" | Become "por lado" once, at migration | Lucas: "Caso 2, sim"; the only such set today is Elevação lateral 01/12 | y |
| Desenvolvimento na máquina 01/12 (5 and 10 kg, both together) | Corrected to "por lado" through Claude after the deploy (remove the 01/12 session and record it again), not by the migration | Lucas: "é unilateral, porque a máquina é articulada" - a property of that machine, not of the exercise; the exercise keeps the machine default (off) | y |
| A "por lado" default per machine (an articulated machine) | Not now; the set toggle covers it | Simple first; logged in Out of Scope | y |
| Panturrilha em pé 30/11 (40 kg por lado, then 60 kg together) | Stays as recorded | Lucas: "foi isso mesmo. Eu tentei unilateral e depois eu fiz junto" | y |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: A base edit corrects every set on that machine ⭐ MVP

**User Story**: As a player, I want a corrected bar or machine weight to apply to the sets already recorded, so that
my progression and Força read what I lifted.

**Acceptance Criteria**:

1. The system SHALL compute each set's total as its machine's current base plus the set's added load.
2. WHEN the player changes a machine's base THEN the system SHALL show the new total on every set recorded on that machine, in the sessions, the Evolução, the Recordes and the Força.
3. WHEN the player changes a machine's base THEN the system SHALL keep each set's added load, reps and sets unchanged.
4. WHEN the player changes one machine's base THEN the system SHALL leave the sets of every other machine unchanged.
5. WHEN a set is recorded THEN the system SHALL show its total from the machine's base at that moment.

**Independent Test**: Supino reto com barra at base 18 kg: the 01/12 session shows 23 kg × 8 and × 10 and the Evolução reads 23 kg → 23 kg; changing the base to 20 kg shows 25 kg on both days.

---

### P1: "Por lado" comes from the exercise ⭐ MVP

**User Story**: As a player, I want a dumbbell exercise to start "por lado", so that I do not have to remember to mark it.

**Acceptance Criteria**:

1. The system SHALL give every catalog exercise a "por lado" default: on for dumbbell exercises, off for the rest.
2. WHEN the player adds the first set row to an exercise in the register form THEN the system SHALL start its "por lado" at the exercise's default.
3. WHEN the player turns "por lado" on or off in a set row THEN the system SHALL record that set with the player's choice.
4. WHEN a workout is recorded through Claude without "unilateral" on a set THEN the system SHALL record that set with the exercise's default.
5. WHEN a workout is recorded through Claude with "unilateral" on a set THEN the system SHALL record the value sent.
6. The system SHALL show each exercise's "por lado" default in the catalog Claude reads (`ver_catalogo`).
7. WHEN the player adds a set row after another THEN the system SHALL start it with the "por lado" the previous row has at that moment (Lucas: "Pode manter a cópia").

**Independent Test**: A new set of Elevação lateral starts "por lado"; a new set of Puxada frontal starts without it; `registrar_treino` with Rosca alternada and no `unilateral` stores it "por lado".

---

### P1: Past dumbbell sets read per side ⭐ MVP

**User Story**: As a player, I want my old dumbbell sets to join the per-side line, so that the increase shows.

**Acceptance Criteria**:

1. WHEN the migration runs THEN the system SHALL mark "por lado" every stored set of a dumbbell exercise that was not.
2. WHEN the migration runs THEN the system SHALL leave every set of a non-dumbbell exercise as it was.
3. WHEN the migration has run THEN the system SHALL show Elevação lateral (Bulk Fit) as one line with 4 kg on 01/12 and 5 kg on 12/12.

**Independent Test**: After the migration, `ver_treino` lists one Elevação lateral progression, "por lado", with points 01/12 4 kg and 12/12 5 kg.

---

## Edge Cases

- IF a base change is outside 0-500 kg THEN the system SHALL refuse it as today (422) and change no set.
- IF a base other than 0 is set on a dumbbell or bodyweight machine THEN the system SHALL refuse it as today (422).
- WHEN a machine's base changes while a register form is open THEN the system SHALL total the new sets with the base at the moment they are recorded.

---

## Implicit-requirement dimensions

| Dimension | Requirement |
| --------- | ----------- |
| Input validation & bounds | Existing base bounds (Edge Cases) |
| Data lifecycle / expiry | SIDE-past migration is one-off; the stored base per set stops driving totals |
| State-transition integrity | BASE-03, BASE-04 |
| Auth boundaries & rate limits | A player changes only their own machines (existing scope; outside it 404) |
| remaining dimensions | N/A for this scope: no external call, no job, no new concurrency beyond a single row update |

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| BASE-01 | P1: A base edit corrects every set | Design | Pending |
| BASE-02 | P1: A base edit corrects every set | Design | Pending |
| BASE-03 | P1: A base edit corrects every set | Design | Pending |
| BASE-04 | P1: A base edit corrects every set | Design | Pending |
| BASE-05 | P1: A base edit corrects every set | Design | Pending |
| SIDE-01 | P1: "Por lado" comes from the exercise | Design | Pending |
| SIDE-02 | P1: "Por lado" comes from the exercise | Design | Pending |
| SIDE-03 | P1: "Por lado" comes from the exercise | Design | Pending |
| SIDE-04 | P1: "Por lado" comes from the exercise | Design | Pending |
| SIDE-05 | P1: "Por lado" comes from the exercise | Design | Pending |
| SIDE-06 | P1: "Por lado" comes from the exercise | Design | Pending |
| SIDE-07 | P1: "Por lado" comes from the exercise | Design | Pending |
| PAST-01 | P1: Past dumbbell sets read per side | Design | Pending |
| PAST-02 | P1: Past dumbbell sets read per side | Design | Pending |
| PAST-03 | P1: Past dumbbell sets read per side | Design | Pending |

**Coverage:** 15 total, 0 mapped to tasks.

---

## Sources

- `.specs/features/daruma-treino-registro/spec.md` - machines, base weight, "por lado".
- `.specs/features/daruma-forca-progressao/spec.md` - Evolução, Recordes and Força read the heaviest set.
- Production `ver_treino` and `ver_ficha` on 2026-12-12 - the wrong loads above.

---

## Success Criteria

- [ ] Lucas's Evolução reads Supino 23 kg → 23 kg and one Elevação lateral line 4 kg → 5 kg.
- [ ] A new dumbbell set needs no "por lado" tap.
