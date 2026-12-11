# Daruma Janela de Registro Specification

**Status**: on hold (2026-12-10) - Lucas reframed the problem: the habit layer lacks a habit-formation model, and Saúde should not be tied to habits ("Saúde não me parece um bom mecanismo pra relacionar com isso"). Resume after the habit-formation topic; this draft is input.

## Problem Statement

The game judges every week from the oldest record of any kind to today, and a week without records counts as a
failure. On 2026-12-10 Lucas logged books read in 2025: the game judged ~85 weeks without training and Saúde
fell from 100 to 3. Coming back after three months away would do the same. The app treats "não sei" as "não
fez". Lucas: "quando não tem registro num dia, ele devia ser ignorado... A gente não assume nem que sim, nem que
não"; "se a pessoa fez um registro, isso não pode ser considerado um período de inatividade. Porém, pode ser que
ela só tenha esquecido de registrar... no fechamento da semana a gente tem que resolver o que ficou pendente".

## Goals

- [ ] A record launched long after its day never changes the game's present (Saúde, metas, folgas, Energia,
      Fadiga, conditions); it still feeds attributes, records and charts.
- [ ] A week with no record launched in time is "fora do jogo": unknown, not a failure.
- [ ] A week in play has no open gaps: what is missing is asked the next day, pre-filled, and what stays
      unanswered when the window closes counts as not done.

## Out of Scope

| Feature | Reason |
| --- | --- |
| What Saúde measures (a recent window instead of a running sum) | Lucas: "dá para a gente ajustar primeiro essa questão da janela de registro e depois a gente pensa na lógica da barra de saúde"; separate topic |
| A declared pause ("vou pausar") | Benchmark pattern; "fora do jogo" already covers absence. Later, only if missed |
| Asking on return "você treinou nesse período?" | Lucas: "é muito impreciso... a pessoa também não vai lembrar" |
| The companion's look in a week fora do jogo (sleeping, travelling) | Art belongs to the companion topic (U8 / Living companion) |
| Logging a past book without a date (reading in the app, U7) | Separate roadmap item; a late reading is history under this rule |
| Reviewing the knowledge areas | Lucas: "depois a gente pensa nessa árvore" |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |
| Unknown is not failure | A week with no record launched in time is fora do jogo: not judged, Saúde unchanged | Lucas: "esse dia é uma incógnita, pula, não usa ele na conta" | y |
| A record makes the week active | Any habit record launched in time (night, check-in, workout, reading, folga, an answer to a pendência) puts its week in play | Lucas: "se a pessoa fez um registro, isso não pode ser considerado um período de inatividade" | y |
| The window | A record counts for the game when launched by the end of the Tuesday after its week (the week runs Monday to Sunday); later it is history | Lucas chose "Até terça"; benchmark: late records outside a short window become history (Habitica, Apple) | y - user: "Até terça" |
| The window is easy to change | One number in `Rules` (days after Sunday = 2); changing it is a rules version, and everything is recomputed from the stored facts | Lucas: "da pra fazer de um jeito que não seja muito difícil de mudar depois?" | y |
| When a record was launched | The `recorded_at` every fact table already stores; for a corrected record, the first launch of its `entry_key` | Production check 2026-12-10: every fact carries `recorded_at`; Lucas's week of 30/11 was logged on 07-08/12, inside the window | y - delegated |
| Daily questions | Each day the app asks about yesterday what was expected and is missing, pre-filled | Lucas: "pode ter perguntas diárias, caso fique faltando um registro do dia anterior. Aí pode vir meio que preenchido e eu só marco... Ou então eu falo que não fiz" | y |
| What is expected on a day | The night, always; a workout only on a day with a planned routine; reading only while a book is in progress | Lucas chose "Só o que estava previsto" | y |
| "Fiz" on a workout question | Opens the workout register pre-filled with the planned routine and the last loads; Lucas confirms or adjusts | Lucas chose "Abre o registro preenchido"; Força keeps coming from real loads | y |
| Unanswered when the window closes | Counts as not done, marked "sem resposta" (distinct from a declared "não fiz") | Lucas: "não dá pra deixar só em aberto, senão fica muito leniente"; council (4 lenses) and benchmark (Habitica, Beeminder) | y |
| Book "in progress" | A book with a reading launched in the last 14 days and fewer pages read than its total | Smallest rule that matches "estou lendo"; one number in `Rules` | n - default |
| Night question answers | "Registrar" (night form pre-filled with the wake target and the usual bedtime) or "Não lembro" (the night stays unknown: average for Energia, not a good night for the week) | A night always happens, so "não fiz" does not apply | n - default |
| A removal after the window | Applies (the record leaves every computation) | Removing is fixing an error; keeping a wrong record would make the app lie | n - default |
| The "segunda semana seguida sem treino" chain | A week fora do jogo breaks the chain | Council: no stacked damage on return | n - default |
| Folgas in a week fora do jogo | None earned, none used | A folga covers a week in play; Duolingo-style auto-use has no "unknown" | n - default |
| Questions through Claude | `ver_personagem` lists the open questions; Claude can answer "não fiz"/"não li"/"não lembro" with a tool | Most records arrive through Claude | n - default |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Late records are history ⭐ MVP

**User Story**: As Lucas, I want to log things from long ago without the game punishing my present.

**Why P1**: Logging 2025 books dropped Saúde from 100 to 3.

**Acceptance Criteria**:

1. The system SHALL treat a habit record as on time WHEN it was first launched no later than the end of the Tuesday after the Sunday that closes its week, in the player's time zone, and as late otherwise.
2. The system SHALL read the window's length (2 days after Sunday) from `Rules`, so changing it is a new rules version.
3. The system SHALL judge habit weeks, Saúde, folgas, Energia, Fadiga and conditions from on-time records only.
4. The system SHALL compute attributes, records, charts and Sabedoria's pages from every record, on time or late.
5. WHEN a record is corrected (same `entry_key`) THEN the system SHALL keep its first launch as its launch time.
6. WHEN Lucas logs a reading dated 2025-04-15 on 2026-12-10 THEN Saúde and every week's judgment SHALL stay as they were before it.

**Independent Test**: Seed a player with on-time weeks, log a reading dated a year back: Saúde and the weeks do not change; Sabedoria's total pages does.

---

### P1: Weeks fora do jogo ⭐ MVP

**User Story**: As Lucas, I want a week I did not use the app to be unknown, not a failure.

**Why P1**: "se eu ficar 3 meses sem usar o aplicativo e voltar... Vai ter o mesmo problema."

**Acceptance Criteria**:

1. WHEN a closed week has no on-time habit record and no on-time answer to a question THEN the system SHALL mark it fora do jogo.
2. WHILE a week is fora do jogo the system SHALL leave Saúde unchanged by it, judge none of its habit goals, and neither earn nor use folgas in it.
3. WHEN a week fora do jogo sits between two weeks without a workout THEN the system SHALL not count the later one as the second week in a row without training.
4. The system SHALL start Saúde at its initial value on the first week in play, not on the oldest record.
5. WHEN Lucas opens the Semana screen for a week fora do jogo THEN it SHALL say "Fora do jogo" instead of each habit's count against its goal.
6. WHEN Claude reads a week fora do jogo (`ver_semana`) THEN the narration SHALL say it is fora do jogo.

**Independent Test**: A player with weeks in play, then three empty months, then a new week: Saúde after the gap equals Saúde before it plus the new week's change.

---

### P1: Daily questions for what is missing ⭐ MVP

**User Story**: As Lucas, I want the app to ask the next day what I forgot to log, pre-filled, so a week in play has no gaps.

**Why P1**: "pode ter perguntas diárias, caso fique faltando um registro do dia anterior".

**Acceptance Criteria**:

1. WHEN a past day inside the window has no night recorded THEN the system SHALL ask about that night.
2. WHEN a past day inside the window had a planned routine and no workout THEN the system SHALL ask whether the planned workout was done.
3. WHEN a past day inside the window had a book in progress and no reading THEN the system SHALL ask whether Lucas read.
4. The system SHALL not ask about a habit on a day where nothing was expected for it.
5. WHEN Lucas opens Início with open questions THEN it SHALL list them, most recent day first, each with its day and its answers.
6. WHEN Lucas answers "Fiz" to a workout question THEN the app SHALL open the workout register for that day pre-filled with the planned routine's exercises and the last loads used for each.
7. WHEN Lucas answers "Li" to a reading question THEN the app SHALL open the reading register for that day with the book in progress selected.
8. WHEN Lucas answers "Registrar" to a night question THEN the app SHALL open the night register for that night pre-filled with the wake target and the usual bedtime.
9. WHEN Lucas answers "Não fiz", "Não li" or "Não lembro" THEN the system SHALL store the answer and close the question.
10. WHEN a question is answered or its record is logged THEN the system SHALL stop asking it.
11. WHEN Claude reads the character (`ver_personagem`) THEN the narration SHALL list the open questions, and Claude SHALL be able to answer "não fiz", "não li" or "não lembro" through a tool.

**Independent Test**: Plan routine A for yesterday, log nothing: Início asks about the night and the workout; "Não fiz" closes the workout question.

---

### P1: The window closes what is left ⭐ MVP

**User Story**: As Lucas, I want unanswered gaps in a week in play to count as not done, so the game is not lenient.

**Why P1**: "não dá pra deixar só em aberto, senão fica muito leniente".

**Acceptance Criteria**:

1. WHEN the window of a week in play closes with an open workout or reading question THEN the system SHALL count that day as not done for the habit and mark it "sem resposta".
2. WHEN the window of a week in play closes with an open night question THEN the system SHALL count the night as not a good night and mark it "sem resposta".
3. WHEN Lucas opens the Semana screen for a closed week THEN each day marked "sem resposta" SHALL say so, apart from days answered "não fiz".
4. WHEN the window closes THEN the system SHALL stop asking that week's questions.

**Independent Test**: A week in play with an open workout question; after Tuesday the question is gone and the day reads "sem resposta" in Semana.

---

## Edge Cases

- WHEN the only records of a week are late THEN the week SHALL be fora do jogo.
- WHEN a "não fiz" answer is the only on-time record of a week THEN the week SHALL be in play (the answer is a record).
- WHEN a record removal arrives after the window THEN the system SHALL drop the record from every computation.
- WHILE the current week is open the system SHALL not judge it (as today).
- IF a planned day's routine was deleted THEN the system SHALL not ask about that day's workout.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| --- | --- | --- | --- |
| JAN-01 | P1: Late records are history (AC 1-2, 5) | Design | Pending |
| JAN-02 | P1: Late records are history (AC 3-4, 6) | Design | Pending |
| JAN-03 | P1: Weeks fora do jogo (AC 1-4) | Design | Pending |
| JAN-04 | P1: Weeks fora do jogo (AC 5-6) | Design | Pending |
| JAN-05 | P1: Daily questions (AC 1-4, 9-10) | Design | Pending |
| JAN-06 | P1: Daily questions (AC 5-8) | Design | Pending |
| JAN-07 | P1: Daily questions (AC 11) | Design | Pending |
| JAN-08 | P1: The window closes (AC 1-4) | Design | Pending |

**Coverage:** 8 total, 0 mapped to tasks.

---

## Sources

- Conversation 2026-12-10 (Lucas's words quoted above); AskUserQuestion: window "Até terça", questions "Só o que estava previsto", workout answer "Abre o registro preenchido".
- Council 2026-12-10 (pre-mortem, behavioural science, game design, data architecture): unknown weeks neutral but visible; unanswered counts as no after a short window; late records do not open judgment; a gap breaks the no-training chain.
- Benchmark 2026-12-10 (Habitica, Duolingo, Finch, Streaks, Loop, Strava, Garmin, Apple Fitness, Beeminder): long absence is not a sum of failures; short window for late records; questions on return with a hard deadline. Sources: habitica.fandom.com/wiki/Creating_a_Unique_Experience, support.apple.com/en-us/101952, help.beeminder.com/article/38-what-happens-if-i-forgot-to-enter-data.
- Production check 2026-12-10: every fact table stores `recorded_at`.
- Code: `CharacterEngine.firstRecordDay`, `StatusEngine.firstRecordDay`, `WeekEngine.computeSaude`.

---

## Success Criteria

- [ ] Lucas's Saúde, recomputed, reflects only weeks in play (the 2025 books no longer touch it).
- [ ] Three months away and back changes nothing about Saúde until the first week in play after the gap.
- [ ] No week in play keeps an open gap after its Tuesday.
