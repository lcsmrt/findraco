# Daruma Níveis Specification

**Approved**: 2026-12-09 - user: "Deixa isso para depois e segue com as specs da U3, que aí você vai executando enquanto eu durmo."

## Problem Statement

The Ficha shows a tier word and a bar, and Lucas "sequer sei quais níveis existem". The bar is the progress
to the next tier but reads as the level. Each attribute has its own ladder: "Excelente" is the 5th step of
Vigor and the 4th of Resistência, and Força's "Iniciante" and "Novato" are synonyms ranked apart (review
2026-12-09, DATA-2, DATA-10). Nothing says where he stands among real people, why, how far the ladder goes or
what to do to climb. An empty attribute says "Sem nível ainda" twice and not how to earn one (DATA-22, UX-16).
The small charts exaggerate change and draw solid blocks (DATA-3, VIS-8). Roadmap item U3.

## Goals

- [ ] Every attribute speaks one ladder of 8 named tiers with 4 divisions each (32 steps), the same on every
      screen and in Claude's narration.
- [ ] One compact line per attribute on the Ficha; a tap opens the whole ladder with where he is, why, and the
      concrete next step.
- [ ] An attribute without a level says exactly what earns the first one.
- [ ] The Ficha charts draw the position on the ladder on a fixed scale.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Achievements and badges (Peak-style, some secret) | Lucas, 2026-12-09: "Esquece conquistas" - its own topic later |
| New attributes (equilíbrio, coordenação, resistência muscular) | Lucas: "esquece novos atributos" |
| Refining the formulas (bodyweight scaling, other populations, Vigor's own ruler) | Lucas: "decidir somente o formato dos níveis agora e futuramente aprimorar esses cálculos"; levels are recomputed from raw facts, so a later formula is a rules version |
| A "why" for Saúde, Energia, night score and habit meters (U4) | Lucas: "Deixa isso para depois"; one theme per feature |
| A highest-level-reached record | Lucas chose "O nível tem que poder cair"; no peak was asked for |
| Level-up notices or feedback after a record (U1) | Separate theme |
| Renaming the tiers to themed names | Lucas: "mais simples... futuramente a gente pode renomear" |
| Semana, Início and Treino screens | They show no attribute level today |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |
| Tier names | Iniciante, Praticante, Intermediário, Experiente, Avançado, Mestre, Grão-mestre, Lenda | Lucas's ladder | y - user: "Pode ser a primeira sugestão mesmo, com praticante experiente" |
| Divisions | Four per tier, IV (lowest) to I, Roman numerals; 32 steps | Lucas: "divisões em algarismos romanos"; "cerca de 30 para mim faz sentido" | y |
| One family for every attribute | Força, Resistência, Vigor and Sabedoria share the ladder | "Vamos começar com uma família só" | y |
| The level can fall | Recomputed on every read from the facts; nothing stored | "O nível tem que poder cair" | y |
| Compact line plus detail on tap | One line per attribute; tapping it opens the ladder and the why | "tem que ser compacto e com possibilidade da pessoa clicar para ver detalhes" | y |
| Names anchored in reality | Each attribute yields a position 0-100 (an estimated percentile); tier starts at 0, 20, 50, 65, 80, 95, 99, 99.5 - so Intermediário starts at the median, Avançado at the top 20 %, Mestre at the top 5 %, Lenda at the top 0.5 % | User chose "Ancorados na realidade" | y |
| Divisions inside a tier | Equal quarters of the tier's position range | Simplest split; formula refinement is out of scope | y - delegated ("futuramente aprimorar esses cálculos") |
| Força position | Each ruler lift's ratio interpolated piecewise-linearly between the Strength Level percentile points already in `Rules` (Beginner 5, Novice 20, Intermediate 50, Advanced 80, Elite 95; ratio 0 = 0); above Elite, extrapolated with a curve the design fixes in `Rules`; the attribute's position is the mean of the lifts' positions | Strength Level states the five tiers are the 5th/20th/50th/80th/95th percentiles; only the cut points live in the app | y - delegated |
| Resistência position | VO2max interpolated between the Cooper percentile points already in `Rules` (40, 60, 80, 95) per sex and age band, with the floor and the top extrapolation fixed in the design | Same principle, other source | y - delegated |
| Vigor position | The Vigor score itself (0-100) | Vigor has no population ruler yet; its own ruler is a later formula | y - delegated |
| Sabedoria by volume | Pages read in the last 365 days, against page cut points the design fixes in `Rules` (starting near 250 pages a year for Praticante) | User chose "Entra por volume"; a rolling year lets it fall like the others | y - user: "Entra por volume" (window and cut points delegated) |
| Empty attributes say how to earn the first level | Included | User chose "Como ganhar o 1º nível" | y |
| Honest charts | Included: the chart draws the monthly position on a fixed 0-100 scale | User chose "Gráficos honestos" | y |
| Run without stops | Design, Tasks, Execute and the Verifier run unattended; the result is reviewed in the morning; PR, then merge and deploy once CI passes | "segue com as specs da U3, que aí você vai executando enquanto eu durmo"; "pode fazer o merge e o deploy sem problema" | y |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: One ladder, read at a glance ⭐ MVP

**User Story**: As Lucas, I want every attribute on one named ladder with divisions so that I know which levels exist and where I am.

**Why P1**: "eu como usuário sequer sei quais níveis existem".

**Acceptance Criteria**:

1. The system SHALL rank Força, Resistência, Vigor and Sabedoria on the ladder Iniciante, Praticante, Intermediário, Experiente, Avançado, Mestre, Grão-mestre, Lenda, each split into divisions IV, III, II and I, IV the lowest.
2. The system SHALL map a position of 0-100 to a tier by the tier starts 0, 20, 50, 65, 80, 95, 99 and 99.5 (Iniciante to Lenda), and to a division by equal quarters of the tier's range.
3. WHEN an attribute has a level THEN the Ficha SHALL show one line with the attribute, its tier and division (for example "Força · Intermediário II") and the next step's name ("próximo: Intermediário I").
4. WHILE an attribute is at Lenda I the Ficha SHALL show "topo da escada" instead of a next step.
5. The Ficha SHALL never show a percentage next to the level as if it were the level.
6. The system SHALL compute each level from the stored facts on every read, so a level falls when its measure falls.
7. WHEN Claude reads the Ficha (`ver_ficha`) THEN the narration SHALL name each attribute's tier and division with the same names.

**Independent Test**: With a seeded player, the Ficha shows four lines like "Força · Intermediário II · próximo: Intermediário I".

---

### P1: The ladder and the why, on tap ⭐ MVP

**User Story**: As Lucas, I want to tap a level and see the whole ladder, why I am there and how to climb so that the number means something.

**Why P1**: "quero saber onde estou, por que, até onde posso chegar, e como posso chegar lá".

**Acceptance Criteria**:

1. WHEN Lucas taps an attribute's line THEN the Ficha SHALL show all 8 tiers in order with his tier and division marked.
2. WHEN the detail is open THEN the Ficha SHALL say what the position means for that attribute: for Força and Resistência "acima de ~N% de quem treina" / "acima de ~N% das pessoas do seu sexo e idade", for Vigor and Sabedoria the measure behind it.
3. WHEN the Força detail is open THEN the Ficha SHALL list each ruler lift with its own tier and division, its ratio and the set it came from ("×1,21 do peso, estimado de 80 kg × 5").
4. WHEN the Força detail is open THEN the Ficha SHALL say, for each lift below Lenda I, the load at the source set's reps that reaches that lift's next division, rounded up to 2.5 kg ("85 kg × 5 → Intermediário I").
5. WHEN the Resistência detail is open THEN the Ficha SHALL show the VO2max, its source and date, and the VO2max that reaches the next division.
6. WHEN the Vigor detail is open THEN the Ficha SHALL show the score, the nights it counts and the score that reaches the next division.
7. WHEN the Sabedoria detail is open THEN the Ficha SHALL show the pages read in the last 365 days, the books finished and the pages that reach the next division.
8. WHEN Lucas taps an open line again THEN the Ficha SHALL close its detail.

**Independent Test**: Tapping Força shows the 8 tiers with "Intermediário II" marked, the six lifts and the load each needs.

---

### P2: How to earn the first level

**User Story**: As a new player, I want an empty attribute to say what earns its first level so that I know what to do.

**Why P2**: DATA-22, UX-16; chosen by Lucas.

**Acceptance Criteria**:

1. IF Vigor has fewer than 7 nights in 90 days THEN the Ficha SHALL show one line "Registre 7 noites para ganhar o primeiro nível (N/7)".
2. IF the profile lacks bodyweight, birth date or sex THEN Força and Resistência SHALL each show one line "Complete o perfil (peso, nascimento, sexo)" linking to the profile.
3. IF Força has no ruler set of up to 10 reps THEN the Ficha SHALL show one line naming the six ruler lifts and "até 10 repetições".
4. IF Resistência has no VO2max THEN the Ficha SHALL show one line "Registre um VO2max no Perfil" linking to the profile.
5. IF Sabedoria has no page in the last 365 days THEN the Ficha SHALL show Iniciante IV with "Cada página lida conta".
6. The Ficha SHALL show "Sem nível ainda" at most once per attribute.
7. IF the profile lacks only the bodyweight THEN Resistência SHALL keep its level from sex, birth date and VO2max (VO2max is already per kilogram); AC 2 applies to Resistência for a missing sex or birth date.

**Independent Test**: A new player's Ficha shows one actionable line per attribute.

---

### P2: Honest charts

**User Story**: As Lucas, I want the Ficha charts to draw my position on the ladder on a fixed scale so that a small change looks small.

**Why P2**: DATA-3, VIS-8; chosen by Lucas.

**Acceptance Criteria**:

1. The Ficha chart SHALL draw each month's position on a fixed 0-100 scale with the tier starts as the reference.
2. IF the series has fewer than 3 months with a value THEN the Ficha SHALL show the months as text ("nov Praticante II → dez Intermediário IV") and draw no chart.
3. WHEN every month in the series has the same division THEN the Ficha SHALL say "estável" instead of drawing a chart.
4. The chart SHALL keep one column width per month, whatever the number of months.

**Independent Test**: A series 68,4 → 70 → 71,8 draws three columns of near height, not an empty and a full bar.

---

## Edge Cases

- IF a lift's ratio is above the last extrapolated point THEN the system SHALL cap its position at 100 (Lenda I).
- IF a value sits exactly on a tier start THEN the system SHALL place it in that tier's division IV.
- WHEN detraining lowers Força or Resistência below a division start THEN the Ficha SHALL show the lower division.
- IF Força has some lifts with a level and some needing a short set THEN the attribute's level SHALL be the mean over the lifts with a level, and the others SHALL show their "até 10 repetições" line in the detail.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| --- | --- | --- | --- |
| NIV-01 | P1: One ladder (AC 1-2, 6) | Design | Pending |
| NIV-02 | P1: One ladder (AC 3-5) | Design | Pending |
| NIV-03 | P1: One ladder (AC 7) | Design | Pending |
| NIV-04 | P1: The ladder and the why (AC 1-2, 8) | Design | Pending |
| NIV-05 | P1: The ladder and the why (AC 3-4) | Design | Pending |
| NIV-06 | P1: The ladder and the why (AC 5-7) | Design | Pending |
| NIV-07 | P2: First level | Design | Pending |
| NIV-08 | P2: Honest charts | Design | Pending |
| NIV-09 | P2: First level (AC 7) | Design | Pending |

**Coverage:** 9 total, 0 mapped to tasks.

---

## Sources

- `.specs/daruma/ROADMAP.md` U3 - decisions of 2026-12-09.
- `.specs/daruma/ui-review/data.md` DATA-2, 3, 9, 10, 22; `visual.md` VIS-8; `ux.md` UX-16.
- strengthlevel.com FAQ (read 2026-12-09): "Beginner, Novice, Intermediate, Advanced and Elite correspond to the 5th, 20th, 50th, 80th and 95th percentiles."
- Cooper Institute VO2max table as already in `Rules` (40th, 60th, 80th, 95th).

---

## Success Criteria

- [ ] Lucas can say, from the Ficha alone, which levels exist, his level in each attribute and what to lift, run, sleep or read to reach the next division.
- [ ] No two screens or tools name the same step differently.
