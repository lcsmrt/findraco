# Daruma: habits catalog (discuss, not specified)

Next Daruma feature after v0, together with `daruma-visual` (the screen's hierarchy depends on what it shows).

## Trigger (2026-12-05)

Lucas, after testing v0: "o próprio sono ta me incomodando... os hábitos vão ser fixos? E se a pessoa não quiser
acompanhar sono? E se quiser cadastrar os hábitos que vai seguir? ... E a meta de horário, deve ser fixa? Por que
não inputa o horário ao invés de só falar se fez? Por que tem um botão 'mudar' gigante na tela...?"

Root: v0 treats sleep as a system rule (one hard-coded habit, `CHECK (habit = 'sleep')`, binary fiz/falhei).

## Decisions

- **H1 — Catalog of habits (option C).** The player picks which habits to follow from a list the system curates;
  following sleep is optional. Each catalog item can have its own record type (time, sets/load, pages…) and visuals.
  User: "Pra mim C tem um pouco mais de sentido, desde que tenha opções diversas"; "Bora de C, acho melhor, ir
  pensando em cada hábito e tal."
  - Build the catalog as data (a habit definition row: name, measure type, target, XP rule), not code, so
    player-created habits (options A/B) can open later without migrating records. The reverse (free → catalog) is
    the expensive direction.
  - XP rules stay the system's (D4), whatever the habit, so no habit can be farmed.
  - Few well-designed habits first (3–5), grow one at a time.

- **H2 — First catalog: Sono, Treino, Leitura** (2026-12-05, chosen from Sono/Treino/Leitura/Alimentação).
- **H3 — Sono records the time you went to bed** (e.g. 23h42); the system compares it with the target and decides fiz/falhei. Chosen over two times (celular fora + cama) and plain fiz/falhei.
- **H4 — The player sets the bedtime target** when following Sono and can change it later; XP rules stay the system's. Chosen over a catalog-fixed target and a bounded range.
- **H5 — Treino records trained yes/no plus the type** (musculação, corrida…); the target is N workouts per week. Sheets, sets and load come later. Chosen over duration, full sheet and plain yes/no.
- **H6 — Leitura records read yes/no per day**; target N days per week. Chosen over minutes, pages and book + current page.
- **H7 — One level for the character**: every habit adds XP to the same level. Chosen over level per area and per habit.
- **H8 — No weekly bonus**: XP is +10 per day done; the weekly target only shows progress. Reason: with player-chosen targets a fixed +30 could be farmed with target 1. Chosen over bonus = 6 × target and +30 with a minimum target.
- **H9 — HP follows the habit's rhythm**: a daily habit (Sono) costs HP per day failed; a weekly habit (Treino, Leitura) costs HP when its week closes below target. User: "Hábito diário = hp diário, hábito semanal = hp semanal, não?"
  - Proposed numbers (to confirm): daily −15 per failed day in the last 7 (as v0); weekly −15 per day short of the target, counted during the following week.

## Revision 2026-12-06 (design phase, product only)

User: "o jogo é meu. Esquece outros jogadores... EU sou o cliente"; "hábito tem que ser via catálogo mesmo, sem isso de
criar pelo app. Se eu quiser controlar algo novo, a gente coda. Cada área tem que ser bem trabalhada. Isso não é só um
app de controlar hábitos, é um overview da vida... Saúde, sucesso financeiro, objetivos, vida social, tudo."

- **H10 — Single player, Lucas is the client.** Drops multi-user and anti-farming concerns from design.
- **H11 — Catalog only, coded.** No habit creation in the app, now or later (supersedes the "open to A/B later" note in H1).
- **H12 — Life overview.** Areas: health, financial success, goals, social life; each area designed in depth.
- **H3 revoked.** Bedtime alone says nothing about duration or quality ("Posso ir dormir 22:30 e acordar 02:30, o app
  não sabe"); what Sono measures is open again.
- **H13 — No bonus, no pause; folga only, like Duolingo's streak freeze.** Earned by doing well; each habit has its own
  (a sleep folga does not cover treino). How it is earned and the cap are open.
- **H14 — Sono records three things:** what time the lights went out, what time you woke, and "como acordei" (1–5).
  From the two times come duration, regularity and timing; the rating covers satisfaction/alertness. Grounded in
  Buysse 2014 (RU-SATED), AASM/SRS 2015 (7 h or more) and Windred et al. 2024 (regularity predicts mortality better
  than duration, UK Biobank). Efficiency left out (needs a device). "Que horas apagou", not "deitou": self-report
  overestimates sleep.
- **H15 — Sono records sleep time, wake time and "como acordei".** Duration, regularity (bed and wake within 30 min
  of his times; fixed wake time per CBT-I) and timing assess the night. "Como acordei" neither scores nor punishes:
  it is insight ("é algo que ta fora do meu controle"). Supersedes the target-bedtime idea (H4).
- **H16 — No loose XP.** "Virar xp de forma solta não me agrada, e tem que parecer uma 'tarefa' ou 'hábito' que está
  sendo evoluído." Records feed the character: status that move in days (e.g. energy) and attributes that move in
  months (perennial). History serves future insights.
- **H17 — Things affect each other.** "de dormir mal a semana toda, afeta a energia / stamina dele, e gera algum tipo de
  alerta"; "sono se relaciona com treino que se relaciona com alimentação futuramente". Sketch on the board (section
  Personagem): Sono → Vigor and Energia; Treino → Força and Recuperação; Leitura → Sabedoria; Energia → Recuperação →
  alert. Names are placeholders.
- **H18 — No level for now.** Idea kept for later: level as a brake on overload. "Eu tenho mania de querer fazer muito
  de uma vez e desistir... só subiria de nível depois de consolidar um hábito, e ai poderia colocar mais um. O nível
  poderia desbloquear coisas novas no jogo também, mas temos que pensar depois." Matches the v0 roadmap's habit
  lifecycle (foco → consolidando → manutenção). Evidence to use then: habit automaticity took a median of 66 days,
  range 18–254 (Lally et al. 2010).
- **Level (before H18): open.** "Subir de nível também precisa ter algum significado... O que muda no jogo? Será que faz sentido
  isso agora? Pra mim os atributos e status do personagem são mais importantes."
- **H19 — Effects are many-to-many, not 1:1.** "as ações devem ser afetadas por vários atributos, não só 1:1". Gains
  from training scale with Energia and the readiness status; weeks of hard training without rest can lower Força and
  Resistência (overreaching). Board: matrix "Quem afeta o quê".
- **H20 — Attributes need a real-world reference.** "o que é muito de força e o que é pouco? Qual o referencial?"
  Proposal: Força vs strength standards by bodyweight/age/sex; Resistência vs VO2max percentiles (ACSM/Cooper);
  Vigor vs the sleep-health score; Sabedoria has no norm (open).
- **H21 — A health bar (HP)** that drops with very bad habits over weeks (sleeping badly, smoking, eating badly).
- **H22 — The readiness status is "Fadiga"** (rises with training, falls with rest). User: "Quando treinamos isso gera
  fadiga muscular, e o descanso recupera."
- **H23 — Conditions (tags):** each thing can create a condition with origin, effect and duration (buffs and debuffs),
  e.g. treino → dor muscular that weighs on other activities; little sleep → a debuff. "Não precisamos pensar em tudo
  agora, só na estrutura."
- **H24 — Status serve weekly planning.** "toda semana eu planejo a semana seguinte... Imagine um domingo em que meu
  personagem ta com fadiga alta, não vou colocar um treino pra segunda... e vou priorizar mais sono."
- **H25 — Stay anchored in reality.** His fear: "ficar travado nos status do personagem e isso acabar divergindo da
  realidade." Proposal: status and conditions are the game's guess; what he reports wins (quick body check-in confirms
  or clears conditions); everything shows why. Basis: Saw et al. 2016 (subjective self-report tracks training load
  better than common objective measures).
- **Structure test on other areas (2026-12-07, proposal, board section "Teste da estrutura").** Finanças (status
  Fôlego do mês, conditions Mês apertado / Fatura pesada, attribute Prosperidade vs emergency-reserve months and savings
  rate) and Vida social (status Conexão, condition Isolado, attribute Vínculos; Holt-Lunstad 2010) fit. Objetivos do
  not fit as an attribute: they become **Missões** (milestones, deadline, requirements on attributes and habits;
  Gollwitzer & Sheeran 2006). A cross-area mental status is missing: **Estresse**. Accepted 2026-12-07: **H26 — Missões** and **H27 — Estresse** enter the structure. User: "O stress eu tava sentindo falta mesmo... Com certeza eu topo".
- **H28 — The companion is a small animal** (cozy, expressive). Candidates sketched on the board: coala, cachorro,
  gatinho, raposa, guaxinim (his list). Skins later ("Quero que tenha skins futuramente"). The name "Daruma" will
  probably change.
- **H29 — Aesthetic: pixel art** (cozy fantasy). User: "Eu gostaria de pixel art, por mais que seja um pouco mais
  difícil de dar expressividade." Direction on the board: 32×32 sprites with big heads; emotion through body and
  emotes over the head (zzz = low Energia, cloud = high Estresse, sweat drop); pixel font for titles and numbers,
  readable rounded font for running text. First test: gatinho and cachorro in three states (tranquilo, cansado,
  estressado) plus a draft palette.
- **H30 — The player picks the animal** (gatinho or cachorro for now): "gostei de ambos e poderia ter a opção de
  escolher." "Cansado" redrawn as tired, not asleep (heavy lids, eye bags, slumped head, low-battery emote); 48×48
  version drawn next to 32×32 for comparison. **32×32 chosen** ("32x32 ficou melhor").
- **H31 — No scenery.** Only the companion and pixel-style panels; focus on the character sheet (chosen over a cozy
  room, a village, and room + map). First screen sketches on the board: Início, Registrar a noite, Ficha, Domingo.
- **H32 — Only Energia and Saúde (HP) are always on screen**; other bars (Fadiga, Estresse…) appear only when they
  matter. User: "Algumas barras só devem aparecer quando for pertinente, senão vai ficar poluído rápido. As principais
  são energia e saúde (hp)." Rest of the four screens accepted.
- **H33 — No Missões in the first version.** "Não acho que seja necessário na primeira versão." Kept in the design
  as a later idea (H26); the Missões tab leaves the screens (tabs: Início, Ficha, Semana).
- **H34 — Folga:** about 1 per good week ("temos que pensar"); hold at least 3; when level returns it can raise the
  cap ("fica uma opção pra quando esse mecanismo entrar").
- **H35 — Wake time counts on weekends too,** with a larger tolerance (proposal: 1 h instead of 30 min).
- **H36 — The player sets each target.** "uai, tem que ser a pessoa, não?" Treino's N = workouts per week. Leitura may
  move to pages read (he suggested it; open, would change H6).
- **H37 — Claude's role accepted:** record by talking ("dormi 23h40, acordei 7h, acordei bem") and ask for the Sunday
  summary.
- **H38 — Morning body check-in accepted:** four 1–7 ratings (sleep quality, stress, fatigue, muscle soreness; Hooper &
  Mackinnon 1995) with "como acordou"; it corrects the status ("já verificando os status"). Active conditions get one
  daily "still?" question.
- **H39 — Treino gets the full workout sheet, early:** exercise, load, sets, reps. "Quero a ficha de treino no app o
  quanto antes." Supersedes the yes/no + type of H5.
- **H40 — Leitura records book (with genre or difficulty) and pages read.** Target starts at "at least one page a day,
  N days a week" and can rise later. Supersedes H6. "quero me aprofundar pra ter mais informação e gerar mais insight."
- **H41 — Workout sheet = planned routine (A, B, C) as the base, swap or add on the spot** ("tem vez que a máquina pode
  estar ocupada, academia muito cheia"). Load depends on gym and equipment ("Na bulk só consigo 5 kg de cada lado no
  supino pois a barra é muito pesada, já na bernal consigo 10 kg"): each gym keeps its bar and machine weights and
  progression compares like with like. Later: app and Claude suggest increments from status and history; Gympass
  (Wellhub) integration ("Seria muito top").
- **H41 — Workout sheet = planned routine (A, B, C) as the base, swap or add on the spot** ("tem vez que a máquina pode
  estar ocupada, academia muito cheia"). Load depends on gym and equipment ("Na bulk só consigo 5 kg de cada lado no
  supino pois a barra é muito pesada, já na bernal consigo 10 kg"): each gym keeps its bar and machine weights and
  progression compares like with like. Later: app and Claude suggest increments from status and history; Gympass
  (Wellhub) integration ("Seria muito top").
- **H42 — Exercises come only from a catalog** (each with its muscle group), like habits: a new exercise is coded.
- **H43 — Good week = the habit hits its own weekly target:** Sono 5+ good nights; Treino the N workouts; Leitura the
  N days. Each good week gives that habit 1 folga, holding up to 3 (completes H34).
- **Council review 2026-12-07** (pré-mortem, capacidade real, cientista comportamental, game designer): structure
  approved by all; concerns on daily logging load, everything on at once, missing days, sleep calibration, no positive
  short-term reward. His answers:
  - **H44 — Everything on in v1** (three habits, full workout sheet, daily check-in). "Quero registrar tudo isso na v1.
    To mais disciplinado nos registros... Essa semana registrei tudo, inclusive treinos." Rejects using his past logs
    as the measure.
  - **H45 — Daily check-in stays daily** for now.
  - **H46 — No calibration to his habits.** "A realidade não é adaptada pra comportar meus hábitos ruins. Se o bixinho
    nasceria doente, isso significa que eu to fazendo merda na vida real." Rules keep the science-based references.
  - **H47 — Daruma is the structured-data system; Claude records, the app shows.** "Por mim posso registrar tudo pelo
    claude e só visualizar no app." What raifu lacked: structured, queryable data and visuals ("ver a ficha de treino,
    ver a agenda da semana"). Whether Daruma replaces raifu's logs is open (he is unsure). New visual need: the week's
    agenda.
  - **H48 — A day without a record is neutral, and records can be made retroactively.** "infelizmente sim... não vejo
    outra forma inicialmente."
  - **Open, must be designed before moving on:** what happens in a bad week ("é uma lacuna que precisamos pensar antes
    de seguir"). Related council points not yet answered: positive reactions for the companion, a Sunday that
    celebrates progress, intermediate progress on attributes; "what he reports wins" should not override sleep
    duration (Van Dongen); VO2max needs a real measurement; strength tables assume free barbell; the 30-min regularity
    rule is a heuristic, not Windred's SRI.
- **H49 — Bad week: visible exit, Sunday fresh start, positive reactions; no damage floor.** Each bad condition shows
  how to leave it and improving gives quick feedback; Sunday closes the week and opens the next; the companion also
  shows joy, pride, rest. No floor: "vamos prezar pelo realismo ao invés de passar a mão na cabeça. Ficar sem ler não
  vai me deixar burro, mas ficar sem treino vai me enfraquecer, e o app não pode mentir... O mesmo vale pro sono".
  Decay follows each area's reality (Sabedoria barely decays; Força and Resistência detrain; sleep debt is unnoticed).
- Ideas for later: philosophy quotes on loading screens; push notifications, including daily reminders to record
  ("aquela chatisse que o duolingo domina").
- **H50 — Regularity = Sleep Regularity Index (SRI) over the last 7 nights, point at SRI ≥ 86** (UK Biobank median 81,
  IQR 73.8–86.3; Windred 2024), computed from the logged sleep and wake times. Replaces the 30-min heuristic; the app
  still shows how far the wake time drifted. Time windows by layer: nightly point and Energia use the last 7 nights
  (the body re-aligns in days); Vigor averages weeks and months (health effects accumulate). To refine: Energia may
  need a longer memory when sleep debt is large (Belenky 2003).
- **H51 — The check-in corrects Fadiga, Estresse and Dor muscular, not Energia.** Energia follows measured sleep only
  (Van Dongen 2003); a mismatch shows a notice. Definitions agreed: Fadiga = general tiredness from training volume and
  poor sleep; Dor muscular = localized soreness 24–72 h after training; Estresse = perceived mental tension, measured by
  the daily 1–7 rating and optionally the PSS-10 once a month.
- **H52 — Resistência takes VO2max from any source, with the source recorded:** lab test (if he can book it), a
  watch (borrowed), or the Cooper 12-min run; a monthly Cooper can be the in-game "prova". He will bring the first
  measurement ("De todo jeito eu passo algo pra vc depois").
- **H53 — Força's external ruler uses only free-barbell lifts** (estimated 1RM, Epley, vs strength standards); machine
  exercises count for records and personal progression, not for the ruler.
- **H54 — Fadiga from session load (sRPE, Foster 2001):** one effort rating 0–10 per workout (ideally ~30 min after,
  e.g. via a notification) × minutes; Fadiga = recent load minus what sleep and rest recover; the check-in corrects it.
  Per-set RIR is left for the load-suggestion feature. "Ta ok, por treino, mais facil."
- **H55 — Intermediate progress on attributes:** bar to the next tier of the external ruler, monthly change, personal
  records, streak milestones (e.g. 4 good weeks in a row), and a chart over time comparing him with himself ("Gosto da
  ideia de ver aquele gráfico de área, comparando comigo mesmo ao longo do tempo").
- **H56 — Sabedoria's formula is deferred; record quality now.** Later front: score per area of knowledge from reading
  and studies ("quero abrir uma outra frente depois, por área do conhecimento"). Leaning: pages, not book count ("senão
  incentiva ler livros pequenos"). The book record gains title, author, total pages and area of knowledge.

## Open

- Treino and Leitura weekly target: proposed the player sets N (same as H4).
- Sono tolerance: proposed none (bed at or before the target = fiz), simple first.
- Folga: proposed only for Sono (daily); weekly habits already absorb a bad day.
- HP numbers in H9.
- What happens to v0 records (sleep nights fiz/falhei, no bedtime): proposed keep as they are, the time is only asked from now on.
- "Mudar" button: becomes a small link (correction, not the main action) — goes with `daruma-visual`.

## Council brief (to run later with /council)

Neutral on purpose: facts and questions, no recommendation.

**Questions**
1. Is the catalog model (H1–H9) the right next step after v0, and is its size right for one feature (three habits, a
   new data model, new scoring) or should it be cut?
2. Do the scoring rules hold up? XP +10 per day done with no weekly bonus means a daily habit (Sono, up to 70 XP/week)
   weighs more on the single level (H7) than a weekly one (Leitura with N = 2, about 20 XP/week). Is that fair, and is
   any habit farmable (e.g. "leu ou não" with a one-page read)?
3. The five open proposals above: keep, change or drop?
4. Order: this habits feature first and the visual/companion (`daruma-visual`) after, or together, or visual first?

**Facts**
- v0 is live at daruma.lcsmrt.com: single user (Lucas), one hard-coded habit (sleep), fiz/falhei/folga per night,
  XP +10 per fiz, +10 return bonus, +30 at 5 nights a week, level cost 50 × n, HP 100 − 15 per falhei in 7 nights,
  level never falls, rules versioned (D4). Spec: `.specs/features/daruma-v0/spec.md`, decisions in its `context.md`.
- Lucas prefers simple first, mechanics added one at a time after using them (pause removed from v0 for this reason, D16).
- His visual feedback (cozy fantasy, a companion creature, screen hierarchy): `.specs/features/daruma-visual/context.md`.
- Daruma is a module inside findraco (own schema, role, PWA and MCP connector); Claude records nights through the connector.

**Constraints (decided, not in play)**
- Catalog, not free habits (H1); XP rules belong to the system (D4); single user for now.
