# Daruma UI review: data and copy lens

Scope: whether each number, meter, chart and label is correct for the data and readable without explanation; whether screens agree with each other; whether the app says why a value moved; tone and Portuguese. I checked the numbers against `seed-full.sql` and the rules (`Rules.CURRENT` v5, `StatusEngine`, `WeekEngine`, `AttributeEngine`, `NextLoad`, `ConditionEngine`, `Suggestions`, `HomeResponse`). Findings are ordered by importance.

---

### DATA-1: The load hint in Registrar treino uses a different kg than every other screen
- **Screens:** Registrar treino (`35-registrar-treino-vazio*.png`, `36`, `40`) against Treino → Evolução / Sessões (`32-treino-full.png`) and Ficha → Recordes (`50-ficha-full.png`).
- **What's wrong:** The hint says "Bateu 3×5 com 75 kg: sobe para 77,5 kg" for Levantamento terra. The same lift shows as "80 kg → 95 kg" in Evolução and "97,5 kg × 6" in Recordes. In the seed, 02/12 is base 20 + added 75 = **95 kg total**. `NextLoad.suggest` builds the sentence from `addedKg` ("kg além da base"), but Sessões, Evolução, Recordes, Força and the Início mood line all show total kg. Desenvolvimento has the same problem ("Mantém 22,5 kg" here, 42,5 kg everywhere else). A player who reads "sobe para 77,5 kg" and loads 77,5 kg on the bar drops 17,5 kg. This is the only place where a wrong reading leads straight to a wrong action in the gym.
- **Proposal:** Write the hint in total kg, with the plate part in brackets only when a base exists: "Bateu 3×5 com 95 kg: sobe para 97,5 kg (77,5 + barra 20)". Also say what the form fields hold, e.g. "Anilhas (kg, sem a barra de 20)" instead of "Carga (kg além da base)" (see DATA-12).
- **Impact:** high · **Effort:** S

### DATA-2: Força tier names "Iniciante" and "Novato" mean the same thing in Portuguese, but the app ranks one above the other
- **Screens:** Ficha → Força (`50-ficha-full.png`).
- **What's wrong:** `FORCA_TIERS = Sem nível, Iniciante, Novato, Intermediário…` copies Strength Level's Beginner < Novice. In pt-BR, "iniciante" and "novato" are synonyms. On screen, Agachamento at ×1,21 is "Iniciante" (the lower tier) and Supino at ×0,92 is "Novato" (the higher tier). Read naturally, the stronger relative lift looks weaker or equal. The overall "Nível geral Novato" sits above two lifts marked "Iniciante", which also looks wrong.
- **Proposal:** Use names that are clearly ordered, e.g. "Começo → Base → Intermediário → Avançado → Elite". Or add the rank: "Iniciante (1/5)", "Novato (2/5)". At minimum, each lift line should say what comes next: "Agachamento livre · Iniciante → Novato em ×1,25".
- **Impact:** high · **Effort:** S

### DATA-3: Ficha sparklines exaggerate change and show indexes the player never sees
- **Screens:** Ficha Vigor / Força / Resistência (`50-ficha-full.png`); Treino Evolução (`32-treino-full.png`).
- **What's wrong:** Each chart's y-axis starts at the series minimum. "Vigor 68,4 → 71,8" (+5%) is drawn as an empty bar jumping to a full one. "Força 2 → 2,2" looks the same and is not a number the player knows: it is the mean tier position from `Tiering.fromPosition` (2 = Novato). "VO2max 44,5 → 44,5" draws a solid full block, which reads as "max". On Treino every exercise has the same staircase, whether it gained 4 kg or 15 kg. The P2 range labels from the last review help, but the picture still says the opposite of the numbers.
- **Proposal:** Use a zero baseline for /100 values (Vigor) and a fixed band for VO2max (e.g. tier thresholds 40,5–54). For Força, chart the mean ×peso ratio or the tier name, never the index. With two months of data, show "nov 68,4 · dez 71,8" as text and draw no chart (extend the "<2 values" rule to "<3"). A flat series should say "estável".
- **Impact:** high · **Effort:** M

### DATA-4: Saúde is shown everywhere and explained nowhere
- **Screens:** Início (`18`, `30`, `43`), Semana summaries (`44`, `46`, `47`, `48`).
- **What's wrong:** Energia has a sentence under its bar, but Saúde has none. The only clue is "Saúde +3 → 98/100" or "Saúde: sem mudança (92/100)" in week summaries, with no cause. From `WeekEngine.computeSaude`, Saúde gets +3 for a good **sleep** week, +3 for a good **training** week, −8 for a very bad sleep week, −6 for a second week in a row without training, and reading never counts. In week 16/11 the player sees "Leitura 5/5 · semana boa · folga ganha" next to "Saúde: sem mudança", which feels unfair if they don't know reading doesn't count. Why it sits at 98 and not 100 (the −8 of the first seeded week) is never shown.
- **Proposal:** Add one line under the Início bar: "Sobe com semanas boas de sono e treino; cai com semanas de sono muito ruim ou duas sem treino." In the week summary, name the cause: "Saúde +3 (treino na meta) → 98/100" / "Saúde: sem mudança — sono e treino abaixo da meta".
- **Impact:** high · **Effort:** S

### DATA-5: Fadiga jumps 20 → 54 after a workout with no word about it
- **Screens:** `29/30-…apos-checkin` (no Fadiga bar), `43-inicio-final-full.png` (Fadiga 54 appears), `41-treino-apos-salvar` (no feedback).
- **What's wrong:** The night shows "Energia 73 → 76 · sono completo" and the check-in shows "Fadiga 20 · Estresse 28". Saving a workout shows nothing about status, though it is the event that moves Fadiga most: carga 512 / `loadDivisor` 15 ≈ +34, so 20 → 54, which also passes the visibility threshold of 40. The bar then appears on Início with no explanation. The context rule is that the app must not lie, and it also shouldn't leave the player guessing.
- **Proposal:** After saving, show the same pattern as the night notice: "Treino registrado · carga 512 · Fadiga 20 → 54". Under the Fadiga bar on Início add one cause line like the Energia one: "Treino de hoje (carga 512). Cai com noites boas e dias de descanso."
- **Impact:** high · **Effort:** S

### DATA-6: The check-in notice shows numbers that have no meter on the page
- **Screens:** `29-checkin-resposta-full.png`, `30-inicio-apos-checkin.png`.
- **What's wrong:** "Check-in registrado · Fadiga 20 · Estresse 28" appears above a companion card with no Fadiga or Estresse bar (hidden below 40/50, per U5/U10). The player just answered 2 and 3 on a 1–7 scale and gets 20 and 28 back, on an unstated scale and with no reason. Answering "3" and seeing "28" looks like an error.
- **Proposal:** Keep the numbers (U5) but give them a scale and a meaning: "Check-in registrado · Fadiga 20/100 e Estresse 28/100 — baixos, ficam escondidos no Início." Or phrase it as a verdict: "Fadiga baixa (20/100) · Estresse baixo (28/100)".
- **Impact:** medium · **Effort:** S

### DATA-7: "3/3 · boa" for the night is unexplained
- **Screens:** `23-noite-resposta-full.png`, `24`, `30`, `43`, Semana day detail.
- **What's wrong:** "Noite de 08/12 · 3/3 · boa". Nothing says what the three points are (duration 7–9 h, timing, regularity per `Rules.Sleep`), or that 2/3 already counts as "boa". When a night scores 2/3 "boa", the player can't tell which point was missed, so they can't act on it. "abaixo da meta" for 1/3 is also the only judgement word that isn't cozy.
- **Proposal:** Name the points where there is room (notice, day detail): "3/3 · duração ✓ horário ✓ regularidade ✓". On Início keep it short but put the missed point first: "2/3 · boa (faltou regularidade)". Change "abaixo da meta" to "noite curta" / "fora do ritmo", matching the missed point.
- **Impact:** medium · **Effort:** M

### DATA-8: The Energia sentence names a debt that has no effect
- **Screens:** Início (`18`, `23`, `30`, `43`).
- **What's wrong:** "Faltaram 3 h 25 de sono nas últimas 7 noites e 2 h 27 nas 7 antes delas." In `StatusEngine.energia`, older debt only costs Energia above `olderThresholdHours` = 5 h, so the 2 h 27 costs **0**. The full 27-point drop comes from 3 h 25 × 8. The sentence presents an irrelevant number as a cause. Also, "(2 noites sem registro contadas pela sua média)" counts last night, which the same card lists in Hoje as pending. Energia falls every morning until the night is logged, and the reason is hidden in a parenthesis.
- **Proposal:** Mention older debt only when it costs something ("…e 6 h 10 nas 7 antes delas, que também pesam"). Treat a pending last night separately: "A noite de ontem ainda não foi registrada; por enquanto conta como a sua média." Optionally give the cost: "−27 pela falta de sono".
- **Impact:** medium · **Effort:** S

### DATA-9: Two different "best sets" for the same lift on one screen (Força vs Recordes)
- **Screens:** Ficha (`50-ficha-full.png`).
- **What's wrong:** Força says "Remada curvada com barra · ×0,87 do peso, estimado de 52,5 kg × 10". Recordes, a few cards below, says "Remada curvada com barra: 52,5 kg × 11 · 07/12". Both are correct by the rules (`epleyMaxReps` = 10 drops sets above 10 reps from the e1RM; Recordes uses heaviest load then reps), but the player sees two "melhores" that don't match and suspects a bug. Barra fixa does the same ("peso do corpo + 2,5 kg × 7" against "5 kg × 6").
- **Proposal:** When the estimate skipped a better-looking set, say so once: "estimado de 52,5 kg × 10 (séries acima de 10 repetições não entram na conta)". Or show the 1RM itself, "1RM estimado 70 kg (×0,87 do peso)", so the reader stops comparing sets.
- **Impact:** medium · **Effort:** S

### DATA-10: Tier names mean different ranks on different attributes
- **Screens:** Ficha (`50-ficha-full.png`).
- **What's wrong:** Vigor uses Fraco/Regular/Bom/Ótimo/**Excelente** (5 = top). Resistência uses Fraco/Regular/Bom/**Excelente**/Superior (Excelente = 4th). Força uses a third ladder. "Bom · próximo: Ótimo" next to "Bom · próximo: Excelente" teaches the player that Ótimo and Excelente are the same step, which they are not. The percentage on the right ("84%", "12%", "25%") sits next to a /100 score and reads as the score, when it is the progress inside the tier.
- **Proposal:** Use one ladder for Vigor and Resistência (e.g. Fraco, Regular, Bom, Ótimo, Excelente on both, Cooper percentiles mapped to it). Write the percentage as progress: "84% do caminho até Ótimo".
- **Impact:** medium · **Effort:** S

### DATA-11: "rendimento 85%" and "carga 455" are unexplained jargon that read like a grade
- **Screens:** Treino → Sessões recentes (`32`, `41`, `42`).
- **What's wrong:** "61 min · esforço 6 · carga 366 · rendimento 85%". Carga is sRPE (minutes × effort) with no unit. Rendimento is a status multiplier (Energia/Fadiga/conditions, `Rules.Rendimento`), not how well the player trained, yet "rendimento 85%" on 04/12 reads like a 15% penalty on their effort. That is a quiet, clinical judgement of the kind the product wants to avoid.
- **Proposal:** Replace "rendimento" with its cause, or drop it from the list: "valeu 85% (Energia média nesse dia)". Write carga as "carga 366 (61 min × esforço 6)" the first time, or just "intensidade 366".
- **Impact:** medium · **Effort:** S

### DATA-12: Barra fixa and the loading fields: "5 kg" means "bodyweight + 5 kg"
- **Screens:** Treino Sessões (`32`), Recordes (`50`), Evolução "Barra fixa 2,5 kg → 5 kg", Registrar field "Carga (kg além da base)".
- **What's wrong:** "Barra fixa: 2 × 6 com 5 kg" and "Barra fixa: 5 kg × 6" read as a 5-kg pull-up. Ficha → Força gets it right ("peso do corpo + 2,5 kg"). The register field label "kg além da base" depends on the player knowing what "base" means for each machine (bar 20, leg press sled 40, pulley 0).
- **Proposal:** Use "+5 kg" (or "peso do corpo + 5 kg") everywhere bodyweight lifts are listed. Make the field label concrete per machine: "Anilhas (kg, sem a barra de 20)", "Carga (kg, sem o carrinho de 40)", "Carga (kg)" when base = 0.
- **Impact:** medium · **Effort:** S

### DATA-13: Conditions: "até hoje" / "Passa hoje" is ambiguous, the cause is hidden, and the grammar is off
- **Screens:** Início Condições (`18`, `30`, `43`), Check-in (`26`, `27`), Semana Sugestões (`44`).
- **What's wrong:** (a) "Evite treinar quadríceps pesado até hoje." + "Para sair: Passa hoje…" doesn't say whether training legs today is OK. The planned rotina B includes Leg press, and nothing links the two. (b) `ConditionEngine.dor` builds a cause ("Treino de 07/12 com esforço 8 e 4 séries de quadríceps.") that Início doesn't show, so the player never learns why it appeared. (c) "Ainda com dor em peito?" / "dor em quadríceps" should be "no peito" / "nos quadríceps". "Para sair: Passa hoje" has a capital after a colon and an odd subject. (d) Semana says "Evite treinar ombros até 11/12" and drops "pesado", which hardens the advice. (e) Two cards both titled "Dor muscular" only differ in the body text.
- **Proposal:** Title "Dor muscular · quadríceps". Body: "Do treino de 07/12 (esforço 8, 4 séries). Pegue leve no quadríceps hoje; amanhã já pode pesar. Some antes se você disser no check-in que passou." Question: "Ainda com dor nos quadríceps?" (keep a preposition per muscle group in the enum). Keep "pesado" in Semana.
- **Impact:** medium · **Effort:** S

### DATA-14: A missing night in a closed week shows the same "–" as "nothing expected"
- **Screens:** Semana anterior (`46`: qui 03 "–"), three back (`48`: sáb 21 "–"), current/new weeks.
- **What's wrong:** In the grid (U9), "–" means: future day, unplanned day, check-in not done, no reading, **and** a night never recorded. In the closed week 30/11, 03/12 shows "–" next to ✗ nights, so the forgotten night looks more neutral than a short one. Yet Energia charges it the mean debt and it doesn't count toward Sono 4/5. The grid also has no legend for ✓/✗/–/F/letter.
- **Proposal:** Use "?" (or "sem registro" in the day detail) for a past night with no record, and keep "–" for "nada esperado". Add a one-line legend under Agenda: "✓ feito · ✗ abaixo/faltou · ? sem registro · A/B/C planejado · F folga".
- **Impact:** medium · **Effort:** S

### DATA-15: The day detail puts this morning's wake target on the wrong row
- **Screens:** `45-semana-atual-dia-aberto-full.png`.
- **What's wrong:** Opening "qua 09" shows "rotina B / acordar 06:30 / 1 treino". The 06:30 target was this morning's, and it was already met or missed. That result ("acordou 06:40 · alvo 06:30 · 10 min depois") lives under "ter 08", because the night is keyed by the evening it started (U8). The Noite column marks ter 08 ✓ and qua 09 "–", so "how did I wake up today?" means opening yesterday.
- **Proposal:** In today's detail, show "acordou 06:40 (alvo 06:30)" from the previous night, and show "acordar amanhã 06:30" for the plan. Or label the night column header "Noite (dormiu)" so the key is explicit.
- **Impact:** low-medium · **Effort:** S

### DATA-16: Habit meters show "2 / 5" with no unit, and folgas are unexplained
- **Screens:** Início Hábitos (`18`, `43`), Semana (`44`, `46`–`48`).
- **What's wrong:** "Sono 2 / 5", "Treino 2 / 3", "Leitura 2 / 5". The units differ (boas noites, treinos, dias com leitura) and nothing says which. "Sono 4/5" in a closed week reads as 80%, when it means one good night short of the goal. "2 folgas guardadas" is game jargon: nowhere does it say a folga is earned by a good week and covers a missed day (and only through Claude's `usar_folga`).
- **Proposal:** Write units in the value: "2 de 5 boas noites", "2 de 3 treinos", "2 de 5 dias". Folga line: "2 folgas guardadas — cada uma cobre um dia que faltar".
- **Impact:** medium · **Effort:** S

### DATA-17: Four rating scales on four forms
- **Screens:** Noite "Como acordou" 1–5 (`20`), Check-in 1–7 (`27`), Esforço 0–10 (`40`).
- **What's wrong:** "Como acordou" (1–5, péssimo→ótimo) and "Qualidade do sono" (1–7, péssima→"muito bem") ask almost the same question minutes apart, on different scales. "Qualidade… muito bem" doesn't agree in grammar (a quality is "ótima", not "muito bem"). Esforço uses 0 = "leve", but CR10 0 means rest, so "leve" is about 2–3. The previous review settled the directions. This is about count and wording.
- **Proposal:** Fix the anchors now ("péssima" → "ótima", Esforço 0 "repouso" / 10 "máximo"). Then decide whether Qualidade do sono in the check-in is still needed now that the night already asks "Como acordou" (and if kept, use 1–5 for both).
- **Impact:** medium · **Effort:** S (anchors) / M (merging)

### DATA-18: The de-para proposal reads like a statement, not a question
- **Screens:** `41-treino-apos-salvar-full.png`.
- **What's wrong:** "Leg press" / "150 kg x13 em Leg press 45° (Smart Fit Paulista) ≈ 100 kg x13 aqui" with Salvar / Agora não. The ≈ presents as fact something the player is being asked to confirm. "aqui" has no referent on the Treino page (the new machine isn't named), and nothing says what saving changes (future hints). It uses "x13" while the rest of the app uses "×". The `copy.training.proposals.title` "Confirmar o de-para" is not rendered. The heading is just "Leg press".
- **Proposal:** "Equivalência de máquinas" / "Na Leg press 45° você fazia 150 kg × 13; hoje, na Leg press horizontal, 100 kg × 13. Usar isso como equivalência para as próximas sugestões?" Buttons: "Usar" / "Agora não".
- **Impact:** medium · **Effort:** S

### DATA-19: Sugestões: grammar, punctuation, and sleep is never suggested
- **Screens:** Semana (`08`, `44`).
- **What's wrong:** "Falta 1 treino para a meta: planejados sex." is plural for one day and clipped. The other variant uses ";" ("Faltam 3 treinos para a meta; dias livres qua, qui…"). Sono is at 2/5 with 5 nights left and gets no line at all, although it is the habit that feeds Energia and Saúde. Imperatives ("Evite treinar…") read as orders, not a companion's tips.
- **Proposal:** "Falta 1 treino: sexta já está planejada." / "Faltam 3 treinos: dá para encaixar em qua, qui, sex, sáb ou dom." Add a sleep line: "Faltam 3 boas noites até a meta (ainda dá: restam 5)."
- **Impact:** low-medium · **Effort:** S

### DATA-20: Exercise names are duplicated in Evolução and Máquinas
- **Screens:** Treino (`32-treino-full.png`).
- **What's wrong:** "Puxada frontal · Puxada frontal (Smart Fit Paulista)", "Remada unilateral com halter · Remada unilateral com halter (Smart Fit Paulista) · unilateral", "Leg press · Leg press 45° · base 40 kg". `progression.heading` doesn't apply the `name === exercise` dedupe that `machines.line` has.
- **Proposal:** Same rule as `machines.line`: show the machine name only when it differs ("Puxada frontal (Smart Fit Paulista)", "Leg press · 45° (Smart Fit Paulista)"). Drop "· unilateral" when the exercise is unilateral by name.
- **Impact:** low · **Effort:** S

### DATA-21: Evolução charts plot top load, not the e1RM the spec asked for, so rep gains don't show
- **Screens:** Treino Evolução (`32`).
- **What's wrong:** UIR P2 AC2 says "first and last e1RM in kg (108 kg → 120 kg)". The screen shows "Agachamento livre 60 kg → 75 kg", the top load. Going from 75 × 7 to 75 × 9 makes no visible progress. "Mantém e busca 8 repetições" weeks therefore look flat in the chart.
- **Proposal:** Either plot e1RM as specified ("1RM estimado 78 → 97,5 kg") or add reps to the label ("60 kg × 8 → 75 kg × 9"). Mark this as a spec deviation either way.
- **Impact:** low-medium · **Effort:** S

### DATA-22: Empty-state Ficha repeats "Sem nível ainda" and doesn't say how to earn a tier
- **Screens:** `07-ficha-nova-full.png`.
- **What's wrong:** Vigor and Força each show "Sem nível ainda" twice (title line and tier line). Nothing says what is needed. The rules know: Vigor needs 7 nights in 90 days, Força a ruler lift ≤ 10 reps plus a profile, and Sabedoria shows "0 páginas · 0 livros terminados".
- **Proposal:** One line per card, with the path to the tier: "Registre 7 noites para ganhar o primeiro nível de Vigor (0/7).", "Registre agachamento, supino, terra, desenvolvimento, remada ou barra fixa (até 10 repetições).", "Sabedoria cresce com cada página lida."
- **Impact:** low-medium · **Effort:** S

### DATA-23: Small copy inconsistencies
- **Screens:** various.
- **What's wrong / proposal:**
  - Mood line "Orgulhoso · Recorde em Levantamento terra: 97,5 kg × 6." has a sentence period inside a label, and Conquistas repeats it right below (`43`). Drop the final period in labels.
  - "Hoje: rotina B · Treino B - Posterior e ombros" says B twice and uses a hyphen as a dash (`18`). Use "Hoje: treino B · Posterior e ombros".
  - "Sabedoria … História: 315" (`50`). "História" is the book's area but reads as "story/history log". Use "Por área: História 315 páginas".
  - "treino: 2 semanas boas seguidas" is lowercase at line start, while habits are sentence case elsewhere (U23). Use "Treino: 2 semanas boas seguidas!".
  - "relógio, 22/11/2026" is the only date with a year (`50`). Use "relógio · 22/11".
  - Companion alt "Gatinho" vs picker "Gato" (`copy.companion.alt`).
- **Impact:** low · **Effort:** S

---

## What works

- **Energia's cause line** is the right model: a plain sentence of why the number is what it is, and an honest "(noites sem registro contadas pela sua média)" instead of pretending a forgotten night was perfect. It agrees with the code (73 = 100 − 8 × 3 h 25).
- **The night notice "Energia 73 → 76 · sono completo"** gives before → after feedback that closes the loop. Every record should get this pattern.
- **Numbers agree across screens where they share a source:** Treino 2/3 and Leitura 2/5 match on Início, Semana and the grid. Folgas (2 treino, 3 leitura) match the three good weeks in the seed. Vigor's 26 nights = 25 seeded + 08/12. VO2max Bom 12% matches Cooper 30–39 (44,0 → 48,3). Recordes and the Início mood line agree on 97,5 kg × 6.
- **Força shows its source set** ("×1,45 do peso, estimado de 97,5 kg × 6"), which makes the estimate checkable. That's rare and good. It only needs the rule exceptions stated (DATA-9).
- **The tone is mostly warm and short:** "Não deu para registrar agora. Tente de novo.", "Sem conexão — nada foi registrado." (honest), "Registrar de novo substitui." (clear consequence).
- **The week summary celebrates streaks** ("2 semanas boas seguidas") and "folga ganha" is cozy-game language. It just needs a one-time explanation.

## Bigger opportunities

1. **A "por quê?" line for every meter.** Energia has one. Saúde, Fadiga, Estresse, Vigor and each tier need the same: the cause sentence the API already half-builds (condition `reason`, sRPE, week deltas). The rule is: every number on screen can answer "why this value, and what moves it". This is the most direct application of "a realidade é a régua".
2. **One feedback pattern for every record** (night, check-in, workout, reading, weight): "<record> registrado · <meter> antes → depois · <cause>". Today only the night does it fully. The workout, which moves Fadiga most and can earn records, says nothing.
3. **One vocabulary for levels and units.** A single tier ladder (or clearly ordered names), totals in kg everywhere (plate breakdown only as a hint), "+X kg" for bodyweight lifts, units inside habit counts. A short glossary ("O que é Vigor / Fadiga / folga?") reachable from each card title would replace most of the jargon findings above.
4. **Charts that tell the truth at a glance:** a zero or tier-band baseline, e1RM instead of top load, no chart below three points, and "estável" for flat series. Ficha is where the player checks progress, so the shapes have to read honestly without the labels.
5. **Connect advice to the plan:** when a condition says "pegue leve no quadríceps" and today's routine has Leg press, say it on the routine line ("Hoje: treino B — Leg press com dor nos quadríceps: vá mais leve"), and let NextLoad's holdBack include soreness. Right now the two messages sit side by side without referring to each other.
