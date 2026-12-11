# Daruma: habit formation (discuss, not specified)

Opened 2026-12-10 from the Saúde bug (logging 2025 books dropped Saúde 100 -> 3). Draft on hold:
`../daruma-janela-registro/spec.md`.

## Goal of the app (Lucas, 2026-12-10)

"Esse app deve facilitar a consistência, incentivar os hábitos, freiar os ciclos de excesso e falta", plus the
earlier ones: an overview of life (H12), an honest mirror (H25, H49), status for weekly planning (H24).

## Core pain

Hypercompensation cycles: a bad phase, then a disciplined phase "onde tento fazer tudo de uma vez" - "Muitos
hábitos, muita exigência". What helps today: "tocar no assunto todo dia e planejar toda semana".

## Decisions so far

- **F1 - Saúde is not the habit mechanism.** "saúde não me parece um bom mecanismo pra relacionar com isso".
- **F2 - Two layers.** Facts -> levels ("como estou nesse atributo"); consistency -> habit maturity. A level says
  nothing about consistency or goals.
- **F3 - Late records always allowed, never rewarded.** "quanto mais dado melhor... ausência de evidência não é
  evidência de ausência"; "não podem trazer nenhum benefício. Não pode ser um furo pra manipular resultados." Late
  records feed levels, charts and Claude's insights; only on-time records count for maturity.
- **F4 - On-time logging is rewarded, not logging is discouraged**, through habit maturity.
- **F5 - Low friction is a requirement.** Measuring consistency needs a commitment to log on time, so logging must
  have "a melhor usabilidade possível, com baixo atrito e usando técnicas de psicologia".
- **F6 - Focus habit.** The player picks a habit to consolidate and cannot add more until it reaches a consistency
  level; depending on difficulty/discipline, more than one at the start. Other habits can still be logged, without
  the focus habit's prominence.
- **F7 - Maturity levels per habit** carry the reward for logging and the cost of not logging.
- **F8 - Maturity counts "fiz e registrei em dia".** A logged "não fiz" does not count: "Na perspectiva do hábito
  que está sendo medido, essa pergunta é bem idiota." A reward for opening the app daily (the meta-habit) may come
  later.

- **F9 - Maturity = on-time repetitions + a self-report check.** Repetitions done and logged on time move the
  habit up the stages; reaching Consolidado also asks the 4-item automaticity questionnaire (SRBAI). Lucas: "To
  gostando."

- **F10 - Starting stages, calibrated over time.** Novo 0-9, Em formação 10, Estável 30 (unlocks a new habit),
  Consolidado 66 + SRBAI (leaves the focus). Numbers live in `Rules` and are recomputed from the facts. Lucas:
  "nada nos impede de calibrar aos poucos". (Decay by "twice the interval" was dropped for F13.)
- **F11 - Weekly target stays** as the week's plan (H24): "Acho importante esse formato de meta semanal." Folga
  becomes a maturity protection (covers a miss). Saúde leaves the habits.
- **F12 - Reference frequency per catalog habit**, set by reality, not by the player's target: Sono 7/week, Treino
  2/week (open: Leitura). Reason: "se minha meta semanal pra um hábito que devia ser diário for muito baixa, to
  burlando". A lower target is allowed as a ramp and shown as below the reference; it never speeds maturity.
- **F13 - Score per reference opportunity, PROVISIONAL.** Each repetition done and logged on time +1, each missed
  reference opportunity -1; the habit grows only above half of the reference (sleep 7/7 +7, 6/7 +5, 4/7 +1, 3/7 -1;
  treino 2 +2, 1 0, 0 -2). Order of the days does not matter. Lucas proposed the 1/2 threshold ("só devia aumentar se
  > 1/2"); "Pode fechar como provisório pois ainda não to confiante."

- **F13 revision (2026-12-10, after the council), still PROVISIONAL.** Lucas: "a gente tá criando complexidade meio
  à toa. A gente já tem um mecanismo para não punir tanto a falha, que é a folga... Se o cara fica um mês sem
  praticar o hábito, realmente eu acho que ele perdeu bastante maturidade... gostaria de me basear mais na ciência do
  que em agradar o usuário." So: +1 per repetition done and logged on time (no cap: more repetitions form habits
  faster, Kaushal & Rhodes 2015), -1 per missed reference opportunity, floor 0 (automaticity has no negative), a folga
  covers a miss. Dropped: stage floors, freezing a weak week, gain cap.
- **F14 - Excess has two roots (Lucas).** (1) Real capacity - time and energy: "tentar fazer o impossível" in 24 hours;
  the answer is the agenda, showing the day's planned activities with their expected duration. (2) Cognitive load of
  forming several habits at once - to be checked against evidence. Open question: is there a "muscle memory" for
  habits (relearning a habit that was Estável faster than from zero)?

- **F14 evidence (research 2026-12-10).** Cognitive load of several habits: partly valid, not as "willpower"
  (ego depletion failed multi-lab replications: Hagger 2016 d=0.04; Vohs 2021 d=0.06). Better supported: new habits
  need weeks of deliberate attention (Lally 2010; Wood & Rünger 2016); a focal goal shields against competing goals
  (Shah et al. 2002); implementation intentions helped with 1 goal, not with 6 (Dalton & Spiller 2012,
  doi:10.1086/664500). Sequential vs simultaneous in health trials: inconclusive (James 2016). Habit "muscle memory":
  extinction inhibits, does not erase; rapid reacquisition and renewal in the same context (Bouton 2014,
  doi:10.1016/j.ypmed.2014.06.010) - strong in animals, no direct human good-habit study; past adherence is the best
  predictor of future adherence. No number for "faster relearning" can be anchored. Physiological muscle memory
  (myonuclei) is a separate, contested topic for Força.

- **F15 - What the evidence changes (Lucas agreed 2026-12-11: "Sim").** The focus habit stays (attention, goal
  shielding). Screens avoid "força de vontade". A returning habit gets a suggestion of its old context ("você
  treinava terça às 7h"), not a faster score: no multiplier, since no number can be anchored.

- **F16 - First delivery (Lucas 2026-12-11).** Maturity + focus habit: stages per habit (+1/-1, numbers in
  `Rules`), one focus habit that locks adding others until Estável, folga protects. Not yet: daily questions,
  agenda, SRBAI. Saúde is hidden from the Ficha until its own redesign ("Esconder").

- **F17 - "Em dia" = by the end of the next day (Lucas 2026-12-11).** A record whose `recorded_at` falls after the
  end of the day after the fact's day is late: it feeds levels, not maturity.
- **F18 - References: Sono 7, Leitura 7, Treino 4 per week (Lucas 2026-12-11).** Treino went from 2 to 4 (Kaushal & Rhodes 2015: >=4/week forms the gym habit; WHO 2/week is a health minimum). He: "treino com só 2 por
  semana me parece errado".
- **F19 - The focus only highlights (Lucas 2026-12-11, "Só destaque").** Other habits keep targets, logging and
  maturity; they are not highlighted and cannot become a focus until the current focus is Estável.

## Exploratory, later

- Advise rather than block many habits; "combos" / focus areas / challenges spanning several habits.
- Bets with witnesses and mandatory evidence attachments (Gym Rats style), when money or consequences are involved.

## Evidence noted (research 2026-12-10, sources verified)

- Lally et al. 2010 (doi:10.1002/ejsp.674): daily behaviour, median 66 days to plateau (18-254, upper end
  extrapolated); asymptotic curve; exercise ~1.5x slower; one missed opportunity did not matter, many misses lowered
  the plateau. Medium.
- Keller et al. 2021 (doi:10.1111/bjhp.12504): median 59 days among those who formed it; only ~23% did. Medium.
- Buyalskaya et al. 2023 PNAS (doi:10.1073/pnas.2216115120): gym habit ~4-7 months, handwashing ~2 weeks; time since
  last visit is the strongest predictor of the next. High for order of magnitude.
- Singh et al. 2024 review (doi:10.3390/healthcare12232488): medians 59-66 days, means 106-154. Low-medium.
- Kaushal & Rhodes 2015 (doi:10.1007/s10865-015-9640-7): gym habit at week 6 with >=4 sessions/week; below 4/week
  frequency did not predict habit. Low-medium. Demirci et al. 2025: 9 visits in the first 6 weeks; 2 weeks off ends
  the streak. Low.
- No study converts 66 days to a 2x/week habit; repetitions vs calendar time is not settled (66 reps at 2x/week =
  ~33 weeks, near the gym's 4-7 months - extrapolation).
- SRBAI (Gardner et al. 2012, PMC3552971): 4 items, cut-off ~2.8/5 (exploratory); repeated use has precedent.
- Lapses: no study measures how long a pause makes a good habit regress. Context change breaks habits (Wood et al.
  2005). Simultaneous vs sequential change: evidence limited (James et al. 2016).
- Context stability (Wood & Neal 2007): habit = context-response link built by repetition in a stable context.
- Gollwitzer & Sheeran 2006: implementation intentions.
