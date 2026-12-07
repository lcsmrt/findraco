# Daruma v1 — Habits, Status and the Character Sheet — Specification

**Date:** 2026-12-07
**Approved**: 2026-12-07 - user: "Quero que crie as specs, design, tasks e execute tudo até o fim. Não quero decidir nada."
**Status:** Approved (unattended run: every gray area below was decided on the user's behalf; he reviews the finished version).

## Problem Statement

Daruma v0 treats sleep as one hard-coded habit with a binary fiz/falhei and loose XP. Lucas tested it and found it says nothing about how he really slept ("Posso ir dormir 22:30 e acordar 02:30, o app não sabe"), gives no reason to train or read, and turns effort into XP that means nothing. v1 makes Daruma a structured record of three coded habits (Sono, Treino, Leitura) that feed a character whose status moves in days and whose attributes move in months, measured against real-world rulers, recorded mostly by talking to Claude and viewed in a cozy pixel-art PWA.

## Goals

- [ ] Every night, check-in, workout and reading Lucas tells Claude becomes a structured, queryable fact in one MCP call.
- [ ] The Início screen shows, at a glance, how he is today (Energia, Saúde, active conditions, what to record) and why.
- [ ] Each attribute shows where he stands on an external ruler and how he changed this month.
- [ ] No v0 record is lost: every v0 night is still stored, exported and visible.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Missões | H33: not in the first version. |
| XP, level, weekly bonus, pause | H16, H18, H13: v1 has no loose XP, no level, no bonus, no pause. |
| Level as an overload brake | H18: idea for later. |
| Finanças and Vida social areas | Later areas (H12, structure test); the v0 "Finanças em breve" card leaves the screen. |
| Food, smoking, alcohol | Later habits. |
| Load-increment suggestions, per-set RIR | H41, H54: the load-suggestion feature. |
| Gympass / Wellhub | H41: later. |
| Push notifications, daily reminders | H49 ideas for later. |
| Philosophy quotes on loading screens | H49 ideas for later. |
| More animals and skins | H28/H30: cat and dog only. |
| Renaming the game | H28: later. |
| PSS-10 monthly stress scale | Decided out of v1 (see Unattended decisions U19). |
| Whether Daruma replaces raifu's logs | H47: open, not a software decision. |
| Creating habits or exercises in the app | H11, H42: catalogs are code. |
| Configuring gyms, routines, books, targets and profile from the PWA | U3: done through Claude; the PWA is for viewing plus the night, check-in and companion forms. |
| Sabedoria's formula | H56: deferred; v1 stores the data and shows it. |

---

## Decisions (Discuss)

Source of truth: `context.md` H1–H56 in the user's words (later decisions override earlier ones; H1–H9 are partly superseded). The ones this spec builds on:

- **H10/H11** single player, coded catalog only. **H44** everything on in v1. **H45** daily check-in. **H46** no calibration to his habits. **H47** Claude records, the app shows. **H48** a day without a record is neutral; records can be retroactive.
- **H14/H15/H50** Sono: sleep time, wake time, "como acordou" (insight only); night scored on duration, regularity (SRI ≥ 86 over 7 nights) and timing.
- **H38/H51** morning check-in with four 1–7 ratings; corrects Fadiga, Estresse, Dor muscular, never Energia.
- **H39/H41/H42/H53/H54** Treino: routine A/B/C, swaps on the day, gyms with their own weights, catalog exercises, sRPE × minutes; Força's ruler only from free-barbell lifts.
- **H40/H56** Leitura: book (title, author, total pages, area, genre or difficulty) and pages read.
- **H19/H21/H22/H23/H27** many-to-many effects, Saúde, Fadiga, conditions, Estresse. **H32** only Energia and Saúde always visible.
- **H20/H52/H55** external rulers, VO2max from any source with its source, intermediate progress.
- **H13/H34/H43** folga per habit, 1 per good week, hold up to 3.
- **H49** bad week: visible exits, Sunday fresh start, positive reactions; realistic decay, no damage floor.
- **H28–H31** pixel art cozy fantasy, 32×32 companion, cat or dog, no scenery, pixel font for titles and numbers.

## Unattended decisions (taken on the user's behalf)

Lucas, 2026-12-07: "Quero que crie as specs, design, tasks e execute tudo até o fim. Não quero decidir nada. Quando eu ver a versão pronta, ai sim eu opino." Every decision below was taken on his behalf in this unattended run, choosing what best serves the product design in `context.md`; each is a rule value or behaviour he can change after seeing the finished version (rules are global and versioned, D4).

- **U1 — v0 nights are legacy facts.** The `night_facts` table and its rows stay untouched (no rewrite, no deletion). v0 nights have no times, so they never score on the v1 dimensions: they count as no record for every v1 rule (neutral, H48) and appear in Semana for their weeks as "registro antigo" with their fiz/falhei/folga. A v1 night recorded for the same date wins over the legacy one. Export keeps them.
- **U2 — v0 XP, level, weekly bonus and HP rules are retired.** `Rules.CURRENT` becomes version 3 with the v1 rules; XP and level disappear from responses and screens; `players.max_level` stays in the table, unused. The v0 tools `registrar_noite` (new shape) and `remover_folga` (gone) change accordingly.
- **U3 — Configuration through Claude.** Profile, targets, wake times, gyms, routines, the week's plan and books are set through MCP tools; the PWA writes only the night, the check-in and the companion choice (H47: "registrar tudo pelo claude e só visualizar no app").
- **U4 — Night identity and times.** A night keeps v0's name (the date it starts). A sleep time at or after 12:00 belongs to that date's night, before 12:00 to the previous date's night; the wake time is its first occurrence after the sleep time. Without a night, the system takes the most recent pair whose wake time has passed.
- **U5 — Retroactive without deadline.** Any past night, day, workout or reading can be recorded or corrected at any time (H48); v0's week-close deadline (D13) no longer applies. Only the future is refused.
- **U6 — Regularity needs data.** SRI is computed only with at least 3 pairs of consecutive recorded nights in the 7-night window; otherwise the night gets no regularity point and shows "sem dados de regularidade".
- **U7 — Energia.** Need = 7 h 30 per night. Energia = 100 − 8 × (debt of the last 7 nights, hours) − 4 × max(0, debt of nights 8–14 − 5 h), clamped 0–100. Unrecorded nights add no debt (neutral). The older-debt term is the longer memory for large debt (Belenky 2003). With no recorded night in the last 7, Energia shows "sem dados".
- **U8 — Fadiga.** Daily accumulator: yesterday's Fadiga × recovery factor + today's session load / 15, clamped 0–100. Recovery factor from last night: good night 0.70, recorded not good with ≥ 6 h 0.78, under 6 h 0.85, unrecorded 0.75; 0.05 less after a rest day. A check-in averages the model with the reported fatigue mapped to 0–100, and the accumulator continues from that value.
- **U9 — Estresse** = mean of the check-in stress ratings of the last 3 game days, mapped 1–7 → 0–100; no check-in → no value.
- **U10 — Visibility thresholds.** Fadiga shows at ≥ 40 (or today's reported fatigue ≥ 5); Estresse at ≥ 50.
- **U11 — Saúde** starts at 100 in the first week with a v1 record and moves once per closed week: −8 for a very bad sleep week (≥ 4 recorded nights, ≤ 2 good), −6 for the second consecutive week with no workout, +3 for each good Sono or Treino week judged on the real records, without folgas (U26); clamped 0–100. Reading does not move Saúde.
- **U12 — Conditions.** Dor muscular: a session with effort ≥ 7 creates it for each muscle group with ≥ 4 sets, through the end of day +2; a check-in soreness ≥ 5 on its last day extends it one day; "não" to "still?" ends it. Privado de sono: 2 consecutive recorded nights under 6 h; leaves after 2 consecutive good nights. Sobrecarregado: Fadiga ≥ 70 on ≥ 10 of the last 14 days; leaves after 3 days in a row under 50. Descansado: ≥ 6 good nights in the last 7; lasts 2 days after it stops holding.
- **U13 — The "still?" question** is asked only for conditions that come from the body (Dor muscular). Conditions computed from measured sleep or load follow the data and show their exit instead (H51: what he reports wins only for Fadiga, Estresse and Dor muscular).
- **U14 — Gains that scale are shown as "rendimento".** Measured attributes (e1RM, VO2max) are never altered by the game (H49 "o app não pode mentir"). Each session shows a rendimento from Energia, Fadiga and conditions (100% × 1.0/0.85/0.7 by Energia band × 1.0/0.85/0.7 by Fadiga band × 0.9 when Privado de sono × 1.1 when Descansado, capped at 110%).
- **U15 — Detraining.** Força per lift: best e1RM of the last 60 days (else the last ever), × (1 − 1.5% per week beyond 3 weeks since that lift's last set), never below 75% (the physiological plateau, not a mercy floor). Resistência: the latest VO2max × (1 − 1.5% per week beyond 2 weeks without any session after it), never below 80%. Vigor averages the last 90 days; Sabedoria does not decay.
- **U16 — Rulers.** Força: Epley 1RM on sets of 1–12 reps of the four free-barbell lifts (agachamento livre, supino reto com barra, levantamento terra, desenvolvimento com barra) vs bodyweight-ratio standards by sex (Strength Level tiers), with an age factor of +1% per year above 40. Resistência: Cooper Institute percentile ratings by age and sex; Cooper test VO2max = (distance − 504.9) / 44.73. Vigor: mean night points × 100 / 3 over 90 days (≥ 7 nights), tiers Fraco < 35 ≤ Regular < 55 ≤ Bom < 75 ≤ Ótimo < 90 ≤ Excelente.
- **U17 — Folga.** Earned at the close of a good week reached without any folga; held up to 3 per habit (a fourth is lost); spent through Claude on a day of the current week, or of the previous week while today is Monday; a Sono folga counts the night as good for the week's goal only (and for earning folgas, never for Saúde, U26), a Treino folga as one workout, a Leitura folga as one reading day. Starting balance 0; v0 folgas do not carry over.
- **U18 — Default targets** until Lucas sets his: Treino 3 per week, Leitura 5 days per week, no wake time. Targets are versioned by the date they take effect, so changing one never rewrites past weeks.
- **U19 — No PSS-10 in v1.** The daily stress rating already feeds Estresse; a monthly 10-item form is one more ritual on a v1 that already asks for a lot (council concern on logging load). Kept as an idea.
- **U20 — Companion mood**, first match wins: orgulhoso (an achievement in the last 2 days: good week, streak milestone, personal record), cansado (Energia < 40 or Privado de sono), estressado (Estresse ≥ 60), descansado (Descansado), feliz (Energia ≥ 70 and no debuff), else normal. New sprites feliz, orgulhoso and descansado are drawn by the same generator.
- **U21 — Streak milestones** at 2, 4, 8, 12, 26 and 52 good weeks in a row per habit.
- **U22 — Fonts.** Pixelify Sans for titles and numbers, Nunito for body text (both open-licence, self-hosted through Fontsource).
- **U23 — Performance budget** of the Início and Ficha endpoints: p95 under 300 ms with ten years of data (v0's 200 ms covered one habit).
- **U24 — Loads.** A set stores the added load (plates, both sides summed) and snapshots the gym's base weight for that exercise (bar or machine); total load = base + added, so a later change to the gym's base never rewrites history and progression compares like with like.
- **U25 — Força overall is a tier, not a number.** The mean tier position (0 to 5) is an internal value for ranking and the 12-month chart. The Ficha shows Força as the tier of that mean position, rounded down ("Nível geral Intermediário"), plus each lift's ratio to bodyweight ("×1,7 do peso"); it never shows the bare position as "Razão geral".
- **U26 — A folga never moves Saúde.** A folga counts for the habit's weekly goal and for the habit's folga earning only. Saúde's +3 for a good Sono or Treino week is judged on the real records (good nights, sessions), the same way its −8 already is.
- **U27 — Duration is the floor of a good night.** A night is good only with the duration point (7 h to 9 h, AASM/SRS minimum for adults) and at least 2 points in all. Timing plus regularity alone (a steady 5 h night) is not good, so constant short nights never end Privado de sono nor make a good Sono week.
- **U28 — Regularity on a continuous timeline.** The asleep state of a day's minutes is read across neighbouring nights, so a sleep that ends after noon counts in the next day's first minutes (clarifies HAB-01 AC 9; no new value).

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Day rollover | 04:00 in the fact's zone (v0 `gameToday`) for check-in, workout, reading and folga days | Same rule as v0; a late-night workout belongs to its day | y |
| Week | Monday–Sunday; a week closes when its Sunday's game day ends | v0 week; Sunday is the planning day (H24) | y |
| Ratings scale | Check-in 1 = muito bem / nenhum, 7 = péssimo / máximo (Hooper & Mackinnon 1995) | Higher means worse on all four, one rule for the copy | y - U-run |
| Rating bounds | Como acordou 1–5; check-in 1–7; effort 0–10; minutes 1–600; reps 1–100; sets 1–20; added load 0–500 kg; pages 1–2000; bodyweight 30–300 kg; VO2max 10–90; Cooper distance 500–5000 m | Bounded inputs (backend standard) | y - U-run |
| Sleep duration bounds | 30 min to 16 h, else refused | A typo, not a night | y - U-run |
| Strength standards | Provisional ratio table in design.md, versioned in `Rules` | Strength Level publishes ratios; values verified at build, tuned by a rules version (D4) | y - U-run |
| Profile missing | Força shows e1RMs without tier and "Complete o perfil (peso, nascimento, sexo)"; Resistência without tier when sex or birth date is missing | Rulers need the profile (H20) | y - U-run |
| Timezone | Each fact stores the zone it was recorded in (v0 rule) | v0 edge case "timezone differs" | y |
| Idempotency | Every write tool and form takes an optional key; a retry with the same key stores nothing new | v0 rule | y |
| Sensitivity | All tools use `daruma.read` / `daruma.write`; `daruma.sensitive` stays unused | Single player (H10) | y - U-run |
| Other open items in `context.md` "Open" | Superseded: targets set by the player (H36), folga per habit (H43), v0 records (U1), "Mudar" button gone with the new screens | Later decisions answer them | y |

**Open questions:** none - all resolved or logged above (unattended run; see Unattended decisions).

---

## User Stories

### P1: Record a night of sleep ⭐ MVP

**User Story**: As Lucas, I want to tell Claude (or the app) when I fell asleep, when I woke up and how I woke, so that the night is scored on duration, regularity and timing instead of a yes/no.

**Acceptance Criteria**:

1. WHEN `registrar_noite` or `POST /api/daruma/sleep` is called with a sleep time, a wake time and "como acordou" 1–5 THEN the system SHALL store one immutable fact with night, slept-at and woke-at instants, the rating, recorded-at, zone, rules version and source.
2. WHEN the call names no night THEN the system SHALL take the most recent night whose wake time has passed, a sleep time at or after 12:00 belonging to that date's night and before 12:00 to the previous date's night.
3. IF the wake time is after now THEN the system SHALL refuse with "Essa noite ainda não terminou." and store nothing.
4. IF the sleep lasts under 30 minutes or over 16 hours THEN the system SHALL refuse with "Horários inválidos: a noite precisa durar entre 30 min e 16 h." and store nothing.
5. WHEN a second fact is recorded for the same night THEN the system SHALL score the newest one and keep both rows.
6. WHEN a night of any past date is recorded THEN the system SHALL accept it and score it exactly as if recorded the next morning.
7. The system SHALL give a night the duration point when it lasts from 7 h to 9 h inclusive.
8. The system SHALL give a night the timing point when the midpoint between sleep and wake falls from 02:00 to 04:00 inclusive in the fact's zone.
9. The system SHALL compute the Sleep Regularity Index of a night over the 7 nights ending at it on a continuous minute grid (SRI = −100 + 200 × fraction of minutes in the same state 24 h apart, over pairs of consecutive recorded nights; a sleep running past noon is asleep in the next day's first minutes too, U28) and give the regularity point when SRI ≥ 86.
10. WHILE the 7-night window holds fewer than 3 pairs of consecutive recorded nights the system SHALL give no regularity point and report the regularity as "sem dados de regularidade".
11. The system SHALL call a night good when it has the duration point and 2 or 3 points in all (U27); a night without the duration point is never good.
12. The system SHALL never let "como acordou" change a night's points, a status, a condition or an attribute.
13. WHERE a wake time is set for that weekday the system SHALL report the night's wake drift in signed minutes against it.
14. IF the same write is retried with the same idempotency key THEN the system SHALL store one fact and return the same result.
15. WHEN two facts of the same night were recorded at the same instant THEN the system SHALL score the one with the higher id.

**Independent Test**: In Claude, "dormi 23h40, acordei 7h10, acordei bem (4)" → one fact for last night, 7 h 30, midpoint 03:25, reply shows 2–3 points and "noite boa".

---

### P1: Morning check-in ⭐ MVP

**User Story**: As Lucas, I want a quick morning check-in so that what my body tells me corrects the game's guess about fatigue, stress and soreness.

**Acceptance Criteria**:

1. WHEN `registrar_checkin` or `POST /api/daruma/checkin` is called with sleep quality, stress, fatigue and muscle soreness, each 1–7 THEN the system SHALL store one immutable fact for the game day, a later one for the same day superseding it.
2. IF any rating is outside 1–7 THEN the system SHALL refuse with 422 and the field name, and store nothing.
3. WHEN the check-in answers "não" for an active Dor muscular of a muscle group THEN the system SHALL end that condition on that day.
4. WHILE a Dor muscular is active and today's check-in has not answered it the Início SHALL ask "Ainda com dor em <grupo>?" once for that condition.
5. The system SHALL never change Energia from a check-in.
6. IF the reported sleep quality is 6 or 7 while Energia ≥ 70, or 1 or 2 while Energia < 40 THEN the Início SHALL show "Seu relato diverge do sono registrado; a Energia segue o sono medido."

**Independent Test**: Record a check-in with fatigue 6 after a hard session; Fadiga moves halfway to 83; Energia does not move.

---

### P1: Record a workout ⭐ MVP

**User Story**: As Lucas, I want my workout sheet (routine, exercises, load, sets, reps) recorded with the gym's own weights so that progression compares like with like and the session's load feeds Fadiga.

**Acceptance Criteria**:

1. WHEN `cadastrar_academia` names a gym and base weights per catalog exercise THEN the system SHALL store the gym and its equipment, replacing the gym's previous base weights.
2. WHEN `definir_rotina` names a code (A, B, C…), a name and catalog exercises with target sets and reps THEN the system SHALL store the routine, replacing a routine with the same code.
3. IF an exercise is not in the catalog THEN the system SHALL refuse with "Exercício fora do catálogo: <nome>." and store nothing.
4. WHEN `registrar_treino` is called with a day, a gym, minutes, effort 0–10 and set entries (exercise, added load, sets, reps) THEN the system SHALL store one session fact with its set entries, each snapshotting the gym's base weight for its exercise (0 when the gym has none).
5. The system SHALL accept set entries for exercises outside the day's routine (swaps and additions).
6. The system SHALL compute a session's load as effort × minutes.
7. The system SHALL compute a set's total load as base weight + added load.
8. WHEN `registrar_treino` is called with the key of an existing session THEN the system SHALL make the new version the effective session and keep the old one.
9. The system SHALL compare progression of an exercise only between sets recorded in the same gym, except for the four ruler lifts, which compare by total load across gyms.
10. WHEN `planejar_semana` names days and routine codes THEN the system SHALL store the plan for those days, replacing their previous plan.

**Independent Test**: Register gyms "Bulk" (barra do supino 20 kg) and "Bernal" (barra 10 kg); record supino 10 kg added at Bulk and 20 kg at Bernal; both read total 30 kg; the machine leg press progression lists only its own gym.

---

### P1: Record reading ⭐ MVP

**User Story**: As Lucas, I want to record the book and the pages I read so that reading builds a structured history by area of knowledge.

**Acceptance Criteria**:

1. WHEN `cadastrar_livro` is called with title, author, total pages, an area of knowledge from the catalog and a genre or a difficulty 1–5 THEN the system SHALL store the book.
2. IF a book has neither genre nor difficulty, or its area is not in the catalog THEN the system SHALL refuse with 422 and store nothing.
3. WHEN `registrar_leitura` is called with a book and pages read ≥ 1 THEN the system SHALL store one reading fact for the game day (or the day given).
4. The system SHALL count a day as a reading day when its effective reading facts sum at least 1 page.

**Independent Test**: Register a book, record 12 pages today; Semana counts today as a reading day; Ficha's Sabedoria shows 12 pages in the book's area.

---

### P1: Status of the character ⭐ MVP

**User Story**: As Lucas, I want status that move in days (Energia, Saúde, Fadiga, Estresse) so that I see today's state and plan the week with it.

**Acceptance Criteria**:

1. The system SHALL compute Energia as 100 − 8 × the sleep debt of the last 7 nights (hours under 7 h 30 per recorded night) − 4 × max(0, debt of nights 8–14 − 5 h), clamped 0–100.
2. WHILE no v1 night is recorded among the last 7 the system SHALL report Energia as "sem dados".
3. The system SHALL compute Fadiga daily as the previous day's Fadiga × the recovery factor of the night before (0.70 good, 0.78 not good with ≥ 6 h, 0.85 under 6 h, 0.75 unrecorded; 0.05 less after a day with no session) + that day's session load / 15, clamped 0–100.
4. WHEN a day has a check-in THEN the system SHALL set that day's Fadiga, before its sessions, to the mean of the model and the reported fatigue mapped 1–7 → 0–100, and continue from it.
5. The system SHALL compute Estresse as the mean of the check-in stress ratings of the last 3 game days mapped 1–7 → 0–100, and report none when there is no check-in in them.
6. The system SHALL compute Saúde from 100 at the first week with a v1 record, per closed week: −8 for a very bad sleep week (≥ 4 recorded nights and ≤ 2 good), −6 for the second consecutive week without a workout, +3 for a good Sono week and +3 for a good Treino week, clamped 0–100.
7. The Início SHALL always show Energia and Saúde.
8. The Início SHALL show Fadiga only when it is ≥ 40 or today's reported fatigue is ≥ 5, and Estresse only when it is ≥ 50.
9. The system SHALL give each workout session a rendimento of 100% × (1.0 / 0.85 / 0.7 for Energia ≥ 70 or none / 40–69 / < 40) × (1.0 / 0.85 / 0.7 for Fadiga < 50 / 50–69 / ≥ 70) × 0.9 while Privado de sono × 1.1 while Descansado, capped at 110%, from the status of the session's day before its own load.

**Independent Test**: Seed seven 6 h nights → Energia 100 − 8 × 10.5 = 16; add one 8 h night replacing the oldest → Energia rises to 28.

---

### P1: Conditions ⭐ MVP

**User Story**: As Lucas, I want conditions (buffs and debuffs) with their origin, effect, duration and a visible way out so that a bad week shows how to recover.

**Acceptance Criteria**:

1. WHEN a session with effort ≥ 7 has ≥ 4 sets for a muscle group THEN the system SHALL set Dor muscular for that group from the session's day through the end of day +2.
2. WHEN the check-in on the last day of a Dor muscular reports soreness ≥ 5 THEN the system SHALL extend it by one day.
3. WHEN two consecutive recorded nights each last under 6 h THEN the system SHALL set Privado de sono, and SHALL end it after 2 consecutive good nights.
4. WHEN Fadiga is ≥ 70 on at least 10 of the last 14 days THEN the system SHALL set Sobrecarregado, and SHALL end it after 3 consecutive days under 50.
5. WHEN at least 6 of the last 7 nights are good THEN the system SHALL set Descansado, and SHALL keep it for 2 days after that stops holding.
6. The system SHALL report each active condition with its origin, effect, end (a date or the rule that ends it) and an exit sentence in Portuguese ("Sai com 2 boas noites seguidas.").

**Independent Test**: Seed two 5 h nights → Privado de sono with "Sai com 2 boas noites seguidas."; seed two good nights → it is gone.

---

### P1: Attributes and progress ⭐ MVP

**User Story**: As Lucas, I want attributes that move in months, measured against real rulers, with progress I can see between tiers, so that training, sleep and reading feel like a character evolving.

**Acceptance Criteria**:

1. The system SHALL compute Vigor as the mean night points × 100 / 3 over the recorded v1 nights of the last 90 days, with tiers Fraco < 35 ≤ Regular < 55 ≤ Bom < 75 ≤ Ótimo < 90 ≤ Excelente, and report "dados insuficientes" under 7 nights.
2. The system SHALL estimate a set's 1RM by Epley (total load × (1 + reps / 30); total load when reps = 1) for sets of 1 to 12 reps.
3. The system SHALL rank Força only from the four free-barbell ruler lifts, as e1RM / bodyweight against the strength-standard tiers of the player's sex, with +1% per year of age above 40; machine and dumbbell exercises SHALL count only for personal records.
4. IF bodyweight, birth date or sex is missing THEN the Ficha SHALL show the e1RMs without tier and "Complete o perfil (peso, nascimento, sexo)".
5. WHEN `registrar_vo2max` records a value with source lab, watch or cooper (a Cooper test giving the distance) THEN the system SHALL store it with its source, a Cooper distance becoming (distance − 504.9) / 44.73.
6. The system SHALL rank Resistência by the Cooper Institute ratings for the player's age and sex.
7. The system SHALL decay Força per lift by 1.5% per week beyond 3 weeks since that lift's last set, never below 75%, and Resistência by 1.5% per week beyond 2 weeks without a session after the measurement, never below 80%.
8. The system SHALL show Sabedoria as data only: total pages, pages per area of knowledge and books finished, with no score.
9. The Ficha SHALL show, per attribute with a tier, the progress bar to the next tier and the change against 30 days before.
10. The Ficha SHALL show personal records (best e1RM per exercise, per gym for non-ruler exercises; longest run of good nights; most pages in a day) with their dates.
11. The Ficha SHALL show a chart per attribute with its value at the end of each of the last 12 months.
12. The system SHALL never change a measured value (e1RM, VO2max, durations) because of a status, a condition or the rendimento.

**Independent Test**: Profile 80 kg, male, 30; supino 60 kg × 5 → e1RM 70 → ratio 0.875 → Novato, bar 25% to Intermediário.

---

### P1: Weeks, folgas and the bad week ⭐ MVP

**User Story**: As Lucas, I want each habit's week judged against its own target, folgas earned by good weeks, and a clean Sunday so that a bad week has a way out instead of a reason to quit.

**Acceptance Criteria**:

1. The system SHALL call a week good for Sono at 5 or more good nights, for Treino at N or more sessions and for Leitura at N or more reading days, N being the target in force on the week's Monday.
2. WHEN a week closes good for a habit without any folga used in it THEN the system SHALL give that habit one folga, up to 3 held.
3. WHEN `usar_folga` names a habit and a day of the current week (or of the previous week while today is Monday) THEN the system SHALL spend one folga of that habit and count that day toward that habit's goal only.
4. IF the habit has no folga, the day is outside that window, or the day already counts toward the goal THEN the system SHALL refuse with "Sem folga de <hábito> disponível.", "Folga só vale para esta semana (ou a anterior, até segunda)." or "Esse dia já conta para a meta." and spend nothing.
5. The system SHALL never let a folga of one habit count for another, nor change Energia, Fadiga, Saúde (a good week reached only through a folga earns no +3, U26) or an attribute.
6. WHILE a day has no record the system SHALL treat it as neutral: no debt, no bad night, no missed reading day.
7. WHEN a habit reaches 2, 4, 8, 12, 26 or 52 good weeks in a row THEN the system SHALL record a streak milestone for it.
8. WHEN a target is changed THEN the system SHALL judge weeks that started before the change by the old target.

**Independent Test**: Seed a week with 5 good nights → Sono folga 1; the next week, spend it on a bad night → that week counts 5 good nights but earns no folga.

---

### P1: Screens ⭐ MVP

**User Story**: As Lucas, I want a cozy pixel-art PWA with tabs Início, Ficha and Semana so that I see my character, its sheet and my week at a glance.

**Acceptance Criteria**:

1. The PWA SHALL show three tabs, Início, Ficha and Semana, and a link to Conta.
2. WHEN Lucas opens Início THEN the system SHALL show the companion in today's mood, Energia, Saúde, the shown Fadiga and Estresse, active conditions with their exit, today's records (night, check-in, workout, reading) and each habit's week progress and folgas.
3. The system SHALL render the companion as a 32×32 pixel sprite of the chosen animal (gato or cachorro) in one of the states normal, cansado, estressado, feliz, orgulhoso or descansado, scaled by whole pixels.
4. WHEN Lucas picks gato or cachorro on the Ficha THEN the system SHALL save the choice and show that animal everywhere.
5. WHEN Lucas submits the night form (night, dormiu, acordou, como acordou) THEN the system SHALL record it and return to Início showing "Noite de <dd/mm> registrada" with its points.
6. WHEN Lucas submits the check-in form (four 1–7 ratings and an answer to each "still?" question) THEN the system SHALL record it and return to Início showing "Check-in registrado".
7. WHEN Lucas opens Ficha THEN the system SHALL show Vigor, Força, Resistência and Sabedoria with tier, progress bar, 30-day change, records and the 12-month chart; Força shows its tier and each lift's ratio to bodyweight, never the bare tier position (U25).
8. WHEN Lucas opens Treino from Ficha or Início THEN the system SHALL show the routines with their exercises and targets, the recent sessions with load, effort, rendimento and sets, and per-exercise progression in the same gym.
9. WHEN Lucas opens Semana THEN the system SHALL show the current week's agenda (planned routine and wake time per day, what was done), each habit's progress against its target, the suggestions, and the weekly summary of the last closed week.
10. WHILE the game day is a Sunday the Semana SHALL lead with the summary of the week that is ending and the text "Segunda começa uma semana nova."
11. WHEN Lucas opens a week that has v0 nights THEN the Semana SHALL show them as "registro antigo" with their fiz, falhei or folga.
12. IF the API cannot be reached THEN a form SHALL show "Sem conexão — nada foi registrado." and keep its inputs and submit enabled.
13. The PWA SHALL use a pixel font for titles and numbers and a rounded readable font for body text, and show no scenery behind the companion.
14. The PWA SHALL compute no rule in the browser: every value, state, count, suggestion and mood comes from the API.

**Independent Test**: On the phone, open Início after a short night: the cat looks cansado, Energia is low with its reason, Privado de sono shows its exit; Ficha shows Força with a bar; Semana shows the agenda.

---

### P1: Claude records and reads ⭐ MVP

**User Story**: As Lucas, I want to record everything by talking to Claude and ask for the character, the sheet and the week so that the app is mainly for viewing.

**Acceptance Criteria**:

1. The Daruma MCP server SHALL offer the write tools `registrar_noite`, `registrar_checkin`, `registrar_treino`, `registrar_leitura`, `registrar_peso`, `registrar_vo2max`, `usar_folga`, `remover_registro`, `configurar_perfil`, `configurar_metas`, `cadastrar_academia`, `definir_rotina`, `planejar_semana`, `cadastrar_livro` and the read tools `ver_personagem`, `ver_ficha`, `ver_semana`, `ver_treino`, `ver_catalogo`.
2. WHEN a write tool succeeds THEN it SHALL return the structured result and a narration built from a fixed template, never free text.
3. IF a write tool is called with a token without `daruma.write` THEN the system SHALL answer 403 `insufficient_scope` and store nothing.
4. WHEN `remover_registro` names the kind and key of a night, check-in, workout, reading, weight or VO2max fact THEN the system SHALL record a removal fact, after which the record counts as absent, and keep every row.
5. WHEN `ver_catalogo` is called THEN it SHALL list every exercise with its muscle group and equipment, the ruler lifts, and every area of knowledge.
6. IF a read route (`/home`, `/sheet`, `/week`, `/training`, `/export`) is called without a token, with a token for another audience or without `daruma.read` THEN the system SHALL answer 401 `unauthenticated` or 403 respectively and return nothing.

**Independent Test**: In Claude: "treinei na Bulk, rotina A, 60 min, esforço 8: supino 10 kg 3×8, ..." → one session; "como está meu personagem?" → status, conditions and narration.

---

### P1: Keep v0's records and guarantees ⭐ MVP

**User Story**: As Lucas, I want v1 to keep every v0 record and the product's boundaries so that the upgrade loses nothing.

**Acceptance Criteria**:

1. WHEN the v1 migrations run on a database with v0 nights THEN every `night_facts` row SHALL remain with all its columns unchanged.
2. The system SHALL treat a v0 night as no record for every v1 rule, and a v1 night of the same date SHALL replace it on screen.
3. WHEN export is requested THEN the system SHALL return every Daruma fact and configuration row of the player, v0 nights included, each fact with its rules version and zone.
4. WHEN deletion is confirmed THEN the system SHALL delete every Daruma row of the player, v1 tables included, and leave findraco's data untouched.
5. Every response carrying status, conditions or attributes SHALL carry `rulesVersion` 3.
6. The build SHALL keep failing when a Daruma class depends on a findraco class or the reverse.
7. WHILE the player has ten years of nights, check-ins, workouts and readings the Início and Ficha endpoints SHALL answer under 300 ms at p95.
8. The application logs SHALL contain no fact content (times, ratings, loads, pages, titles), only metadata.

**Independent Test**: Migrate a copy holding v0 nights; export shows them; Semana of 2026-12-01 shows "registro antigo".

---

## Edge Cases

- WHEN a night and a v0 legacy fact exist for the same date THEN the v1 fact SHALL win and the legacy one SHALL not be shown for that date.
- WHEN a fact's zone differs from the player's current zone THEN the system SHALL judge its times and day in the fact's zone.
- WHEN the player has no record at all THEN Início SHALL show the companion normal, Energia "sem dados", Saúde 100, no conditions and every habit at 0 of its target.
- IF a workout names a gym that does not exist THEN the system SHALL refuse with "Academia não cadastrada: <nome>." and store nothing.
- IF a reading names a book that does not exist THEN the system SHALL refuse with "Livro não cadastrado." and store nothing.
- WHEN a removed record is corrected again with the same key THEN the newest fact SHALL be effective again.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| HAB-01 | P1: Record a night of sleep | Tasks | In Tasks |
| HAB-02 | P1: Morning check-in | Tasks | In Tasks |
| HAB-03 | P1: Record a workout | Tasks | In Tasks |
| HAB-04 | P1: Record reading | Tasks | In Tasks |
| HAB-05 | P1: Status of the character | Tasks | In Tasks |
| HAB-06 | P1: Conditions | Tasks | In Tasks |
| HAB-07 | P1: Attributes and progress | Tasks | In Tasks |
| HAB-08 | P1: Weeks, folgas and the bad week | Tasks | In Tasks |
| HAB-09 | P1: Screens | Tasks | In Tasks |
| HAB-10 | P1: Claude records and reads | Tasks | In Tasks |
| HAB-11 | P1: Keep v0's records and guarantees | Tasks | In Tasks |

**Coverage:** 11 total, 11 mapped to tasks, 0 unmapped.

---

## Sources

- `.specs/features/daruma-habitos/context.md` — decisions H1–H56 in the user's words.
- `.specs/features/daruma-v0/spec.md`, `design.md` — the live system v1 extends (D1–D16, AD-031, AD-032).
- `.specs/features/daruma-habitos/assets/sprites/` — approved sprites (normal, cansado, estressado; cat and dog) and their generator `generate.py`; the board sketches are inspiration, non-binding - user: "Quero que crie as specs, design, tasks e execute tudo até o fim. Não quero decidir nada." (unattended run; no capture binds this feature).
- Windred et al. 2024 (SRI), Buysse 2014, AASM/SRS 2015, Van Dongen 2003, Belenky 2003, Hooper & Mackinnon 1995, Foster 2001 (sRPE), Epley 1985, Cooper 1968, Cooper Institute ratings (reprinted at https://www8.garmin.com/manuals/webhelp/fenix5/EN-US/GUID-1FBCCD9E-19E1-4E4C-BD60-1793B5B97EB3.html), Strength Level standards (https://strengthlevel.com).

---

## Success Criteria

- [ ] For 4 weeks, every night, check-in, workout and reading Lucas mentions to Claude is in Daruma.
- [ ] Lucas plans at least 3 Sundays using Semana (agenda and suggestions).
- [ ] Lucas reviews the finished version and his opinions on the unattended decisions are recorded before v1.1.
