# Daruma: daily questions Specification

**Approved**: 2026-12-11 - user: "Pode ser." (after "Restante ok" on the defaults and "Quero selecionar os livros que to lendo futuramente. Isso vai atrapalhar? Se não, beleza."; run to deploy as in the previous feature)

## Problem Statement

A repetition earns a maturity point only when it is recorded by the end of the game day after its own (F17), and
recording is entirely on the player: nothing reminds him of what is missing, and every record is a full form or a
message to Claude. A forgotten record is a lost point, and the app cannot tell "did not do it" from "did not log
it". This feature asks, on Início and through Claude, about what was expected and is still missing while the point
can still be earned, and lets the player answer with the real data in a few taps, or say he did not do it. Lucas:
"bora com isso ai da pergunta diária... Só não deve ser apenas sim ou não, mas sim poder informar melhor".

## Goals

- [ ] Every expected repetition still worth a point and not yet recorded appears as an open question on Início.
- [ ] A night or a reading is recorded from its question without leaving Início; a workout opens its register
      already filled.
- [ ] Claude lists the open questions and can close them.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Answering reading with the page reached ("tô na 70") | Lucas: "Deixa só páginas lidas, vamo tratar isso tudo agora não" |
| Finishing a book and choosing the next one inside the question | Same answer; registering books stays as it is |
| Late-record window, weeks "fora do jogo", "sem resposta" at week close | Draft `../daruma-janela-registro/spec.md`; maturity already ignores late records (F17), the rest is its own topic |
| Push notifications or e-mail reminders | The app has none; a reminder channel is its own feature |
| Questions about check-ins, weight, VO2max | Not habits with maturity |
| Any game effect of "não fiz" | Absence already costs at the week's close (maturity); the answer only closes the question |
| Saúde | Hidden; its redesign is its own topic |
| Choosing the books in progress by hand | Lucas wants it later ("Quero selecionar os livros que to lendo futuramente"); the question then uses his choice instead of the 14-day rule |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Which days are asked | Yesterday and today: yesterday's questions all day (their point expires at the end of today), today's from the evening | Lucas chose "Ontem e hoje" | y |
| When "evening" starts | 18:00 in the player's zone until the game day rolls over at 04:00, one value in `Rules` | Asking "treinou hoje?" in the morning reads as nagging; the hour is easy to change | n - default |
| Sleep: which night | Only the night the game day expects (last night); the one before is already past its point | A night's point expires at the end of the next game day | n - default |
| What is expected | The night, always; a workout only on a day with a planned routine; reading only while a book is in progress | Lucas chose "Só o que estava previsto" on 2026-12-10 (draft) | y |
| Book in progress | A book with a reading in the last 14 days whose pages read are below its total; one value in `Rules` | Smallest rule that matches "estou lendo" | n - default |
| Sleep answer | Bedtime and wake time only, filled with the last recorded bedtime and the wake target (or the last wake time when there is no target) | Lucas chose "Só os horários" | y |
| "Como acordou" | Removed everywhere: the night form, `registrar_noite` and `POST /api/daruma/sleep` no longer ask it; the column becomes nullable and old nights keep their value | Never used by the game; the check-in's "Qualidade do sono" asks the same (UI review 2026-12-09, data.md) | y - user: "Pode ser." |
| Reading answer | Pages read, with the book in progress chosen (the most recently read when several) and the others selectable | Lucas: "Deixa só páginas lidas" | y |
| Workout answer | Opens the full workout register for that day with the planned routine and the last loads filled | Lucas chose "Abre o registro completo preenchido" | y |
| Negative answers | Sono: "Não lembro"; Treino: "Não treinei"; Leitura: "Não li" | A night always happens, so "não fiz" does not fit it | n - default |
| A negative answer is a fact | Stored append-only like every fact; the newest answer of a habit and day is the effective one | Keeps the record of what the player said; costs nothing to the game | n - default |
| Claude | `ver_personagem` lists the open questions; a new tool answers the negative ones; positive answers use the existing record tools | Most records arrive through Claude | n - default |
| Where on Início | A "Perguntas" panel at the top while any question is open, absent otherwise | The questions are the day's first task | n - default |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Open questions for what is missing ⭐ MVP

**User Story**: As Lucas, I want Início to ask me what I still have not logged while it is still worth a point.

**Why P1**: A forgotten record is a lost point; nothing reminds him today.

**Acceptance Criteria**:

1. WHEN the night the game day expects has no record and no answer THEN the system SHALL ask about that night.
2. WHEN yesterday had a planned routine and has no workout and no answer THEN the system SHALL ask about yesterday's workout.
3. WHEN yesterday had a book in progress and has no reading and no answer THEN the system SHALL ask about yesterday's reading.
4. WHILE the time in the player's zone is 18:00 or later within the game day (until its 04:00 rollover), WHEN today has a planned routine and no workout and no answer THEN the system SHALL ask about today's workout.
5. WHILE the time in the player's zone is 18:00 or later within the game day (until its 04:00 rollover), WHEN today has a book in progress and no reading and no answer THEN the system SHALL ask about today's reading.
6. The system SHALL not ask about a workout on a day without a planned routine, nor about reading on a day without a book in progress.
7. The system SHALL consider a book in progress on a day WHEN it has a reading in the 14 days up to that day and its pages read up to that day are below its total.
8. The system SHALL read the evening hour (18:00) and the in-progress window (14 days) from `Rules`.
9. WHEN Lucas opens Início with open questions THEN it SHALL show a "Perguntas" panel listing them, today's first, each naming its habit and its day ("ontem" or "hoje").
10. WHEN Lucas opens Início with no open question THEN it SHALL not show the "Perguntas" panel.

**Independent Test**: Plan routine A for yesterday and log nothing: Início asks about last night and yesterday's workout, not about today's workout before 18:00.

---

### P1: Answering with the data ⭐ MVP

**User Story**: As Lucas, I want to answer a question with what actually happened, in a few taps, not just yes or no.

**Why P1**: "Só não deve ser apenas sim ou não, mas sim poder informar melhor".

**Acceptance Criteria**:

1. WHEN Lucas opens a sleep question THEN it SHALL show the bedtime filled with his last recorded bedtime and the wake time filled with his wake target, or his last wake time when he has no target.
2. WHEN Lucas confirms a sleep question THEN the system SHALL record the night with those times, and the question SHALL leave the panel.
3. WHEN Lucas opens a reading question THEN it SHALL show a pages field and the book in progress chosen, the most recently read one when several are in progress, with the others selectable.
4. WHEN Lucas confirms a reading question with a number of pages THEN the system SHALL record that reading on the question's day, and the question SHALL leave the panel.
5. IF Lucas confirms a reading question with no pages or with more than 2000 THEN the app SHALL keep the question open and say the pages are required.
6. WHEN Lucas answers a workout question with "Treinei" THEN the app SHALL open the workout register for the question's day with the planned routine's exercises and the last loads filled.
7. WHEN the workout from a question is saved THEN the question SHALL leave the panel.
8. WHEN Lucas answers "Não lembro" (sleep), "Não treinei" (workout) or "Não li" (reading) THEN the system SHALL store the answer and the question SHALL leave the panel.
9. The system SHALL not change any habit count, maturity or attribute because of a negative answer.
10. WHEN a record for a question's habit and day arrives from any source (form, Claude) THEN the question SHALL leave the panel.
11. The night form SHALL ask only the night, the bedtime and the wake time.
12. WHEN `POST /api/daruma/sleep` receives a night without "como acordou" THEN the system SHALL record it.

**Independent Test**: With a reading question open, enter 4 pages: the reading is on yesterday's day and the panel no longer asks; with a workout question, "Não treinei" closes it and the week's training count is unchanged.

---

### P1: Questions through Claude ⭐ MVP

**User Story**: As Lucas, I want Claude to tell me what is still open and to close it when I answer in the chat.

**Why P1**: Most records arrive through Claude.

**Acceptance Criteria**:

1. WHEN Claude reads the character (`ver_personagem`) THEN the response SHALL list the open questions, each with its habit and day, and the narration SHALL name them.
2. WHEN Claude answers a question negatively with the new tool, giving the habit and the day THEN the system SHALL store the answer and the question SHALL be closed.
3. IF the tool names a habit and day with no open question THEN the system SHALL answer 409 with the problem `question-not-open` and the message "Não há pergunta aberta para esse dia.".
4. The tool `registrar_noite` SHALL take only the night, the bedtime and the wake time.

**Independent Test**: With yesterday's reading question open, `ver_personagem` lists it; answering "não li" through the tool removes it from the next `ver_personagem`.

---

## Edge Cases

- WHEN a question's point expires (the end of the game day after its day) THEN the question SHALL leave the panel unanswered.
- WHEN a negative answer is followed by a record for the same habit and day THEN the record SHALL count as usual.
- WHEN a record that closed a question is removed while the point is still open THEN the question SHALL open again.
- WHEN the planned routine of a day is removed THEN the workout question of that day SHALL leave the panel.
- WHEN a day has a folga used for a habit THEN the system SHALL not ask about that habit on that day.
- WHILE the player has no record of any kind the system SHALL ask only about the night.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| PER-01 | P1: Open questions (AC 1-3, 6-7) | Design | Pending |
| PER-02 | P1: Open questions (AC 4-5, 8) | Design | Pending |
| PER-03 | P1: Open questions (AC 9-10) | Design | Pending |
| PER-04 | P1: Answering (AC 1-2, 11-12) | Design | Pending |
| PER-05 | P1: Answering (AC 3-5) | Design | Pending |
| PER-06 | P1: Answering (AC 6-7) | Design | Pending |
| PER-07 | P1: Answering (AC 8-10) | Design | Pending |
| PER-08 | P1: Through Claude (AC 1-4) | Design | Pending |
| PER-09 | Edge cases | Design | Pending |

**Coverage:** 9 total, 0 mapped to tasks.

---

## Sources

- Conversation 2026-12-11: Lucas's words quoted above; AskUserQuestion: days "Ontem e hoje", sleep "Só os horários", workout "Abre o registro completo preenchido", reading "Deixa só páginas lidas, vamo tratar isso tudo agora não".
- Draft `../daruma-janela-registro/spec.md` (2026-12-10): "Só o que estava previsto".
- Decisions `../daruma-formacao-habitos/context.md` F17 (on time = by the end of the next day).
- Code: `HomeResponse.today` (`expectedNight`, `wakeTarget`, `lastSleptAt`, `routine`), `TrainingConfigService.plansOf`, `PrefillPlanner`, `sleep_facts.wake_feeling NOT NULL`, `NightScoring` (does not read the wake feeling).
- UI review 2026-12-09 (`../../daruma/ui-review/data.md`): "Como acordou" and "Qualidade do sono" ask almost the same.

---

## Success Criteria

- [ ] On a normal day Lucas logs the night and the reading from Início in under 15 seconds each.
- [ ] No expected repetition loses its point for lack of a reminder while Lucas opens Início or talks to Claude once a day.
