# Daruma Evolução Specification

**Approved**: 2026-12-18 - user: "Só faz"

## Problem Statement

The Treino page's progress panel draws the heaviest load per session, so a session of more reps at the same load, or a lighter day, reads as no progress or as a loss; the only records are one heaviest set per exercise in the Ficha, and the Ficha's Força names its lifts only while it is empty. Lucas cannot answer "estou ficando mais forte?" from the app. Research of Strong, Hevy and Fitbod and two councils (2026-12-14/16) led to the decisions below, tried in prototype v4.

## Goals

- [ ] Every exercise with a set of 1 to 10 reps shows its estimated strength per session, with the error margin of each estimate, on one page.
- [ ] The strength line drops when no session in the last 60 days supports it: it never shows a strength the last 60 days did not.
- [ ] A Recordes tab shows the heaviest load per rep count of each exercise, with no warm-up and no row another row beats.
- [ ] The Ficha names the six Força lifts at all times, and the page, the Ficha and Claude give the same numbers.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Telling a measured 1RM, "fui até o limite" per set, RIR | Lucas, 2026-12-16: "Depois" |
| Muscular endurance view (reps at a fixed %1RM) | Future, Lucas: "Talvez seja algo pro futuro" |
| Context on tap (energia, sono, esforço), bands for sick or travel periods | Future, listed 2026-12-15 |
| Highlighting a new record on the chart | Lucas: "nem precisa de destaque agora" |
| A Força for players who train only on machines | Lucas: "Ignorar por enquanto" |
| A load-dependent formula (arXiv 2603.17495) | Preprint; Epley kept |
| A warm-up rule for sessions already recorded | Lucas, 2026-12-18: "Sem regra nos antigos, só opção por série" |
| A 30-day window toggle | Prototype test only; 60 days chosen, Lucas: "60 dias então" |
| Changing the record celebrations (Achievements) | Lucas chose that they stay as they are (2026-12-18) |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |
| Estimate of a set | Epley: total × (1 + reps / 30); one rep is the load itself | Same formula as the Ficha's Força | y - user: "Se ta todo mundo usando 1rm estimado, deve fazer sentido" |
| Showing an estimated 1RM in kg | Shown, always labelled "força estimada" with its margin; reverses the Força-progressão goal "no screen shows an estimated 1RM in kilograms" (AD-039) | Lucas asked for a 1RM progress view with error margins | y - user: "Vamos ter então uma visão de progresso da 1RM, com um gráfico que mostra os pontos com as margens de erro" |
| Error margin | Between-person spread of reps at a %1RM fitted to Nuzzo et al. 2023: sd(r) = exp(3.129 − 2.761 / (1 + r/30)); band = [max(total, epley(total, max(1, r − sd))), epley(total, r + sd)]; one rep has no margin. Margin shown = half the band over the estimate (±5,6% at 3 reps, ±7,2% at 10, ±9,6% at 30) | Predictable growth with reps, as Lucas asked | y - user: "mostrar ranges conforme a margem de erro, explicando que o erro aumenta conforme as reps" |
| Rep filter | "Até 10 reps" by default; "Todas" shows every set with the precision warning; the choice is not kept between visits | Lucas: "deveria vir filtrado pra considerar só até mais ou menos 10 reps, e se a pessoa quiser ver mais tem que mudar esse filtro manualmente, com o aviso" | y |
| Session point | The best estimate of the day among the line's working sets within the filter | Prototype v4 | y - user: "Ainda não olhei" / "Sigo com o desenho do protótipo" |
| Line | At each session, the best point within that session and the 59 days before it; drawn as steps | Lucas: "60 dias então, ou até menos. A linha não pode mentir." | y |
| Headline strength | The best point of the last 60 days as of today; with none, the last point with its date and "sem treino nos últimos 60 dias" | The line must not show a strength older than its window | y - user: "Só faz" (default accepted) |
| Lines (one chart each) | The existing progression lines: exercise per machine, gym and side; a bilateral ruler lift is one line across gyms | Same lines as today's progress panel and records | n - code settles |
| Unilateral line | Estimate per side, as the load is recorded | Loads are per side | n - code settles |
| Bodyweight exercise | Total = bodyweight in force on the session day + added load; "Como foi estimado" names the bodyweight and its day and says the estimate changes with weight | Lucas: "prefiro que mostre o total… algum lugar discreto que você clica e fala que foi estimado com base no peso corporal naquela data" | y |
| Record table | Per line: per rep count, the heaviest load (earliest day on a tie); a row is dropped when a row of more reps has the same or more load; working sets of any load > 0 | Lucas: "Por mim ok" (dominated rows) | y |
| Recordes layout | The 5 most recent records on top, then one row per line with its count and last day; the table opens on tap | Prototype v4; Lucas: "muito bem pensada pra não poluir demais" | y |
| Warm-up | A set can be marked "aquecimento" in the register form and by Claude; a warm-up never counts toward points, line, records, Força nor the next-load suggestion; sets already recorded are working sets | Lucas: "Sem regra nos antigos, só opção por série" | y |
| Where | Its own page "Evolução", opened from a button on Treino; the progress panel leaves Treino | Lucas chose "Página própria" | y |
| Ficha records | The Ficha keeps only the sleep and reading records; training records live in Evolução | Lucas chose "Ficha sem os de treino" | y |
| Força transparency (item 8) | The Ficha always lists the six ruler lifts; a lift with no valid set shows "ainda não medido"; the panel says "Média de N dos 6 levantamentos" | Item 8 ok'd; the count tells why a new lift moves the level, with no history kept | y - user: "Só faz" (default accepted) |
| Barra fixa total (item 9) | Covered by the bodyweight row | Lucas: "9. Ok" | y |
| Claude (item 10) | ver_treino narrates each exercise's força estimada with margin and its records by the same rules; registrar_treino takes `aquecimento` per set | Lucas: "10. Ok" | y |
| Bodyweight with no weight recorded | The line of a bodyweight exercise shows no chart and asks to register the weight | Today the engine uses 0 kg, which understates | y - user: "Só faz" (default accepted) |
| Prototype v4 | A reference for content and states, not a binding capture: layout follows the design system | The prototype is Claude's sketch; Lucas has not reviewed it | y - user: "Só faz" (default accepted) |

**Open questions:** none blocking; the `n` rows are defaults for Lucas to correct at approval.

---

## User Stories

### P1: Strength per exercise ⭐ MVP

**User Story**: As Lucas, I want each exercise's estimated strength per session, with its margin, so that I see whether I am getting stronger even on sessions of more reps or less load.

**Why P1**: The question the feature exists to answer.

**Acceptance Criteria**:

1. WHEN Lucas uses "Evolução" on Treino THEN the system SHALL open the Evolução page on its Força tab.
2. The Força tab SHALL show one chart per progression line that has a working set within the filter, ordered as the progress panel orders them today.
3. The system SHALL plot one point per session day per line, the day's best Epley estimate among its working sets within the filter.
4. The system SHALL draw each point's error band from the margin formula in Assumptions, with no band for a one-rep point.
5. The system SHALL draw the line at each session as the best point of that session and the 59 days before it.
6. Each chart SHALL show the headline força estimada, the set it came from ("25 kg × 10 em 03/12"), the change since the first point and the headline's margin ("±7%").
7. IF a line has no point in the last 60 days THEN the system SHALL show its last point's estimate with its date and "Sem treino nos últimos 60 dias" in place of the headline.
8. The system SHALL mark the charts of the six ruler lifts with "Força".
9. The system SHALL never count a set marked aquecimento in points, line, headline or change.

**Independent Test**: With sessions of 30 kg × 10 and 32,5 kg × 6, the page shows two points, estimates 40 and 39 kg, the line holding 40.

---

### P1: Rep filter

**User Story**: As Lucas, I want the default to show only sets of up to 10 reps, and to see all with a warning, so that the precise view comes first.

**Why P1**: Without it, high-rep sets inflate the line.

**Acceptance Criteria**:

1. WHEN the Evolução page opens THEN the system SHALL select "Até 10 reps".
2. WHEN Lucas uses "Todas" THEN the system SHALL include sets of any reps and SHALL show "Séries com mais de 10 repetições medem também resistência, não só força máxima. A estimativa fica menos precisa: a margem vai de ±7% em 10 reps a ±10% em 30."
3. WHEN Lucas uses "Até 10 reps" again THEN the system SHALL hide that warning and leave out sets above 10 reps.
4. WHILE "Até 10 reps" is selected, a chart whose line has sets above 10 reps SHALL show "N séries com mais de 10 reps ficaram de fora (filtro)." ("1 série … ficou" for one).
5. WHILE "Até 10 reps" is selected, IF a line has working sets only above 10 reps THEN the system SHALL show its name and "Nenhuma série de até 10 repetições ainda. Mude o filtro para \"Todas\" para ver uma estimativa menos precisa." with no chart.

**Independent Test**: Panturrilha with only 12-rep sets shows the note under "Até 10 reps" and a chart under "Todas".

---

### P1: Bodyweight exercises

**User Story**: As Lucas, I want barra fixa shown as a total like the others, with how it was estimated one tap away, so that it compares with my other lifts.

**Why P1**: Barra fixa is a ruler lift.

**Acceptance Criteria**:

1. The system SHALL estimate a bodyweight exercise's set from the bodyweight in force on the session day plus its added load.
2. The chart of a bodyweight exercise SHALL show its source set as "corpo + 5 kg × 8", or "peso do corpo × 8" with nothing added.
3. WHEN Lucas uses "Como foi estimado" THEN the system SHALL show "Peso do corpo de 62 kg registrado em 03/12, mais a carga extra. Se o seu peso mudar, a estimativa muda junto."
4. IF no bodyweight is recorded THEN the chart of a bodyweight exercise SHALL show "Registre seu peso para estimar a força neste exercício." with no chart.

**Independent Test**: Bodyweight 62 kg and barra fixa +5 kg × 8 show 84,9 kg estimated and the note.

---

### P1: Warm-up sets

**User Story**: As Lucas, I want to mark a set as aquecimento so that warm-ups stop becoming records.

**Why P1**: Without it, the record table fills with warm-ups.

**Acceptance Criteria**:

1. The register form SHALL offer "Aquecimento" on each set row, off by default.
2. WHEN Lucas saves a workout with a set marked aquecimento THEN the system SHALL store that set as a warm-up and show it marked in the session list.
3. WHEN a session is told through registrar_treino with `aquecimento: true` on a set THEN the system SHALL store that set as a warm-up.
4. The system SHALL treat every set recorded before this feature as a working set.
5. The system SHALL leave warm-up sets out of Força, the next-load suggestion and the prefill of the next session.

**Independent Test**: A session of 5 kg × 15 aquecimento and 20 kg × 10 shows one record (20 kg × 10).

---

### P1: Recordes tab

**User Story**: As Lucas, I want the heaviest load per rep count of each exercise, without clutter, so that I see my conquests.

**Why P1**: The records view Lucas asked for.

**Acceptance Criteria**:

1. WHEN Lucas uses "Recordes" THEN the system SHALL show the 5 most recent records across lines, each with its line name, load × reps and day.
2. The Recordes tab SHALL list each line with "N recordes · último dd/mm".
3. WHEN Lucas uses a line's row THEN the system SHALL show its table of reps, heaviest load and day, from fewest reps up.
4. The system SHALL build a line's table from its working sets of load > 0: per rep count the heaviest load, the earliest day on a tie, without any row for which a row of more reps has the same or more load.
5. The system SHALL show a bodyweight exercise's record load as the added load ("+5 kg", or "peso do corpo").
6. The Ficha SHALL show only the sleep and reading records.

**Independent Test**: Sets 40 × 5, 40 × 8, 35 × 10 and 30 × 9 give rows 8 → 40 kg and 10 → 35 kg.

---

### P2: Força transparency in the Ficha

**User Story**: As Lucas, I want to know which lifts make up Força at all times so that a level change never surprises me.

**Why P2**: Força works today; this explains it.

**Acceptance Criteria**:

1. The Ficha's Força SHALL list all six ruler lifts whether measured or not.
2. IF a ruler lift has no set at all THEN the Ficha SHALL show it with "Ainda não medido".
3. WHILE at least one ruler lift is measured, the Ficha SHALL show "Média de N dos 6 levantamentos".

**Independent Test**: With only supino and agachamento measured, the Ficha lists six lifts, four "Ainda não medido", and "Média de 2 dos 6 levantamentos".

---

### P2: Claude tells the same numbers

**User Story**: As Lucas, I want ver_treino to give the same strength and records as the page so that there is one truth.

**Why P2**: The page is the main reader; Claude follows.

**Acceptance Criteria**:

1. WHEN ver_treino runs THEN the system SHALL narrate, per line with a point in the last 60 days under "Até 10 reps", its força estimada with margin and source set ("Supino reto: força estimada 40 kg ±7%, de 30 kg × 10 em 03/12").
2. WHEN ver_treino runs THEN the system SHALL narrate each line's record table as the Recordes tab builds it.
3. The system SHALL compute the page's and ver_treino's numbers in the same API code.

**Independent Test**: ver_treino and the page show the same headline for supino.

---

### P2: Rules settled by verification

**User Story**: As Lucas, I want the rules the build had to settle written down so that the page, Força and Claude keep agreeing.

**Why P2**: The Verifier found these rules in the code with no criterion; each follows a rule already approved elsewhere.

**Acceptance Criteria**:

1. IF a bodyweight exercise's session comes before the first weight recorded THEN the system SHALL use that first weight, as Força does.
2. The system SHALL tag a unilateral line without "Força", since Força leaves unilateral sets out.
3. The system SHALL leave warm-up sets out of the equivalence proposals after a workout.
4. WHEN the register form sends a warm-up row next to an equal working row THEN the system SHALL keep them as separate sets.
5. WHEN ver_treino lists a session's sets THEN the system SHALL mark each warm-up set "(aquecimento)".
6. The Treino screen SHALL offer "Evolução" with or without sessions.

**Independent Test**: A unilateral supino line shows no "Força" tag.

---

## Edge Cases

- WHEN a line has a single point THEN the system SHALL omit the change since the first point.
- WHEN two sets of the same day tie on estimate THEN the system SHALL keep either; the point is the same.
- IF a session holds only warm-up sets of a line THEN the system SHALL add no point and no record for that line that day.
- WHEN the reps of a set exceed 30 under "Todas" THEN the system SHALL draw its band by the same formula.
- IF there are no sessions THEN the Evolução page SHALL show "Registre um treino para ver sua evolução." on both tabs.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| --- | --- | --- | --- |
| EVO-01 | P1: Strength per exercise | Design | Pending |
| EVO-02 | P1: Rep filter | Design | Pending |
| EVO-03 | P1: Bodyweight exercises | Design | Pending |
| EVO-04 | P1: Warm-up sets | Design | Pending |
| EVO-05 | P1: Recordes tab | Design | Pending |
| EVO-06 | P2: Força transparency in the Ficha | Design | Pending |
| EVO-07 | P2: Claude tells the same numbers | Design | Pending |
| EVO-08 | P2: Rules settled by verification | Execute | Done |

**Coverage:** 8 total, 0 mapped to tasks, 7 unmapped ⚠️

---

## Sources

- Prototype v4, https://claude.ai/artifact/52F2mFEy7P1J7XEsTcj5Zj - content, copy and states of both tabs (reference, see Assumptions)
- Nuzzo et al. 2023, reps at %1RM between people - the margin formula
- `.specs/features/daruma-forca-progressao/spec.md` - the Força rules this feature keeps and the 1RM goal it reverses (AD-039)

---

## Success Criteria

- [ ] Lucas answers "estou ficando mais forte no supino?" from one chart without reading numbers aloud.
- [ ] No warm-up marked as such appears as a record.
- [ ] The headline of each exercise matches ver_treino.
