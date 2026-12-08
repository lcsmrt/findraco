# Daruma Força and Progression Specification

**Approved**: 2026-12-08 - user: "Pode seguir ate o fim"

## Problem Statement

The Ficha shows estimated 1RMs as records ("Panturrilha em pé 84 kg" from 60 kg × 12), numbers Lucas never lifted, and Força rests on the same estimate (Epley on 1–12 reps), which the evidence supports only for compound lifts at about 10 reps or fewer. The register screen prefills the last session as it was, so it never says what to do next. A council (pré-mortem, exercise science, game design, UX, coach; 2026-12-08) agreed both ideas make sense: Força anchored on real adults, and a suggestion built on double progression that the character's state can only hold back.

## Goals

- [ ] No screen or tool shows an estimated 1RM in kilograms.
- [ ] Força compares Lucas with adult strength standards and moves with each valid set of a ruler lift.
- [ ] The register screen proposes the next load from the last session, with the reason in one line.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Pain / technique questions in the register | Lucas, 2026-12-08: "Deixa essas perguntas de fora por enquanto" |
| Hiding the Força tier during a learning period | Lucas: "Aparece já"; rules hold for anyone who starts using the app |
| Grip strength (dynamometer) as a ruler | Needs a device; standards by bodyweight chosen |
| Weekly volume per muscle | Discussed, not chosen for this feature |
| Suggestions that raise more than one step, or that come from Estresse | State only holds back (council consensus) |
| Readiness as a trigger to lower load | Only "keep"; promoting state to a trigger needs weeks of data |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |
| How a set of N reps is compared with 1RM standards | Internally, load × (1 + reps/30) on sets of 1–10 reps of the ruler lifts; shown only as a ratio and tier, labelled as estimated, never as kg | Standards are 1RM-based; the conversion is accurate up to ~10 reps (Reynolds 2006, LeSuer 1997) | y - user: "1 ok desde que explique que é estimado" |
| Ruler lifts | The four free-barbell lifts already in U16 (agachamento livre, supino reto com barra, levantamento terra, desenvolvimento com barra) plus remada curvada com barra and barra fixa (load = bodyweight + added weight), against Strength Level standards | Back had no ruler; machines differ between gyms. Pull-up norms are crowd-sourced like the other Strength Level tables | y - user: "Pode ser, ai vamos vendo o restante aos poucos" |
| Personal record of an exercise | The heaviest total load, ties broken by more reps, shown "60 kg × 12"; per machine for machines and cables | What was really lifted (Hevy's set records) || y - user: "resto ok" |
| Treino progression chart | Heaviest total load per session, per machine and side | Replaces the e1RM line || y - user: "resto ok" |
| Top of the rep range | The routine's target reps for that exercise; an exercise outside the routine gets no suggestion | Routines already store target reps || y - user: "resto ok" |
| Smallest step | +2.5 kg on barbell, machine and cable; +1 kg per dumbbell | Lucas's ficha: "o menor degrau da máquina, ou +1 a 2 kg no halter" || y - user: "resto ok" |
| Holding back | Energia < 40, Fadiga ≥ 70 or Privado de sono keeps the load | The low bands already used by rendimento (U14) || y - user: "resto ok" |
| Detraining (U15) | Kept, applied to the ratio | Unchanged rule, new input | y - unchanged |
| Suggestion over MCP | Out of scope; only the register screen | Smallest slice || y - user: "resto ok" |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Força from real adults ⭐ MVP

**User Story**: As Lucas, I want Força to compare me with adult standards using only what I lifted so that the number means something.

**Why P1**: The current number is the pain that started this feature.

**Acceptance Criteria**:

1. The system SHALL rank Força only from sets of 1 to 10 reps of the ruler lifts.
2. The system SHALL compare each such set's load × (1 + reps / 30) divided by bodyweight with the strength-standard tiers of the player's sex and age (U16).
3. The Ficha SHALL show, per ruler lift, its tier, its estimated ratio to bodyweight with the set it came from ("×0,54 do peso, estimado de 25 kg × 10"), and SHALL never show a 1RM in kilograms.
4. WHEN a ruler set raises a lift's ratio THEN the system SHALL move that lift's progress bar toward the next tier.
5. IF a ruler lift has sets only above 10 reps THEN the Ficha SHALL show that lift without tier and "Faça uma série de até 10 repetições para medir".

**Independent Test**: Profile 62 kg, male, 28; supino 25 kg × 10 → ratio shown ×0,54 with its tier and "25 kg × 10"; no kg figure other than the set.

### P1: Records are sets that happened ⭐ MVP

**User Story**: As Lucas, I want records to show the best set I did so that I recognise them.

**Acceptance Criteria**:

1. The Ficha SHALL show each exercise's record as its heaviest total load with its reps ("60 kg × 12"), ties broken by more reps, per machine for machine and cable exercises.
2. The Treino progression SHALL show the heaviest total load per session per exercise, machine and side.
3. The system SHALL never return an estimated 1RM in any response or MCP narration.

**Independent Test**: The 30/11 session shows "Panturrilha em pé 60 kg × 12" and "· unilateral 40 kg × 8"; no 84 kg anywhere.

### P1: Next load suggestion ⭐ MVP

**User Story**: As Lucas, I want the register screen to propose my next load so that I progress without doing the math in the gym.

**Acceptance Criteria**:

1. WHEN every set at the last session's heaviest load reached the routine's target reps THEN the register screen SHALL prefill that load plus one step (barbell, machine, cable +2.5 kg; dumbbell +1 kg) with the line "Bateu {sets}×{reps} com {load} kg: sobe para {new} kg".
2. WHEN a set at that load fell short of the target reps THEN the register screen SHALL prefill the same load with the line "Mantém {load} kg e busca {reps} repetições".
3. WHILE Energia is below 40, Fadiga is 70 or more, or Privado de sono is active, the register screen SHALL prefill the same load as AC2 instead of AC1, with the line "Mantém {load} kg hoje: {reason}".
4. IF the exercise is not in the session's routine or has no previous session THEN the register screen SHALL prefill as today, with no suggestion line.
5. The suggestion SHALL be an editable prefill; nothing is recorded until Lucas confirms the sets.
6. WHEN the prefill comes from another machine (chain or hint) THEN the register screen SHALL show no suggestion line.

**Independent Test**: Puxada 30 kg 3×10 with target 10 and Energia 80 → prefill 32,5 kg with "Bateu 3×10 com 30 kg: sobe para 32,5 kg"; with Energia 30 → 30 kg with "Mantém 30 kg hoje: Energia baixa".

---

## Edge Cases

- IF bodyweight, birth date or sex is missing THEN the Ficha SHALL show the ruler sets without tier and "Complete o perfil (peso, nascimento, sexo)".
- IF the last session had several loads for an exercise THEN the system SHALL judge only the sets at the heaviest load.
- WHEN a unilateral set is judged THEN the system SHALL compare its reps per side with the target.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| --- | --- | --- | --- |
| FPR-01 | P1: Força from real adults | Design | Pending |
| FPR-02 | P1: Records are sets that happened | Design | Pending |
| FPR-03 | P1: Next load suggestion | Design | Pending |

**Coverage:** 3 total, 0 mapped to tasks.

## Sources

- Council 2026-12-08 (this conversation) - both ideas make sense; double progression; state only holds back.
- `.specs/features/daruma-habitos/spec.md` U14, U15, U16, U25 - rules this feature changes.
- `~/dev/raifu/treino.md` - double progression and step sizes.

## Success Criteria

- [ ] No kg figure on the Ficha that Lucas did not lift.
- [ ] In the gym, the next load is on screen with its reason, with no typing.
