# Daruma Roadmap

Daruma's own roadmap, kept apart from findraco's (`.specs/project/ROADMAP.md`). Daruma is its own app in
the monorepo (`daruma/api`, `daruma/web`), with its own database, stack and deploy, signed in through the
central account (A1).

Started 2026-12-08 from the items deferred in the Daruma features. Basic on purpose: order and scope
get decided one item at a time.

## Shipped

- daruma-v0, daruma-habitos (v1 rules), daruma-visual, daruma-perfil-app, daruma-ui-review
- daruma-treino-registro - register screen, machines per gym, unilateral sets, machine equivalences (PR #75)
- daruma-forca-progressao - Força on real-adult standards, records as real sets, next-load suggestion (PR #76)
- central-account (A1) - Daruma as its own process, database and stack; one sign-in at `account` opens Daruma
  and findraco (OIDC, BFF sessions); the connectors authorised by the account. Cutover: DEPLOY.md.

## Next (candidates, not ordered)

### Architecture

- **A2 - Contract step of the central account (phase 2).** Days after the cutover, once every user signed in
  through the account and the connectors were reconnected: migrations drop findraco's `users.password`,
  `user_sessions` and OAuth tables, and schema `daruma` from findraco's database (with role `daruma`'s grants
  there). Rollback is the step-0 dump only, so it ships alone (design.md, cutover step 5).

### Interface (review of 2026-12-09)

Findings in `ui-review/` (ux.md UX-n, visual.md VIS-n, data.md DATA-n), from a seeded run of every screen at
390x844. Lucas chose per theme on 2026-12-09; his notes are quoted. Each theme is decided one at a time and
specced before building; the decided themes ship together.

**Doing**

- **U1 - Answer every record with its effect** (UX-3, 11, 19; DATA-5, 6; VIS-5). The night answers
  "Energia 73 -> 76"; a saved workout says nothing. "senti falta de ver esses feedbacks ao usar o app."
- **U2 - Morning and night flow** (UX-4; DATA-17; VIS-4). Night and check-in overlap. Lucas's proposal, to
  debate: the night only records bedtime; the check-in on waking records the rest.
- **U3 - Levels and attributes that say where you are** (DATA-2, 3, 9, 10, 22; VIS-8; UX-16). "eu como
  usuário sequer sei quais níveis existem"; the bar reads as the level but is progress to the next one.
  Vision: training feeds more than Força (balance, coordination, endurance); finer, fun levels per
  attribute; where you are, why, how far you can go and how to get there; later, comparisons and
  curiosities ("mais forte que uma iguana", "a distância entre Tóquio e Quioto") and titled achievements
  (mestre dos sonhos, zumbi, fênix). "vai aos poucos, de forma sustentável."
  Decided 2026-12-09 (format only; formulas refined later, levels recomputed from raw facts): every attribute
  yields a 0-100 position; one ladder for all, about 30 steps (tiers with divisions); the level can fall
  ("a pessoa pode sim enfraquecer"); the Ficha shows one compact line, a tap opens the full ladder. Names:
  plain for now, renamed later ("o mais importante é a clareza"): one family for every attribute, Roman
  divisions (IV -> I). Ladder (decided): Iniciante, Praticante, Intermediário, Experiente, Avançado, Mestre,
  Grão-mestre, Lenda; 8 tiers x IV-I = 32 steps. Achievements and new attributes are separate, later topics
  (achievements like Peak's scout badges: platinum-style, some secret).
- **U4 - A "why" for every number** (DATA-4, 7, 8, 16; UX-12). "falta clareza."
- **U5 - The week, redesigned** (UX-9, 10, 21; DATA-13, 14, 15, 19; VIS-9). Confusing, and expanded details
  feel loose. Explore other shapes: calendar, GitHub-style squares, a horizontal or vertical week.
- **U6 - Compact workout register** (UX-2, 13, 14; VIS-3, 17). Compact without losing what works today:
  everything visible, few taps.
- **U7 - Reading in the app** (UX-5). Later: book catalogue, a knowledge tree. The 12 areas in
  `KnowledgeArea` were set in design and never reviewed by Lucas; on 2026-12-10 Carnegie went to "Outra" for
  lack of a fit (candidates: Comunicação, Desenvolvimento pessoal). Also: a way to log a book read in the past
  without a date (today it is one reading on an estimated day, which shows as a "Páginas em um dia" record).
- **U8 - Game look** (VIS-6, 13, 14, 15, 16). Pixel icons, medals, character sheet. Lucas wants to work on
  the art. Explored 2026-12-11 on a canvas (https://claude.ai/artifact/AYDpQbMsttdYbjdGN1LjvA): three
  directions (A RPG pocket, B cozy pet, C week board) and a pixel-art kit. Lucas: "O melhorzinho pra mim foi
  o A. B e C perderam muito o aspecto de pixel art"; A loses the character, "ele tem que ter reações, ser algo
  vivo". Chosen base: A2 "Personagem no palco" - Sweetie 16 palette, pixel fonts, the Daruma in the centre on
  a stage with idle bob and blink, questions one at a time in an RPG dialog box, a reaction (hop, face,
  speech bubble, XP) on each answer, compact status bars under the stage. Liked on 2026-12-11: the stage
  changes with the time of day; tap the Daruma to open the sheet; unprompted comments ("excelentes pra deixar
  mais vivo"). Accessories tied to habits: "potencial enorme", but big and long term. Daruma eyes: one painted
  on choosing a focus, the other on consolidating (proposal, not decided). Sprites by Lucas (32x32 companion
  with moods, 16x16 icons); the mock's 12x13 sprite is a placeholder.
- **U12 - Move a planned workout within the week.** "eu não vou treinar hoje, mas eu vou treinar amanhã.
  Ainda é dentro da semana, só estou reprogramando. Não consigo." (2026-12-11) Goes into the agenda feature
  (F14: the day's planned activities with their expected duration), Lucas: "bora incluir nisso na feat de
  agenda". Until then Claude moves it (`planejar_semana`).
- **U9 - What only Claude does** (UX-7, 15, 17). Mostly organisation.
- **U10 - Polish** (VIS-1, 20, 21; UX-18, 20; DATA-11, 23). Many small fixes.
- **U11 - Reminders.** A nudge at the right time. Lucas first trims other apps' notifications.

**Habit formation (opened 2026-12-10)** - Bug: logging 2025 books dropped Saúde 100 -> 3 (absence judged as
failure since the oldest record). Lucas reframed it: the app should ease consistency, encourage habits and curb
boom-bust cycles, and "quando olho pra essa parte de formação de hábitos, vejo uma grande lacuna". Saúde is not
the mechanism for habits. Draft on hold: `features/daruma-janela-registro/spec.md` (late-record window, weeks
without data, daily questions). Model in `features/daruma-formacao-habitos/context.md` (F1-F19). First delivery
built 2026-12-11, waiting for Lucas's review: `features/daruma-maturidade-habitos` (maturity per habit, focus habit,
Saúde hidden). Next candidates: daily questions / low-friction logging, the agenda with durations, SRBAI at
Consolidado, the old context on return, the Saúde redesign.

**Later**

- **One way to show load** (DATA-1, 12, 18). The quick part shipped on 2026-12-09: the hint adds the total
  ("sobe para 77,5 kg (97,5 kg no total)") and the field says how much base it leaves out ("Carga (kg, sem os
  20 kg da base)"). Left: bodyweight lifts listed as "5 kg" instead of "+5 kg" (Sessões, Evolução, Recordes),
  and the de-para proposal's wording. Lucas: the load without the bar is how people talk.
- **Living companion** (VIS-2, 7, 11, 12, 22). After Lucas reworks the sprites and animation.
- **Leaner Treino page** (UX-1, 8; DATA-20, 21). Grows worse with history.
- **Daruma-themed account login** (VIS-10).
- **Plan the week in the app.** "vai ser um marco do app, mas não precisa agora."
- **Soreness and other status feed advice.** Every status should feed insights like this.

**Not doing**

- **Gym mode with a rest timer.** Logging between sets is work; with a friend, nobody picks up the phone.

### Treino

- **T1 - Weekly volume per muscle.** Sets per muscle group per week (Baz-Valle 2022; Pelland 2024).
- **T2 - Next-load suggestion through Claude.** Today only on the register screen.
- **T3 - Insights from history.** Deferred by Lucas when the register screen was specced.
- **T4 - Pain / technique questions on the register.** Left out on 2026-12-08 ("por enquanto").

### Força

- **F1 - Confirm the pull-up standards.** Strength Level lists added weight only; converted at a
  reference bodyweight (design of daruma-forca-progressao).
- **F2 - Grip strength as a health ruler.** Needs a dynamometer.
- **F3 - More back rulers** as Lucas tries them ("vamos vendo o restante aos poucos").

### Energia

- **E1 - Backfill before the first night lowers Energia.** Deferred 2026-12-07; options: count from
  sign-up, or stop imputing.

### Data

- **D1 - Structured records move from raifu to Daruma.** raifu queries Daruma instead of keeping
  its own tables (ADR in raifu still to write).
