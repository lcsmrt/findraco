# Daruma UI review — UX and flow lens

Scope: task flows, navigation, hierarchy, friction, feedback, empty/loading/error states, discoverability, consistency between screens. Visual styling and copy wording only where they break a flow. Screens judged at 390×844 (one viewport ≈ 1688 px tall in the PNGs).

Ordered by importance.

---

## UX-1 — Treino is an unbounded log, not a screen
**Screens:** Treino — `32-treino-full.png`, `42-treino-proposta-dispensada-full.png`
**Problem:** The page is about 8,600 CSS px, roughly 10 phone screens, with 11 sessions on record. "Sessões recentes" prints every set of every session fully expanded. After it come about 17 "Evolução" charts, one per exercise, and then "Máquinas". The page grows by about 25 lines with each workout, so after 3 months at 3 workouts a week it will be about 40 screens long. The player cannot answer "how did my last B go?" or "is my deadlift going up?" without scrolling a long way. Máquinas, the part you open to fix a machine's base weight, sits at the very bottom. This is the tab the owner asked for most ("ver a ficha de treino", H47).
**Proposal:** Show sessions as one line each ("09/12 · B · 64 min · esforço 8 · 5 exercícios"), tap to expand, and show only the last 3–5 with "ver mais". Show Evolução as a short list of exercises with their current value and trend (75 → 77,5 kg). The chart opens on tap, with the 6 ruler lifts first. Put Rotinas and Máquinas in collapsible sections.
**Impact:** high · **Effort:** M

## UX-2 — Registering a workout is about 6 screens of repeated controls
**Screens:** Registrar treino — `35-registrar-treino-vazio.png`, `36-registrar-treino-meio-full.png`, `40-registrar-treino-pronto-full.png`
**Problem:** Routine B (5 exercises, 16 sets) makes a page of about 5,300 CSS px. Each set takes 2 rows: Feita + carga + reps, then Unilateral + "Remover série". Each exercise adds 5 full-width buttons: Adicionar série, Outra máquina, Editar máquina, Trocar exercício, Remover. Those are 25 large buttons that are rarely used, against 16 checkboxes that are the actual task. At the gym, between sets, the player has to scroll past all of them to find the next "Feita". "Remover" (the whole exercise) sits right under "Trocar exercício" and looks the same, with no undo. Unilateral is set per set, but it describes the exercise: Rosca alternada needed all 3 sets ticked by hand (`39`).
**Proposal:** Make each set one line (Feita · carga · reps). Put Unilateral on the exercise, as a default that sets can override, and remove a set with a small ✕ on its line. Keep "Adicionar série" visible. Move Outra máquina, Editar máquina, Trocar and Remover into one "⋯" menu per exercise, and add undo on Remover. Collapse an exercise once all its sets are done, and scroll to the next one.
**Impact:** high · **Effort:** M

## UX-3 — Saving a workout gives no confirmation or effect, unlike the night and the check-in
**Screens:** `41-treino-apos-salvar.png`, `42-treino-proposta-dispensada.png`, compare `23-noite-resposta.png`, `29-checkin-resposta.png`
**Problem:** The night and the check-in return to Início with a success notice that shows their effect (Energia 73 → 76, Fadiga, Estresse). That rule was set in the last review: "each record answers with its effect". The workout, which is the largest record, lands on Treino with nothing saying it was saved. The only thing shown is a machine-equivalence question, which reads as if more work is needed. If "Agora não" is pressed, or no proposal exists, the player sees only the static Rotinas panel. The new session sits below the fold. The real effects are only visible elsewhere: Treino 2/3, Fadiga 54, a new Dor muscular for ombros, a new record that makes the companion "Orgulhoso" (`43`).
**Proposal:** After saving, go back to where the flow started (Início when it began from Hoje). Show a success notice: "Treino B registrado · semana 2/3 · Fadiga 54 · Recorde em Levantamento terra 97,5 kg × 6". Show the equivalence proposal below the notice or as a second step.
**Impact:** high · **Effort:** S–M (the API already returns proposals; the effect needs a feedback payload like `RecordFeedbackService`)

## UX-4 — The morning takes two separate trips, and the second task is pushed out of view
**Screens:** `19-noite-vazia.png` → `23-noite-resposta.png` → `26-checkin-vazio.png` → `29-checkin-resposta.png`
**Problem:** Night and check-in are both morning records (H38 treats the check-in as part of "como acordou"). They are still two separate forms, each ending on Início. After the night is saved, the notice moves the companion down, and "Fazer o check-in" ends up at the bottom edge of the screen (`23`). The next obvious task is half hidden at the moment the player is most willing to do it. Sleep is also rated twice within a minute: "Como acordou" 1–5, then "Qualidade do sono" 1–7.
**Proposal:** After the night saves, open the check-in directly. Show the night's notice at the top of the check-in, and add "Pular" to stop there. Later (see Bigger opportunities) a single "Manhã" flow. Whether the double sleep rating stays is a product decision. At minimum, the check-in should show the "Como acordou" just given, so the two answers can be compared.
**Impact:** high · **Effort:** S (chaining) / M (merged flow)

## UX-5 — Reading, a 5-day-a-week habit, cannot be recorded or reached from the app
**Screens:** Início `18-inicio-populado-full.png`, `43-inicio-final-full.png`; Ficha `50-ficha-full.png`
**Problem:** "0 páginas lidas hoje" is plain text with no chevron or link. The web client has no reading or book endpoint at all. Leitura has the highest weekly target (5) and is the only habit with no in-app path. Every other daily record (night, check-in, workout) has one. In Hoje, it is the only line that is not an action, so the Leitura bar can only be moved by opening Claude. Sabedoria on the Ficha does not show the current book or how far into it the player is ("315 páginas · 0 livros terminados").
**Proposal:** Make the Hoje row open a small form: current book preselected, a pages field, and Registrar. Show the current book with its progress (p. 315 of 498) on Sabedoria. Adding a new book can stay with Claude.
**Impact:** high · **Effort:** M (new endpoint + form)

## UX-6 — Hoje's workout row opens the wrong place, and has no shortcut on days without a routine
**Screens:** `18-inicio-populado.png`, `06-inicio-novo.png`, `43-inicio-final.png`
**Problem:** The large tap area "Hoje: rotina B ›" opens the Treino overview (the long page from UX-1). The small underlined "Registrar treino" under it opens the form with B prefilled. The main target leads to the less useful place. On a day with no routine, the row reads "0 treinos hoje ›" and has no register link, so recording an unplanned workout takes 3 taps and a scroll (row → Treino → Registrar treino → choose routine). The other done rows ("Noite ✓", "Check-in feito ✓") send the row and its "Corrigir" link to the same place, which doubles the targets.
**Proposal:** Make the row itself open the register form: with the planned routine, without one, or with an empty routine. When the workout is done, the row opens that session. Remove the duplicate "Corrigir" link wherever it goes to the same place as its row, and let the row say "Corrigir" on its own.
**Impact:** medium · **Effort:** S

## UX-7 — Many things exist only through Claude, and the app never says so (and once contradicts itself)
**Screens:** `09-treino-novo.png`, `10-registrar-treino-novo.png`, `11-registrar-treino-nova-academia.png`, `44-semana-atual.png`, `18-inicio-populado-full.png`
**Problem:** The app has no in-app path for: routines, the week plan (`planejar_semana`), books and reading, using a folga, and deleting a record. The app shows the results of these tools ("2 folgas guardadas", the "C" planned on Friday, "rotina B") but gives no hint of how to change them. The one hint that exists contradicts the app: Treino's empty state says "Cadastre academia e rotina conversando com o Claude", while the register form under it has a working "Nova academia" button (`11`). A new player is shown a red "Registrar treino" primary above an empty state that says to set things up elsewhere first.
**Proposal:** Wherever a value can only be changed through Claude, show one small line where the value is displayed, for example under Rotinas: "Para mudar rotinas, peça ao Claude: 'mude a rotina B'". Do the same for the plan on Semana, folgas, and books. Fix the empty state to say that a gym can be added here and a routine with Claude. With no routine, change the primary to "Registrar treino livre", so it stops promising something that needs setup first.
**Impact:** medium · **Effort:** S

## UX-8 — A saved workout cannot be corrected or deleted in the app
**Screens:** `42-treino-proposta-dispensada-full.png` (sessions have no action), compare `25-noite-registrada.png`, `31-checkin-feito.png`
**Problem:** The night and the check-in both offer "Corrigir". A session, the record with the most fields and the most chances for a typo (a load of 775 instead of 77,5), has no edit or delete. Records, Força tiers, Fadiga and the habit count all read from it. A wrong record makes the game lie until the player asks Claude to `remover_registro`.
**Proposal:** Tapping a session opens it in the register form, prefilled, with Salvar (replaces) and Apagar (with confirmation).
**Impact:** medium · **Effort:** M

## UX-9 — Semana: "missing" and "not applicable" look the same, and a missing day cannot be filled from it
**Screens:** `46-semana-anterior-full.png`, `48-semana-tres-atras-full.png`, `44-semana-atual-full.png`
**Problem:** The missing night of 03/12 shows "–". So does a check-in on 30/11, a rest day's Treino, and every future day. A gap the player could still fill (H48: records can be made retroactively, and an unrecorded night is charged at the average debt, U3) looks identical to "nothing expected". Semana is where the player finds the gap, but it offers no way to fill it. Doing it means going Início → Noite → "outra noite" → date picker, about 5 taps, with no link back to the day.
**Proposal:** On past days, mark a missing night or check-in differently from "not applicable" (for example an empty box "□" against "·"). In a past day's expanded detail, show "Registrar noite de 03/12" linking to `/noite?data=2026-12-03`, and do the same for the check-in.
**Impact:** medium · **Effort:** S–M

## UX-10 — Semana: today is not marked, and today's "Noite –" contradicts Início
**Screens:** `44-semana-atual.png`, `45-semana-atual-dia-aberto.png`, `43-inicio-final.png`
**Problem:** Nothing marks the current day in the grid. After the night of 08→09 is recorded, Início says "Noite de 08/12 ✓", but Semana's row "qua 09" shows Noite "–", because the night is filed under the evening it started. Looking at today, the player reads "the night is not recorded". The open detail of qua 09 ("rotina B · acordar 06:30 · 1 treino") repeats the grid. It omits the one thing the player wants that morning: how the night that ended today went (woke 06:40 against a target of 06:30).
**Proposal:** Highlight today's row. Either mark "Noite" by the morning the player woke, or label the column "Noite (dormiu)". In the day detail, show the night that ended that morning ("08→09 · 7 h 35 · acordou 06:40, alvo 06:30 · 10 min depois"). Drop detail lines that only repeat the grid marks.
**Impact:** medium · **Effort:** S

## UX-11 — After the check-in, the numbers it reported disappear
**Screens:** `29-checkin-resposta.png`, `30-inicio-apos-checkin-full.png`
**Problem:** The check-in notice says "Fadiga 20 · Estresse 28", with no scale or direction and no before → after (the night notice has one: "Energia 73 → 76"). Under U10, both bars are hidden on Início below 50, so the player cannot find what those numbers belong to. On the next visit they are gone completely. The check-in is the daily record with the least visible effect, which was the original complaint ("o check-in não devolve nada").
**Proposal:** Write the notice like the night's: "Fadiga 31 → 20 · Estresse 35 → 28 (baixo)". Keep those two bars on Início for the rest of the day after a check-in, even below the U10 threshold.
**Impact:** medium · **Effort:** S

## UX-12 — On Início, the companion pushes the day's tasks down, and Conquistas repeats the mood
**Screens:** `18-inicio-populado-full.png`, `23-noite-resposta.png`, `43-inicio-final-full.png`
**Problem:** The companion panel (sprite, mood, Energia with a 3-line explanation, Saúde, sometimes Fadiga) takes the top half of the screen. "Hoje" starts at about 52% of the viewport, and with a notice present only one Hoje row is visible (`23`). The Energia explanation ("Faltaram 3 h 25 … (2 noites sem registro contadas pela sua média)") is shown in full every visit, though it is only needed when the player asks why. "Conquistas" at the bottom repeats the mood line ("Recorde em Levantamento terra" appears twice), and "Hábitos da semana" repeats Semana.
**Proposal:** Collapse the Energia explanation behind the value (tap "73/100" or a "por quê?" link). While Hoje still has open tasks, show the companion smaller. Move the record line out of the mood caption into the notice or Conquistas, not both. The companion stays first and stays the identity. Only its height changes.
**Impact:** medium · **Effort:** S

## UX-13 — "Outra máquina" opens at the bottom of the page, far from its exercise
**Screens:** `37-registrar-treino-outra-maquina.png`
**Problem:** Tapping "Outra máquina" on Leg press (the 4th exercise) opens the create form below "Salvar treino" and "Descartar", several screens away from where it was tapped. The player loses their place and has to scroll back to Leg press. "Trocar exercício" opens in place (`38`), so the two similar actions behave differently.
**Proposal:** Open the machine form in place under the exercise, as Trocar does, or in a bottom sheet. After "Criar máquina", return focus to that exercise's first set.
**Impact:** medium · **Effort:** S

## UX-14 — Workout minutes are typed by hand, and the form already knows roughly when the workout started
**Screens:** `39-registrar-treino-validacao.png`, `40-registrar-treino-pronto.png`
**Problem:** Minutos is empty and required. It is the last thing asked, when the player is tired, and the validation catches it only after Salvar. The draft is already saved on the device when the first set is ticked (`workoutDraft.ts`), so the app has a start time.
**Proposal:** Store the time of the first "Feita" in the draft, and fill Minutos as now − start (editable) when the last set is ticked or at Salvar. Leave the field empty for a retroactive date.
**Impact:** medium · **Effort:** S

## UX-15 — Ficha order puts a one-time setting second and the training entry last
**Screens:** `50-ficha-full.png`, `07-ficha-nova-full.png`
**Problem:** The animal picker (chosen once) is the second panel. The way into Treino ("Abrir o treino") is the very last panel, after about 5 screens that include a "Recordes" list of 18 lines that will keep growing. Força lists its lifts, but they do not lead to that lift's history or chart.
**Proposal:** Move the companion picker to Conta, or open it by tapping the companion. Put the Treino link on the Força panel ("ver treino"). Collapse Recordes to the latest 5 with "ver todos", and make each Força lift row open its chart.
**Impact:** medium · **Effort:** S

## UX-16 — Empty attributes do not say what fills them
**Screens:** `07-ficha-nova-full.png`, `12-perfil-novo-full.png`
**Problem:** A new player sees "Sem nível ainda" twice per panel over an empty bar on Vigor, Força and Resistência. Nothing says what is needed: Vigor needs recorded nights, Força needs bodyweight + sex + age and a barbell lift, Resistência needs a VO2max in Perfil. Only the top "Complete o perfil" link points somewhere. That conflicts with the "visible exit" principle (H49) the conditions already follow ("Para sair: …").
**Proposal:** Show one line per empty attribute with its unlock and a link: "Registre noites para medir o Vigor →", "Registre um VO2max no Perfil →", "Faça um dos 6 levantamentos livres para ter nível de Força".
**Impact:** medium · **Effort:** S

## UX-17 — Weight and VO2max, which are recurring records, are buried in Conta → Perfil
**Screens:** `53-perfil-full.png`, `54-perfil-peso-salvo.png`, `56-conta.png`
**Problem:** Body weight drives the Força ratios ("×1,21 do peso"), but it is recorded only at Conta tab → Abrir o perfil → Peso: 2 taps plus a form, under a tab named for account settings. Perfil mixes settings that rarely change (nascimento, sexo, metas, horários de acordar) with dated measurements (peso, VO2max), and has 4 separate save buttons. A weight of 80,9 kg was last recorded on 08/12. Nothing tells the player when Força is computed on a stale weight.
**Proposal:** Put a "Peso: 80,9 kg · 08/12 · atualizar" line on Força and a "VO2max … · atualizar" line on Resistência in the Ficha, both opening the same small form. Perfil keeps the settings.
**Impact:** low–medium · **Effort:** S

## UX-18 — The Início load error blames the connection for any failure
**Screens:** `17-inicio-erro.png`, `05-sessao-erro.png`
**Problem:** A server 500 shows "Não deu para carregar. Verifique a conexão.", so the player is sent to check a Wi-Fi that works. The app must not lie, and this is the one screen where it is wrong about cause. The error view also replaces the whole page, companion included. The tabs still work, so this is a dead end only in feel.
**Proposal:** Tell offline (fetch failed or navigator offline: "Sem conexão") apart from server failure ("O Daruma está com problema; tente de novo em instantes"). Keep the companion (normal sprite) above the retry, so the screen still feels like the game.
**Impact:** low–medium · **Effort:** S

## UX-19 — Navigation context breaks when Treino is entered from Início
**Screens:** `35-registrar-treino-vazio.png`, `41-treino-apos-salvar.png`
**Problem:** Treino is a child of Ficha (`activeTab.ts`: `/treino` → Ficha). Started from Início's Hoje, the Ficha tab lights up, the form's back link says "Voltar para Treino", and after saving the player is on Treino with "Voltar para Ficha". A flow that began at Início never returns there, and Início is where the workout's effect would show (UX-3).
**Proposal:** Pass the origin (`?de=inicio` or router state). Use it for the back link and the post-save destination. Keep the parent tab lit by origin.
**Impact:** low–medium · **Effort:** S

## UX-20 — Correcting the check-in drops the "Ainda?" answers
**Screens:** `31-checkin-feito.png` vs `28-checkin-validacao-full.png`
**Problem:** The corrected form shows the 4 ratings but not today's "Ainda com dor em peito / quadríceps?" answers. A wrong "Não" (which clears the condition) cannot be reverted where it was given. The player has to wait for a new check-in, or ask Claude.
**Proposal:** In correction mode, show today's Ainda? questions with their recorded answers so they can be changed.
**Impact:** low · **Effort:** S–M (depends on whether a cleared condition can be restored)

## UX-21 — Conditions repeat the same title and appear in two places
**Screens:** `18-inicio-populado-full.png`, `43-inicio-final-full.png`, `44-semana-atual-full.png`
**Problem:** Two soreness conditions appear as two blocks with the same heading "Dor muscular". The muscle group, which is the part that matters, is buried in the sentence. Semana's Sugestões repeat the same avoid-lines, so one fact shows on two tabs in two phrasings.
**Proposal:** Put the area in the title ("Dor muscular · ombros — até 11/12"), with the exit line under it. On Semana, link to the conditions or keep only the planning-relevant line ("Sex (C): evite ombros pesado — dor até 11/12"), tied to the planned day.
**Impact:** low · **Effort:** S

---

## What works (keep)

- **Night form prefill and live duration** (`19`, `20`): the times come in prefilled from the last night and the wake target, and the duration updates as times change. A typical morning is one rating tap plus Registrar. "outra noite" keeps the date out of the way.
- **Already recorded → Corrigir** for the night and the check-in (`25`, `31`): the form is reused, the existing values are shown, and the screen says it will replace them.
- **Record notices with before → after** for the night (`23`): "Energia 73 → 76 · sono completo". This is the model the workout and the check-in should follow.
- **Offline save errors keep the input** (`22`): "Sem conexão — nada foi registrado." is honest, and nothing is lost.
- **Workout draft kept on the device** with a stable idempotency key: a reload or a lost signal at the gym does not lose the session, and a second save cannot duplicate it.
- **Routine prefilled with last loads and the next-load hint** (`35`): "Bateu 3×5 com 75 kg: sobe para 77,5 kg" is exactly the coaching that belongs on the form.
- **The machine-equivalence proposal** (`41`), shown once after a swap and dismissible.
- **Conditions with a visible exit** ("Para sair: passa em 11/12, ou quando você disser no check-in que a dor passou"), plus the matching "Ainda?" question in the check-in. The loop is clear.
- **Semana's grid** with prev/next weeks and closed-week summaries in their own colour (`46`). The week is readable at a glance.
- **Validation messages beside each field** (`14`, `28`, `39`, `55`), and a primary button that never disables silently.
- **Tab highlighting for child screens**, and a deliberate, typed confirmation for deleting data (`57`).

## Bigger opportunities

1. **A "Manhã" flow.** One sequence (night → check-in with the Ainda? questions → "hoje: rotina B, evite ombros") ending on Início with one combined notice. This turns the daily habit into about 6 taps and gives a single morning payoff. *Trade-off:* a fixed sequence feels heavy on mornings when only one part is wanted, and it duplicates what Claude already does conversationally. It needs "Pular" at each step, and the separate forms stay for corrections.
2. **Gym mode for the register.** One exercise per screen with big Feita buttons, a rest timer started by each Feita, and minutes and effort asked automatically at the end. This matches how the screen is used: phone in hand between sets. *Trade-off:* a second UI for the same data, more state to keep in the draft, and harder retroactive entry (which keeps the list form).
3. **Sunday planning in the app** (H24). On next week's Semana (`49`), let the player tap a day to set or move a routine, next to the current Fadiga, conditions and wake targets. Planning is the decision the status bars exist to inform, and today it can only happen through Claude, away from the numbers. *Trade-off:* it opens the first in-app write for plans, which the owner deliberately kept with Claude (H47). Start with "mover rotina para outro dia" only.
4. **"Why" drill-downs from every number.** Tapping Energia lists the 14 nights it used, marking those counted by the average. Tapping a Força tier shows the lift's sets. Tapping Saúde shows which week cost what. This turns "the app must not lie" into "the app shows its work", and lets the long explanations leave Início (UX-12). *Trade-off:* more screens to keep consistent with rule changes (every Rules version must keep the breakdown honest).
5. **Gentle reminders** (deferred idea in context.md): one push in the morning if the night is missing, and one in the evening if Leitura is open and the week needs it. *Trade-off:* iOS PWA push requires the app to be installed to the home screen and adds a nagging surface. The owner named it "aquela chatisse", so it should be opt-in and limited to one per day.
