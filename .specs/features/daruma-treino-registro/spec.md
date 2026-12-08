# Daruma treino-registro Specification

**Approved**: 2026-12-08 - user: "Ta beleza por mim."

## Problem Statement

Lucas trains in more than one gym, and the same exercise on different machines takes different loads, even inside one gym. Today the Daruma cannot hold what he actually does: the coded catalog lacks exercises he does (desenvolvimento na máquina, rosca martelo, abdominal infra), a set cannot be marked unilateral, and a workout can only be recorded through Claude, typing every load again. The machine-to-machine "de-para" lives in a hand-kept table in his notes (raifu `treino.md`), which the Daruma cannot use.

## Goals

- [ ] Every exercise in Lucas's current ficha and load log (raifu `treino.md`) can be recorded with its own catalog entry, none approximated.
- [ ] Recording a routine he has done before on the same machines takes only the changes: every load and rep comes prefilled from his last session on that machine.
- [ ] Training on a machine he never used, for an exercise he did elsewhere, starts from a converted load whenever a chain of equivalences reaches that machine.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Load suggestions and insights ("sobe a carga", "aumenta as reps hoje") from history | D1: deferred by Lucas to a later feature. |
| Creating exercises in the app | H42: the catalog stays coded; this feature only adds entries. |
| Cardio and warm-up (esteira, bicicleta) | Not strength sets; nothing in Daruma scores them. |
| Creating or editing routines and the week plan in the app | Routines and plans stay with Claude (`definir_rotina`, `planejar_semana`); a separate feature. |
| Creating equivalences from Claude (MCP) | D9: the equivalence is proposed and confirmed in the app at registration. Claude can record sets on a named machine. |
| Removing a machine or an equivalence | Not asked; a wrong equivalence is corrected by saving a new one for the same pair (TRR-05 AC6), a wrong name by renaming (TRR-02 AC7). |
| A note per exercise (regulagem, "academia cheia") | D14: Lucas chose "Não por agora"; notes stay in the raifu report. |
| Equivalence between different exercises (supino barra ↔ máquina) | D15: a swap pulls the new exercise's own history; no conversion across exercises. |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |
| Catalog additions (D10) | Desenvolvimento na máquina, Supino na máquina, Rosca martelo, Rosca direta com halteres, Abdominal infra (elevação de pernas), Abdominal na máquina, Abdominal nas argolas, Panturrilha sentada | His ficha and load log; Lucas: "Pode colocar no catálogo uai, seloco, essencial!!" | y |
| Unilateral set (D11) | A set has a unilateral mark; its load and reps are per side; its progression is a separate line from the bilateral one of the same exercise and machine | Lucas: "tem que ter como marcar unilateral"; per-side loads are not comparable to bilateral ones | y |
| Many gyms (D12) | The equivalence question compares with the most recent session of that exercise on any other machine; equivalences chain; each new machine is asked once | Answer to "E se a pessoa vai em 5 academias?"; Lucas: "Ta, faz as specs ai" | y |
| What a machine is | A gym's named place to do one exercise, with its base weight (the empty bar or machine); names unique per gym and exercise, case-insensitive | Claude picks a machine by name | y |
| Load convention | A dumbbell load is per dumbbell; a barbell or machine load is the plates or pins added, the base weight added by the system | Council (ciência): "por lado" was ambiguous between unilateral and each side of the bar | y |
| Training at home | Home is a gym like any other (e.g. "Casa") | The week plan has abdominal nas argolas at home | y |
| How the equivalence is computed | Each side's working load is the total kg (base + added) done in the most sets of that session (the heavier on a tie), shown with its reps; the ratio converts any load; the user can edit both numbers before saving; A and B are stored, not only the ratio | Council (all five lenses): the heaviest set was a test (27,5 kg extensora vs 20 kg working) and ignores reps | y |
| Conversion rounding | The added load (the converted total kg less the target machine's base weight, never below 0) is rounded down to a multiple of 2.5 kg | Council (ciência): stacks step by 2.5–5 kg, and an error upward is the one that hurts | y |
| Which equipment gets an equivalence | Only machine and cable exercises; dumbbell, free barbell and bodyweight loads carry over as they are | Council: the ratio is 1 there, and the question is noise | y |
| Defaults on the register screen | The gym of the last workout; per exercise, the machine last used in that gym | Council (UX): one decision less per exercise | y |
| Chain choice | When several equivalence chains reach the machine, the shortest one wins; on a tie, the one whose source machine was used most recently | Fewer links, less compounding error | y |
| First workout ever / no gym | The screen can create a gym by name inline; with no history every load starts empty and is typed once (the "first time" a new player informs, D-earlier) | Lucas: "se for uma pessoa que está começando… tiver como ela informar para a primeira vez, faz sentido também" | y |
| Where "Registrar treino" is reached | From Treino (always) and from Início's planned-workout row on a planned day | The two places a workout already shows | y |
| Effort and duration | Kept as today (minutes 1–600, effort 0–10), asked on the same screen | sRPE × minutes feeds Fadiga today (H54) | y |
| Claude recording | `registrar_treino` takes an optional machine name per set and the unilateral mark; without a machine name, the machine last used in that gym for that exercise is used | Claude keeps recording (D5); council: refusing breaks the path that works today | y |
| Prefill vs what was done | A prefilled set enters the workout only when checked (✓) | D13: Lucas chose "Toque ✓ por série (Recomendado)" | y |
| Swapping an exercise | "Trocar exercício" replaces it for that workout only | D15: Lucas chose "Trocar com um toque (Recomendado)" | y |
| Draft | What is typed on the register screen is kept on the device until saved or discarded | Council: the PWA can reload mid-workout | y |

Clarified 2026-12-08 after verification: the added load is rounded (not the converted total), and a link from Início wins over a stored draft for routine and day (a draft for another routine or day is discarded; a matching one keeps its typed sets).

**Open questions:** none blocking - the rows marked `n` are defaults for Lucas to correct.

---

## User Stories

### P1: His exercises are in the catalog ⭐ MVP

**User Story**: As Lucas, I want every exercise I do in the catalog so that I can record my workouts without approximating.

**Why P1**: Without it he cannot record what he does (D4).

**Acceptance Criteria**:

1. The system SHALL offer in its catalog, each with its muscle group and equipment: Desenvolvimento na máquina (ombros, máquina), Supino na máquina (peito, máquina), Rosca martelo (bíceps, halter), Rosca direta com halteres (bíceps, halter), Abdominal infra (abdômen, peso corporal), Abdominal na máquina (abdômen, máquina), Abdominal nas argolas (abdômen, peso corporal), Panturrilha sentada (panturrilhas, máquina).
2. The system SHALL keep the four ruler lifts of Força unchanged, none of the new exercises being a ruler lift.
3. WHEN `ver_catalogo` is called THEN the system SHALL list the new exercises with the existing ones.

**Independent Test**: `ver_catalogo` lists Rosca martelo under Bíceps; a workout with Rosca martelo 5 kg 3x10 is recorded and shows on Treino.

### P1: Machines inside a gym ⭐ MVP

**User Story**: As Lucas, I want each machine of a gym to be its own thing so that two machines of the same exercise never mix their loads.

**Why P1**: The de-para is per machine (D7), and the prefill reads a machine's history.

**Acceptance Criteria**:

1. The system SHALL hold, per gym, zero or more named machines per exercise, each with a base weight from 0 to 500 kg.
2. WHEN the feature is deployed THEN the system SHALL create one machine named after its exercise for each gym and exercise found in the gym base weights or in any version of a recorded set, with the stored base weight (0 when none), and SHALL attach every past set of that gym and exercise to it.
3. WHEN a set is recorded for an exercise in a gym with exactly one machine for it THEN the system SHALL attach the set to that machine.
4. WHEN a set is recorded through Claude with no machine named for an exercise in a gym with more than one machine for it THEN the system SHALL attach the set to the machine last used in that gym for that exercise.
5. WHEN a set is recorded for an exercise in a gym with no machine for it THEN the system SHALL create a machine named after the exercise with base weight 0 and attach the set to it.
6. The system SHALL compute each exercise's progression per machine, and SHALL keep the cross-gym progression of the four ruler lifts as today.
7. WHEN Lucas renames a machine THEN the system SHALL keep its sets, history and equivalences under the new name.
8. IF a machine name repeats another of the same gym and exercise, ignoring case THEN the system SHALL refuse it.
9. WHEN `cadastrar_academia` is called for an existing gym THEN the system SHALL create or update machines by name and SHALL NOT remove any machine.

**Independent Test**: Bernal gets a second flexora ("Mesa flexora"); sets on each show as two progression lines on Treino; renaming "Flexora" to "Cadeira flexora" keeps its line.

### P1: Unilateral sets ⭐ MVP

**User Story**: As Lucas, I want to mark a set as unilateral so that one-side sets do not distort my progression.

**Why P1**: Asked directly (D11); his calf log already has a unilateral set.

**Acceptance Criteria**:

1. WHEN a set is recorded with the unilateral mark THEN the system SHALL store its load and reps as per side.
2. The system SHALL show a unilateral set's progression as its own line, separate from the bilateral sets of the same exercise and machine.
3. The system SHALL leave unilateral sets out of Força's ruler.
4. The system SHALL show a unilateral set with "por lado" after its load wherever the set is shown.
5. The system SHALL read every set recorded before this feature as bilateral.
6. The system SHALL record a dumbbell exercise's load per dumbbell, and a barbell or machine exercise's load as the weight added to its base.

**Independent Test**: Panturrilha em pé 40 kg x8 unilateral and 60 kg 2x12 bilateral on one day give two progression lines.

### P1: Registrar treino in the app ⭐ MVP

**User Story**: As Lucas, I want to record a workout in the app, prefilled from my last time, so that I only type what changed.

**Why P1**: D5; the prefill (D2) is the point of the screen.

**Acceptance Criteria**:

1. WHEN Lucas uses "Registrar treino" on Treino THEN the system SHALL open the register screen with the day set to today and the gym of his last workout chosen.
2. WHILE a day has a planned routine WHEN Lucas uses "Registrar treino" on Início's planned-workout row THEN the system SHALL open the register screen with that routine and day chosen.
3. WHEN a routine and a gym are chosen THEN the system SHALL list the routine's exercises in their order, each with its sets.
4. WHEN an exercise is listed for a machine that has a past session THEN the system SHALL prefill each set with the load, reps and unilateral mark of the last session on that machine.
4a. WHEN an exercise is listed THEN the system SHALL choose the machine last used in that gym for that exercise.
4b. The system SHALL record a listed set only after Lucas checks it (✓); an unchecked set SHALL be left out of the workout.
4c. WHEN Lucas uses "Trocar exercício" on a listed exercise and picks another catalog exercise THEN the system SHALL replace it for this workout only, prefilled from the new exercise's own history, leaving the routine unchanged.
5. WHEN a machine or cable exercise is listed for a machine with no past session and an equivalence chain reaches it from a machine with history THEN the system SHALL prefill the added load converted through that chain, rounded down to a multiple of 2.5 kg, and the reps of that last session.
5a. WHEN a dumbbell, free-barbell or bodyweight exercise is listed for a machine with no past session THEN the system SHALL prefill the loads and reps of the exercise's most recent session on any machine.
6. IF an exercise is listed for a machine with no past session and no chain reaches it THEN the system SHALL leave the load empty and SHALL show "Última vez: <load> kg em <machine> (<gym>)" from the exercise's most recent session on any machine.
7. IF the exercise has never been recorded THEN the system SHALL leave load and reps empty, the reps showing the routine's target as a placeholder.
8. WHILE the chosen gym has more than one machine for an exercise the system SHALL let Lucas switch the machine, prefilling again from the one chosen.
9. WHEN Lucas uses "Outra máquina" on an exercise THEN the system SHALL let him name a new machine with its base weight and SHALL use it for that exercise.
10. WHEN Lucas uses "Adicionar exercício" THEN the system SHALL let him pick any catalog exercise and add it after the listed ones.
11. WHEN Lucas removes an exercise or a set from the list THEN the system SHALL leave it out of the recorded workout.
12. WHEN Lucas uses "Salvar treino" THEN the system SHALL record the workout with its day, gym, routine, minutes, effort and every listed set, and SHALL show Treino with the new session at the top.
13. IF minutes, effort or any set's load or reps is missing or out of bounds (minutes 1–600, effort 0–10, load 0–500 kg, reps 1–100) THEN the system SHALL keep the screen, mark each wrong field and record nothing.
14. IF saving fails THEN the system SHALL keep everything typed and show the error with "Tentar de novo".
15. WHEN "Salvar treino" is used twice for the same screen THEN the system SHALL record one workout.
17. WHILE the register screen has unsaved input the system SHALL keep it on the device, and SHALL restore it when the screen opens again, until it is saved or Lucas uses "Descartar".
16. WHEN Lucas uses "Nova academia" THEN the system SHALL create the gym by the name typed and choose it.

**Independent Test**: With the 01/12 Bulk Fit session recorded, Registrar treino → rotina B shows Bulk Fit chosen and Puxada frontal prefilled from 01/12; checking three sets, editing one and saving shows the session on Treino with those three sets only.

### P1: Equivalence proposed at registration ⭐ MVP

**User Story**: As Lucas, I want the app to offer the de-para the first time I use a machine so that the next new gym already starts from a sensible load.

**Why P1**: "Mais importante é ter o de-para entre maquinas" (D3), proposed at registration (D9).

**Acceptance Criteria**:

1. WHEN a workout is saved with a machine or cable exercise done on a machine for the first time and that exercise has a past session on another machine THEN the system SHALL propose, for each such exercise, "<A> kg x<repsA> em <machine> (<gym>) ≈ <B> kg x<repsB> aqui", A being the working load of the most recent session on any other machine and B the working load just recorded, the working load being the total load done in the most sets (the heavier on a tie) with its reps.
1a. The system SHALL NOT propose an equivalence for dumbbell, free-barbell or bodyweight exercises.
2. WHEN Lucas uses "Salvar" on a proposal THEN the system SHALL store the equivalence between the two machines with both numbers A and B shown.
3. WHEN Lucas edits either number before "Salvar" THEN the system SHALL store the edited numbers.
4. WHEN Lucas uses "Agora não" THEN the system SHALL store nothing and SHALL NOT propose that pair again for that workout.
5. The system SHALL convert a load from machine X to machine Y through the shortest chain of stored equivalences, multiplying by each link's ratio (B / A, or A / B in the other direction), the most recently used source machine breaking ties.
6. WHEN an equivalence is saved for a pair that already has one THEN the system SHALL replace it.
7. IF either number of a proposal is 0 or empty THEN the system SHALL refuse to save it and say both loads must be above 0.

**Independent Test**: Bernal's extensora last at 17,5 x10, 27,5 x8, 20 x10 and 20 x10 → working load 20 kg x10; after saving 15 kg 3x10 on Bulk Fit's extensora the proposal reads "20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui"; saved, a third gym linked to Bulk Fit prefills from Bernal through the chain.

### P2: Claude records on a machine and unilateral

**User Story**: As Lucas, I want Claude to record sets on the right machine and side so that both ways of recording hold the same data.

**Why P2**: Claude keeps recording (D5); the app is the main path.

**Acceptance Criteria**:

1. WHEN `registrar_treino` receives a set with a machine name THEN the system SHALL attach the set to that machine of the gym.
2. IF the machine name matches no machine of that gym for that exercise, ignoring case THEN the system SHALL refuse the workout naming the gym's machines for it.
3. WHEN `registrar_treino` receives a set marked unilateral THEN the system SHALL store it as in the unilateral story.
4. WHEN `ver_treino` is called THEN the system SHALL list each gym's machines with their base weight and the stored equivalences.

**Independent Test**: `registrar_treino` with "Mesa flexora" at Bernal records on that machine; without a name it goes to the flexora last used at Bernal.

---

## Edge Cases

- IF an equivalence chain would pass through a machine twice THEN the system SHALL ignore that path.
- WHEN a routine lists an exercise twice THEN the system SHALL list it twice, each prefilled from the same last session.
- IF the routine chosen has no exercises THEN the system SHALL show the empty list with "Adicionar exercício".
- WHEN a past session is corrected through Claude THEN the system SHALL prefill from the corrected version.

---

## Implicit-requirement dimensions

- Input validation & bounds: TRR-04 AC13, TRR-05 AC7.
- Failure / partial-failure: TRR-04 AC14 (nothing partial: one workout per save).
- Idempotency: TRR-04 AC15 (the existing idempotency key per screen).
- Auth boundaries: N/A because single player behind the existing login (H10).
- Concurrency / ordering: N/A because one player records one workout at a time; a correction already replaces the session.
- Data lifecycle: TRR-02 AC2 (migration of the existing base weights and sets), TRR-02 AC9 (machines never removed), TRR-03 AC5 (old sets bilateral), TRR-04 AC17 (draft until saved or discarded).
- Observability: N/A because the existing request logging covers the new routes.
- External-dependency failure: N/A because no external call.
- State-transition integrity: TRR-05 AC6 (an equivalence is replaced, never duplicated).

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| --- | --- | --- | --- |
| TRR-01 | P1: His exercises are in the catalog | Design | Pending |
| TRR-02 | P1: Machines inside a gym | Design | Pending |
| TRR-03 | P1: Unilateral sets | Design | Pending |
| TRR-04 | P1: Registrar treino in the app | Design | Pending |
| TRR-05 | P1: Equivalence proposed at registration | Design | Pending |
| TRR-06 | P2: Claude records on a machine and unilateral | Design | Pending |

**Coverage:** 6 total, 0 mapped to tasks, 6 unmapped ⚠️ (tasks come after approval)

---

## Sources

- `context.md` - decisions D1–D15 in Lucas's words and the council review of 2026-12-07.
- raifu `treino.md` - his ficha, machine table and load log (2026-11-30, 2026-12-01).
- `.specs/features/daruma-habitos/` - H10/H11 single player, H42 coded catalog, H47 Claude records, H54 sRPE × minutes.

---

## Success Criteria

- [ ] Lucas records the next Superiores in the app changing only the sets that differ from 01/12.
- [ ] The first Inferiores in a new gym starts from converted loads wherever an equivalence exists.
