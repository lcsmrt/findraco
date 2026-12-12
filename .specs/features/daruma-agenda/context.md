# Daruma: agenda Context

**Gathered:** 2026-12-11 (in progress)
**Spec:** `.specs/features/daruma-agenda/spec.md` (not written yet)
**Status:** Discussing

---

## Feature Boundary

The day's planned activities with their expected duration (formacao-habitos F14: excess comes from real capacity,
"tentar fazer o impossível" in 24 hours), and moving a planned workout to another day of the week (ROADMAP U12:
"eu não vou treinar hoje, mas eu vou treinar amanhã... Não consigo."; Lucas: "bora incluir nisso na feat de agenda").

---

## Implementation Decisions

### Scope against the Semana redesign (U5)

- Lucas first: "Sei la uai, bora explorar as ideias". After the council (2026-12-11): the agenda replaces the Semana
  tab ("Substitui"); the day bars and the open day also show what was done.

### Planned and not done

- Never affects the game ("Não afeta"): planning earns no XP, a planned activity not done takes nothing. Only what
  was done counts, as today.

### Full-day warning

- Only when the plan does not fit ("Só quando não cabe"): warn when the planned time exceeds the awake window, from
  the wake target to the bedtime of the sleep goal; otherwise show the free time only.

### First delivery

- Lucas chose the recommendation: recurring commitments, one-off commitments through Claude, the week as day bars
  with free time, the day full screen, "Mover" the workout with the Daruma's reaction, no punishment. Second
  delivery: planned vs done, full entry inside the app, fine duration tuning.

### What goes in the agenda

- Free activities, not only the habits. Lucas: "Cara, ai tem que ser livre né. Ex.: como vai contabilizar meu
  trabalho? Tem que ter meus compromissos, não só os hábitos, não acha?"

### Where commitments come from

- Created and kept in Daruma (work, commitments). Lucas: "Bora começar com uma agenda controlada no Daruma. E
  futuramente a gente pode pensar em fazer alguma integração para facilitar a minha vida, mas não é importante
  agora." A calendar integration (Google) is deferred.

### Shape (draft)

- Agenda 3 "Dias com barra de tempo" on the canvas (one row per day, a bar of the awake hours coloured by activity,
  free time beside it). Lucas: "gostei da opção C, mas gostaria que, caso clicasse no dia, expandisse ele e ele
  ocupasse a tela toda ali para focar nele." Still a draft: "talvez precise de uma avaliação por diferentes
  agentes."

### Council (2026-12-11, four lenses: game design, habit science, mobile UX, pre-mortem)

All four: yes, with conditions - the Agenda 3 shape works. Consensus: recurring blocks entered once (work Mon-Fri
09-18) or the agenda dies in week two; the "< 4h free" orange is arbitrary and breeds guilt - warn only when the
plan exceeds the awake window, and that window comes from the wake target and bedtime, not a fixed 07-24;
planning earns nothing and a planned activity not done never punishes (abstinence-violation risk, Cochran & Tesser
1996); Claude (MCP) is the cheapest capture; the week bar is ~12 px/hour at 390 px, so the "livre" number carries
the message. Divergence: first delivery led by the week bars (game, UX) or by the day view with planned vs done
(science). Single-lens risks: Mover vs folga needs a one-line rule (game); moving keeps a fixed time and may land
on an occupied slot (UX); the focus habit gets an explicit when/where (science, Gollwitzer & Sheeran 2006); the
agenda should replace the Semana rather than coexist (pre-mortem); the routine changes after vacation
(pre-mortem); the Daruma reacts to the plan (tired on an overloaded day, dialog on Mover) (game). Evidence cited:
planning fallacy (Buehler 1994, doi:10.1037/0022-3514.67.3.366; Roy 2005, doi:10.1037/0033-2909.131.5.738),
flexible gym timing did as well (Beshears 2021, doi:10.1287/mnsc.2020.3706).

### Duration

- From history, editable. Lucas chose "Histórico + editável": the app suggests the average of the records (workouts
  already store minutes) and the player adjusts it; a default when there is no history.

### Time of day

- Time and duration. Lucas chose "Horário e duração": a timeline of the day, each activity at its time.

### Habit times, series and single events

- Both, like a calendar. Lucas: "Tem que ser possível os dois. Da mesma forma que na agenda posso criar séries e
  editar eventos isolados" - a habit has a default time (a series) and a single day can be edited on its own.

### Reading

- Only when scheduled ("Só quando agendada"), like the workout; unscheduled reading takes no time in the day.

### Mover vs folga

- Moving within the week is free ("Mover é livre na semana"): from today to the end of the week; a folga is for a
  habit that will not happen that week, and the weekly goal decides.

### Activity description

- Name and type. Lucas: "Nome e tipo / categoria com tipo atende, desde que eu possa criar as categorias e escolher
  as cores. Pode ser mais pra frente e começamos com algo fixo." First delivery: a fixed list of types.

### Week start

- Lucas: "acho melhor a semana startar no domingo, igual agenda normal. O domingo é meu ponto de partida onde
  planejo a semana." The whole game week ("Jogo todo"): weekly goals, folgas, good-week streaks and the summary
  count Sunday to Saturday; old weeks are recomputed on that cut; a rules change (v9).

### Storage: everything is an event

- Lucas chose one model of series and exceptions for every block: "Acho que faz sentido sim tudo ser evento, facilita
  muito, e um evento poderia ou não referenciar um hábito, é isso?" Yes: an event may reference a habit (training
  with its routine, reading) or none (work, commitments). The training plan (`day_plans`) migrates into events.

### Agent's Discretion

None yet.

### Declined / Undiscussed Gray Areas → Assumptions

- Moving a workout: from today to Sunday of the same week (default, to confirm).

---

## Specific References

- Visual base: A2 "Personagem no palco" (ROADMAP U8), pixel style, Sweetie 16.

---

## Deferred Ideas

- Calendar integration (Google Agenda) to read commitments - "futuramente", not now.
- Custom categories with chosen colours - "mais pra frente".

---

## Capacity revision (2026-12-12, after the walk)

- The walk showed "Não cabe" almost never fires under the approved rule (overlaps once, outside the window ignored).
  An independent edge-case agent (19 cases, run through the engine) showed the plain sum is wrong too.
- Lucas on the options "three warnings (livre/não cabe, conflito, sobre o sono)" vs "sum everything": "Não gostei de
  nenhuma das duas opções. A primeira parece gerar muito ruído, a segunda parece simplista."
- Today's free time: "A partir de agora. Deve ir contando o que já passou."
- Lucas: "o sono não seria um evento igual o resto?" - sleep becomes a block on the day like any other.
