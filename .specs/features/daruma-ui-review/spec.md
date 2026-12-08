# Daruma: UI review fixes and design system Specification

**Approved**: 2026-12-07 - user: "Ta, pode seguir. E cria um design system que nem temos no findraco. Siga as boas práticas. Tipografia bonitinha com os tokens de tamanho e tudo mais, acho que tem até o componente de texto. Bora arrumar bonitinho."

## Problem Statement

A review of the Daruma PWA (three independent lenses, 118 phone screenshots, 58 findings) found that the numbers are computed right but read wrong. The pixel font deforms small digits ("5" reads "S", "Perfil" reads "PerAl"), the two sleep scales of the same morning run in opposite directions, red means action, progress, selection and danger at once, and Semana shows data of another week. Recording a good night can lower Energia, and the check-in gives nothing back. There is no design system behind the screens: tokens, type roles and components grew per screen, so every fix would drift again.

## Goals

- [ ] One design system for `daruma-web`: semantic tokens, a type scale whose role decides the font, spacing and pixel units, pixel icons and documented components with a living reference (Storybook), mirroring how `frontend` organises its own.
- [ ] Every scale reads in the direction of its words, and recording a night is never cheaper to skip than to do.
- [ ] Every screen shows only data of what it names (the week on screen, the day the player woke) and answers each record with its effect.
- [ ] All ten approved themes of the review are on screen at 390×844, walked once at the end.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Treino reorder (today's routine on top, evolution collapsed) | Theme 5 puts today's routine on Início only; the Treino layout keeps its order. |
| "Complete o perfil" and "conte ao Claude" hints on Início (UX-20) | Not among the ten approved themes; Lucas already knows the MCP. |
| sRPE "carga 440" explanation (DN-15) | Not among the approved themes. |
| Força bar per lift on the Ficha (DN-19 second half) | A new view, not a fix of an existing one; the units of DN-19 are in. |
| Light theme | The app is always the night page (daruma-habitos U22, design note in `index.css`). |
| Moving `daruma-web` components into `<family>/base/` folders | The family folders already mirror `frontend`; daruma has no vendored primitives to separate (U18). |
| Recording workouts, reading or the profile anywhere new | Writes stay as they are (daruma-habitos U3, daruma-perfil-app). |
| A migration of stored check-ins | Stored rows keep their scale (U1). |
| Version bump of `daruma-web` | It happens in its own `chore(release)` commit at push time, not in this plan. |

---

## Unattended decisions (taken on the user's behalf)

Lucas, 2026-12-07: he approved the ten themes of the review page and two rule decisions (scales: "o número cresce junto com a palavra do rótulo"; Energia: "noite sem registro conta como a tua média das noites registradas"), then delegated everything else ("Ta, pode seguir. E cria um design system..."). Each decision below was taken on his behalf and can be changed after he sees the finished version.

- **U1 - Check-in sleep scale at the boundary.** The API field `sleepQuality` and the tool argument `qualidade_sono` now mean 1 = péssima … 7 = muito bem. The backend stores `8 − x` in `checkin_facts.sleep_quality`, which keeps the Hooper direction (1 = muito bem). Past rows are untouched and keep their meaning because the stored column never changed direction; every rule (Fadiga, Estresse, the "relato diverge" notice) reads the stored value as before. Every answer that shows the rating (API, tool narration) converts back. The field keeps its name: "qualidade" high = good is the reading the new direction matches. The export keeps stored rows as stored (Hooper direction), documented in the design. Recorded as AD-034.
- **U2 - Other scales.** Estresse, Fadiga and Dor muscular keep 1 = nenhum(a), 7 = máximo(a). "Como acordou" keeps 1 = péssimo, 5 = ótimo. The good end of each scale is drawn in the `good` colour: 7 on Qualidade do sono, 1 on Estresse/Fadiga/Dor, 5 on Como acordou.
- **U3 - Energia window for the average.** An unrecorded night inside the 14-night Energia window (the last known night and the 13 before it) counts with the mean debt of the recorded v1 nights inside that same window. Nights before the player's first recorded v1 night add no debt (no history is not forgetting). With no recorded night in the last 7, Energia stays "sem dados" (daruma-habitos U7 unchanged on this point). Rules version 4. This supersedes the "unrecorded nights add no debt" sentence of daruma-habitos U7 and H48's neutrality for Energia only; Fadiga's unrecorded recovery factor and every other neutral rule (HAB-08 AC6) stay. Recorded as AD-035.
- **U4 - Energia feedback.** The night's answer carries Energia before and after the record and the night's shortfall against 7 h 30. A replay of the same idempotency key answers before = after.
- **U5 - Fadiga and Estresse after the check-in were the rule, not a bug.** The review's check-in (estresse 3, fadiga 4) gives Estresse 33 (< 50) and a reported fatigue under 5, so U10 hid both. Início keeps U10. The check-in's own answer and notice show Fadiga and Estresse whatever their value, so the record always answers.
- **U6 - Record feedback lives in the backend.** A new `character.service.RecordFeedbackService` wraps the sleep and check-in writes (the character service already depends on both, so the write services cannot call it back). REST controllers and MCP tools call it.
- **U7 - Semana: each week its own data.** Suggestions only for the current week. A closed week shows its own summary and nothing repeats it; the current week shows the last closed week's summary (the ending week on Sunday, unchanged); a future week has no summary. Outside the current week a habit carries no folga balance, only folgas used and earned.
- **U8 - Wake line.** A day's night carries the wake time and the target of the day the player woke (the same target its drift uses); the day's own wake target stays for planning.
- **U9 - Week grid marks** (computed in a tested util from API fields and the game day): Noite ✓ good, ✗ recorded not good, "–" none; Check-in ✓ or "–"; Treino ✓ with a session, the routine letter on a planned day from today on, ✗ on a past planned day without a session, "–" otherwise; Leitura ✓ with pages, "–" otherwise; a folga day shows "F" in its habit's column.
- **U10 - Training suggestion.** "Faltam N treinos para a meta." plus ": planejados seg, qua" when days from today to Sunday have a planned routine and no session, plus "; dias livres ter, qui" only when planned days are fewer than the missing workouts. Days are short names.
- **U11 - Relative days in server sentences.** A date equal to the game day reads "hoje", the next day "amanhã", any other "dd/mm" (conditions' exit, suggestions). Início drops the separate "até dd/mm" label, so the date is said once.
- **U12 - Mood reason** comes from the API (`companion.reason`): orgulhoso → the achievement text; cansado → "Energia N" or "Privado de sono"; estressado → "Estresse N"; descansado → "Descansado"; feliz → "Energia N"; normal → no reason.
- **U13 - Today on Início** comes from the API: the game day, the expected night (game day − 1), whether any night was ever recorded, the last night's times and rating, today's check-in (new scale), today's wake target, the sleep time of the most recent night and today's planned routine.
- **U14 - Night form prefill.** Without a record for the expected night: "Acordou" = today's wake target, "Dormiu" = the sleep time of the most recent recorded night, each empty when absent. With a record: its own values and the replace notice. The date input hides behind "outra noite".
- **U15 - Design system font sizes.** Pixel roles at 24, 32 and 48 px (multiples of the font's 8-px grid at 24+), weight 400 only; Nunito roles as listed in UIR-01. The `numeric` prop only adds tabular digits. This supersedes daruma-habitos U22 and HAB-09 AC13 ("pixel font for titles and numbers") for numbers under 24 px.
- **U16 - Semantic colours.** One meaning per token: `action` (primary button), `danger` (destroy), `accent` (selected, active, reward), `health` (Saúde), `energy` (Energia), `habit` (habit and attribute progress), `good` (goal reached, success, good end of a scale), `bad` (Fadiga, Estresse), plus surfaces, text levels and borders. All values distinct; the old `primary`, `destructive` and `muted` tokens are renamed, not kept as aliases.
- **U17 - Living reference: Storybook.** `frontend` runs Storybook 9 with the vitest addon and a11y in error mode; `daruma-web` reuses that setup. Every component under `src/components/` has a story file. This lifts daruma-v0 D15's "no Storybook in v0". Recorded as AD-033.
- **U18 - Folder layout.** Components stay in `src/components/<family>/` (as `frontend`'s family level); the design system's README is `src/components/README.md`; tokens stay in `src/index.css` as in `frontend`.
- **U19 - Checks for visual rules** are DOM, role, class and token assertions in jsdom unit tests plus a tooling test that reads `index.css` (token presence, distinct values, WCAG contrast). Stories are the catalog and run the a11y check; a final 390×844 walk is logged in tasks.md.
- **U20 - One primary per screen.** Perfil's four section buttons become outline; each record form keeps one primary submit.
- **U21 - Version line** moves to the end of Conta; no footer elsewhere.
- **U22 - App icon** is drawn on a 32×32 grid by a generator in the style of `daruma-habitos/assets/sprites/generate.py`, rects only, on `--background`; manifest and `theme-color` use `--background`.
- **U23 - Habit labels** shown in sentence case ("Sono") through a new display name; the lower-case label the tools match on stays.
- **U24 - Good-week achievement** names its week: "Semana de 30/11: boa de sono".

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Clients sending the old sleep direction | None remain after deploy: the PWA auto-updates at next open, Claude reads the tool schema per session | One user; renaming the field would break the MCP contract for no gain | y - delegated (U1) |
| Pixel font grid | Pixelify Sans looks crisp at 24/32/48 px; 18 px is the blurry case the review measured | Review DS-3 crops; walk confirms | y - delegated (U15) |
| Tailwind v4 `--text-<role>--font-weight` sub-token | Used if Tailwind supports it; otherwise the weight sits in the variant class | Not confirmed in docs during planning: the T3 worker checks and picks | y - delegated |
| Fadiga/Estresse null on Início | Rule U10, not a bug | U5 | y - delegated |
| What export and delete cover | Every Daruma table of the player (export lists 19 tables; delete cascades from `players`); the account itself stays | Read in `AccountExportRepository` and `DarumaAccountService` | y - code |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Design system foundations ⭐ MVP

**User Story**: As Lucas, I want the screens built from one set of tokens, type roles and icons so that every number reads right and every colour means one thing.

**Acceptance Criteria**:

1. The daruma-web SHALL define in `src/index.css` the semantic colour tokens `action`, `action-foreground`, `danger`, `danger-foreground`, `accent`, `accent-foreground`, `health`, `energy`, `habit`, `good`, `bad`, `background`, `surface`, `surface-sunken`, `foreground`, `foreground-muted`, `ink`, `ink-muted`, `border`, `border-on-night` and `ring`, each with a distinct value.
2. The daruma-web SHALL give every text token at least 4.5:1 contrast on its surface (`foreground` and `foreground-muted` on `background`; `ink` and `ink-muted` on `surface`; each `*-foreground` on its fill) and every fill (`health`, `energy`, `habit`, `good`, `bad`, `accent`) and `border-on-night` at least 3:1 against what it sits on (`surface-sunken` track, `background`).
3. The type scale SHALL define size, line height and weight per role: display 48/48/400, headline 32/36/400, title 24/28/400, stat 24/24/400 (pixel), label 15/20/700, body 16/24/400, secondary 14/20/400, caption 12/16/400, tab 13/16/700, option 18/24/800 (Nunito).
4. WHEN `Text` or `Heading` renders a role THEN the system SHALL use Pixelify Sans for display, headline, title and stat and Nunito for every other role.
5. WHEN `numeric` is set THEN `Text` SHALL add tabular digits and SHALL NOT change the font family.
6. The pixel font SHALL render with ligatures off and synthetic bold off, and only its 400 weight SHALL be loaded.
7. The lint SHALL refuse a gap, padding, margin or space class whose step is not 0, 1, 2, 3, 4 or 6 (0/4/8/12/16/24 px).
8. The system SHALL define `--px: 2px` and draw pixel borders at one `--px` and the raised shadow at two `--px` in solid `border`, with no translucent black shadow.
9. The `Icon` component SHALL draw chevron-left, chevron-right, chevron-down, check, x and arrow-left as rects on an 8×8 grid with `shape-rendering="crispEdges"`, hidden from assistive technology unless given a label.
10. The daruma-web SHALL run every story under `src/components/` in a Storybook vitest project with the a11y check in error mode.
11. The daruma-web SHALL have a sibling `.stories.tsx` for every component file under `src/components/`.
12. The design system README (`src/components/README.md`) SHALL name every token group, type role and component of `src/components/`.

**Independent Test**: `pnpm exec vitest run --project=storybook` passes; the token test reports every token, distinct and in contrast.

---

### P1: Design system components ⭐ MVP

**User Story**: As Lucas, I want buttons, panels, bars, ratings and fields that look and press like a game UI so that I know what I can tap and what I chose.

**Acceptance Criteria**:

1. WHEN a `Button` is pressed THEN it SHALL move down two `--px` and lose its raised shadow; WHILE disabled it SHALL show `surface-sunken` with `ink-muted` text and no opacity change.
2. The `Button` SHALL offer the variants `primary` (`action`), `outline` (`surface`) and `danger` (`danger`), and `LinkButton` the same look.
3. The `Panel` SHALL offer the tones `default` (gold inset), `danger` (`danger` inset) and `success` (`good` inset).
4. WHEN a `Notice` has the tone `success` THEN it SHALL render `role="status"` with the check icon; WHEN the tone is `error` THEN it SHALL render `role="alert"` with the x icon.
5. The `EmptyState` SHALL show a sentence in the secondary role and, when given, one link to the next step.
6. WHILE data loads the `LoadingState` SHALL show the companion sprite in the normal mood with a two-frame blink and a `role="status"` text "Abrindo o Daruma…".
7. IF a companion sprite fails to load THEN the `Companion` SHALL show `<animal>-normal.svg`, and it SHALL lower-case the mood before building the path.
8. The `Meter` SHALL fill with its tone (`energy`, `health`, `habit`, `bad`) on a `surface-sunken` track; WHEN the tone is `habit` and the value reaches its maximum THEN it SHALL fill with `good`.
9. The `RatingField` SHALL render its numbers in the option role (Nunito, tabular) and colour the anchor of its `goodEnd` (`min` or `max`) with `good`.
10. WHEN an option of a `RatingField` is selected THEN it SHALL render pressed (accent fill, inset border, moved down two `--px`) and be the checked radio.
11. The form fields (`FormField`, `SelectField`, `TimeField`) SHALL set `color-scheme: light` inside panels, and the `SelectField` SHALL draw the chevron-down icon with the native arrow removed.
12. The `PageHeader` SHALL render the screen title as an `h1` in the headline role; WHERE a back target is given it SHALL show a link with the arrow-left icon named "Voltar para <screen>".
13. The `NavBar` SHALL be fixed to the bottom edge at full width on an opaque `background`, padded by the safe area.
14. WHEN a route is open THEN the `NavBar` SHALL mark its tab, or its parent's (`/noite` and `/checkin` → Início, `/treino` → Ficha, `/perfil` → Conta), with `aria-current="page"`.
15. WHEN a `Sparkline` has at least two values THEN it SHALL write the first and the last value with their unit at its ends ("108 kg → 120 kg") and start its axis at the first value, dropping empty leading periods.
16. IF a `Sparkline` has fewer than two values THEN it SHALL show only the value with its unit and no chart.

**Independent Test**: In Storybook, press a button (it sinks), pick a rating (it stays pressed), open a select (pixel chevron).

---

### P1: Scales read in the direction of their words ⭐ MVP

**User Story**: As Lucas, I want "Qualidade do sono" to grow with the quality so that I answer both morning forms the same way.

**Acceptance Criteria**:

1. WHEN a check-in is recorded through `POST /api/daruma/checkin` THEN the system SHALL read `sleepQuality` as 1 = péssima … 7 = muito bem and store 8 − x in `checkin_facts.sleep_quality` (sent 7 → stored 1).
2. WHEN a check-in is recorded through `registrar_checkin` THEN the system SHALL read `qualidade_sono` the same way and store 8 − x.
3. The system SHALL keep every stored check-in row unchanged and read `sleep_quality` on the Hooper scale (1 = muito bem), so a row stored before this feature keeps its meaning.
4. WHEN the API answers a check-in THEN `sleepQuality` SHALL be in the new direction (stored 2 → answered 6).
5. The `registrar_checkin` schema SHALL describe `qualidade_sono` as "Qualidade do sono: 1 péssima a 7 muito bem." and its narration SHALL read "Check-in de <dd/mm> registrado: qualidade do sono <x> de 7 (7 é muito bem), estresse <e>, fadiga <f>, dor <d> (7 é o máximo)."
6. The check-in form SHALL label Qualidade do sono 1 "péssima" and 7 "muito bem" with the 7 end in `good`, and Estresse, Fadiga and Dor muscular 1 "nenhum"/"nenhuma" in `good` and 7 "máximo"/"máxima".
7. The night form SHALL label Como acordou 1 "péssimo" and 5 "ótimo" with the 5 end in `good`.

**Independent Test**: Record a check-in with Qualidade do sono 7 in the app; the row stores 1; the Energia divergence notice behaves as before.

---

### P1: Energia counts an unrecorded night as the player's average ⭐ MVP

**User Story**: As Lucas, I want a forgotten night to cost what my nights usually cost so that recording a good night is never worse than not recording it.

**Acceptance Criteria**:

1. WHEN Energia is computed THEN the system SHALL count each unrecorded night of the 14-night window (the last known night and the 13 before it) that is on or after the player's first recorded v1 night with the mean debt of the recorded v1 nights in that window.
2. WHILE a night of the window is before the player's first recorded v1 night the system SHALL add no debt for it.
3. WHILE the last 7 nights hold no recorded night the system SHALL report Energia as "sem dados".
4. WHEN a night with a debt no greater than the window's mean debt is recorded THEN the system SHALL NOT lower Energia.
5. The system SHALL compute these values under `Rules` version 4.
6. WHEN unrecorded nights were counted by the mean THEN the Energia reason SHALL end with "(<n> noites sem registro contadas pela sua média)" ("1 noite" in the singular).

**Independent Test**: With three nights of 7 h 30, one of 7 h 15 and three unrecorded nights after the first record, Energia is 97 (debt 0.25 + 3 × 0.0625); without the 7 h 15 record it is 100.

---

### P1: Each record answers with its effect ⭐ MVP

**User Story**: As Lucas, I want the night and the check-in to tell me what they changed so that recording feels worth it.

**Acceptance Criteria**:

1. WHEN a night is recorded through the API or `registrar_noite` THEN the answer SHALL carry Energia before and after the record (each null while "sem dados"), the night's shortfall in minutes against 7 h 30 (0 when none) and the Sono week it counts in (week start, done, target, good).
2. WHEN a check-in is recorded through the API or `registrar_checkin` THEN the answer SHALL carry the current Fadiga and Estresse (0–100), whether or not Início shows them.
3. WHEN Lucas submits the night form THEN Início SHALL show "Noite de <dd/mm> registrada · <p>/3 · boa" (or "· abaixo da meta") followed by " · semana de <dd/mm>: sono <done>/<target>".
4. WHEN the recorded night's answer has Energia before and after THEN the notice SHALL add the line "Energia <before> → <after> · faltaram <duration>", or "· sono completo" when the shortfall is 0.
5. WHEN Lucas submits the check-in form THEN Início SHALL show "Check-in registrado · Fadiga <f> · Estresse <e>".
6. The record notice SHALL be a success `Notice` (`role="status"`, check icon).
7. WHEN `registrar_noite` records a night with Energia before and after THEN its narration SHALL add "Energia <before> → <after>."
8. The system SHALL write a night's points as "<p>/3 · boa" or "<p>/3 · abaixo da meta" on Início and Semana.
9. WHEN a good week closes THEN its achievement SHALL read "Semana de <dd/mm>: boa de <habit>".

**Independent Test**: Record a 7 h 15 night after a week of full nights: the notice reads "Energia 100 → 98 · faltaram 15 min".

---

### P1: Semana shows the week it names ⭐ MVP

**User Story**: As Lucas, I want each week to show its own numbers in a grid so that I see at a glance what failed.

**Acceptance Criteria**:

1. WHEN a week other than the current one is requested THEN `GET /api/daruma/week` SHALL return no suggestions and the page SHALL show no Sugestões panel.
2. WHEN a closed week is requested THEN the API SHALL return that week's own summary and the page SHALL show the summary without a separate "Hábitos da semana" panel.
3. WHEN the current week is requested on Monday to Saturday THEN the API SHALL return the last closed week's summary and the page SHALL title it "Semana passada (<dd/mm>)".
4. WHEN a future week is requested THEN the API SHALL return no summary.
5. IF the requested week is not the current one THEN each habit SHALL carry no folga balance (`folgas: null`) and the page SHALL show only "<n> folga(s) usada(s)" and "folga ganha"; the current week SHALL show "<n> folga(s) guardada(s)".
6. The API SHALL give each day's night the wake time and the target of the day the player woke, and the day's detail SHALL read "acordou <hh:mm> · alvo <hh:mm> · <duration> antes" (or "depois", or "no horário").
7. The agenda SHALL show one row per day with the columns Noite, Check-in, Treino and Leitura, marked as decided in U9.
8. WHEN Lucas taps a day row THEN the row SHALL expand to its detail (planned routine, wake target, night points, wake line, pages, folgas) and collapse on a second tap.
9. The summary SHALL write Saúde as "Saúde: sem mudança (<v>/100)", "Saúde: sem mudança (já no máximo)" at 100, or "Saúde <+n|−n> → <v>/100".
10. The training suggestion SHALL follow U10 ("Faltam 4 treinos para a meta: planejados seg, qua, sex, sáb.").

**Independent Test**: Open the week of 30/11 after it closed: no suggestions, one summary with its own counts, folgas used instead of the balance.

---

### P1: Início leads with today's actions ⭐ MVP

**User Story**: As Lucas, I want the day's actions right under my companion so that the daily ritual takes no scrolling.

**Acceptance Criteria**:

1. WHEN Lucas opens Início THEN the system SHALL show, in order: the record notice (when present), the companion panel, Hoje, Condições, Hábitos da semana and Conquistas.
2. The companion panel SHALL show the mood name and its reason ("Orgulhoso · Semana de 30/11: boa de leitura"), the mood name alone when the API sends no reason.
3. WHILE the expected night is recorded the Hoje panel SHALL show "Noite de <dd/mm> · <p>/3 · boa" with the check icon and a "Corrigir" link to `/noite`.
4. WHILE the expected night is not recorded the Hoje panel SHALL show one row "Noite de <dd/mm> ainda sem registro" linking to `/noite`, and "Nenhuma noite registrada ainda" for a player with no night at all.
5. WHILE today's check-in is pending the Hoje panel SHALL show one "Fazer o check-in" row linking to `/checkin` and list each "still?" question under it; there SHALL be no separate "Ainda?" panel.
6. WHILE today's check-in is done the Hoje panel SHALL show "Check-in feito" with the check icon and a "Corrigir" link to `/checkin`.
7. WHERE today has a planned routine the Hoje panel SHALL show "Hoje: rotina <code> · <name>" linking to `/treino`; otherwise it SHALL show the workouts of today.
8. The companion panel SHALL fill Energia with `energy`, Saúde with `health`, and Fadiga and Estresse with `bad`; habit bars SHALL use `habit` until their target and `good` from it.
9. The system SHALL show habit names in sentence case ("Sono", "Treino", "Leitura").
10. The Condições panel SHALL state each condition's end once, in its exit sentence.

**Independent Test**: At 390×844, open Início with nothing recorded: the Hoje rows are above the fold.

---

### P2: Recording forms start from what is known

**User Story**: As Lucas, I want the night and check-in forms prefilled so that the daily ritual is a few taps.

**Acceptance Criteria**:

1. WHEN Lucas opens `/noite` and the expected night is not recorded THEN the form SHALL prefill "Acordou" with today's wake target and "Dormiu" with the sleep time of the most recent recorded night, each empty when absent.
2. The night form SHALL name the night as "Noite de <dia> <dd/mm> → <dia> <dd/mm>" and offer an "outra noite" link that reveals the date field.
3. WHILE both times are filled the night form SHALL show the duration ("7 h 15").
4. WHEN Lucas opens `/noite` and the expected night is recorded THEN the form SHALL open with its times and rating, show "Noite de <dd/mm> já registrada (<hh:mm>–<hh:mm>). Registrar de novo substitui." and label the submit "Corrigir a noite".
5. WHEN Lucas opens `/checkin` and today's check-in exists THEN the form SHALL open with its four ratings (new direction), show "Check-in de hoje já feito. Registrar de novo substitui." and label the submit "Corrigir o check-in".

**Independent Test**: Open /noite twice, before and after recording: first prefilled from the target, then from the record with the replace notice.

---

### P2: Charts show their values

**User Story**: As Lucas, I want each chart to say from where to where it went so that a small change does not look like a big one.

**Acceptance Criteria**:

1. WHEN Lucas opens Ficha THEN Vigor, Força and Resistência SHALL each show a `Sparkline` over the months with data, with their first and last values written ("Vigor 50 → 52").
2. WHEN Lucas opens Treino THEN each exercise's progression SHALL show a `Sparkline` with its first and last e1RM in kg ("108 kg → 120 kg").

**Independent Test**: Ficha with data in nov and dez only: the chart spans nov–dez and reads its two values.

---

### P1: Every screen has the same skeleton ⭐ MVP

**User Story**: As Lucas, I want every screen to say where I am and how to go back so that the installed app never strands me.

**Acceptance Criteria**:

1. WHEN any signed-in screen opens THEN the system SHALL show its `PageHeader` title: Início, Ficha, Semana, Conta, Treino, Perfil, "Registrar a noite" or "Check-in".
2. WHEN Noite or Check-in opens THEN its header SHALL link back to Início; Treino back to Ficha; Perfil back to Conta.
3. The brand "Daruma" SHALL appear only on the login screen, in the display role.
4. WHEN Lucas opens Conta THEN Perfil, Meus dados and Apagar meus dados SHALL each sit in a `Panel`, Apagar meus dados in the `danger` tone, and the version line SHALL close the page; no other screen SHALL show the version.
5. The system SHALL show at most one primary button per screen; Perfil's four section buttons SHALL be outline.
6. WHEN the companion picker shows the chosen animal THEN it SHALL mark it with the accent pressed style and `aria-pressed`, never the action colour.
7. The app icon SHALL be a 32×32 pixel-art SVG made only of rects on the `background` colour, and the manifest `theme_color`, `background_color` and the `theme-color` meta SHALL equal `--background`.

**Independent Test**: Install the PWA: the status bar is the night purple, the icon is pixel art, every screen has a title and the active tab.

---

### P2: Numbers and dates are written the way they are read

**User Story**: As Lucas, I want durations, units and dates in plain pt-BR so that I never do arithmetic in my head.

**Acceptance Criteria**:

1. The `formatDuration` helper SHALL write minutes as "45 min", "1 h 35", "2 h 24" and "3 h".
2. The Energia reason SHALL write debt hours in the same form ("Faltaram 2 h 24 de sono nas últimas 7 noites.").
3. The system SHALL join a number and its unit with a no-break space (U+00A0) in "kg", "min", "h" and "m".
4. The system SHALL write "1 página" in the singular and pass every integer through `formatNumber` ("1.234 páginas").
5. WHEN a server sentence names a date THEN the system SHALL write "hoje" for the game day, "amanhã" for the next day and "dd/mm" otherwise ("Passa amanhã, ou quando você disser no check-in que a dor passou.").
6. The Ficha SHALL write Vigor as "Vigor <v>/100" and VO2max with its unit ("VO2max 51,3 ml/kg/min").

**Independent Test**: Semana's detail reads "1 h 35 antes", never "95 min".

---

### P1: Conta says what export and delete cover ⭐ MVP

**User Story**: As Lucas, I want the export and the delete to name everything they touch so that I am not surprised.

**Acceptance Criteria**:

1. WHEN Lucas opens Conta THEN Meus dados SHALL read "Baixe tudo o que o Daruma guarda sobre você (noites, check-ins, treinos, leituras, livros, academias, rotinas, peso, VO2max, perfil e metas) em um arquivo JSON."
2. WHEN Lucas opens Conta THEN Apagar meus dados SHALL read "Isso apaga tudo o que o Daruma guarda sobre você: noites, check-ins, treinos, leituras, livros, academias, rotinas, peso, VO2max, perfil e metas. Sua conta de acesso continua. Não dá para desfazer."

**Independent Test**: Export after a full week: the file holds every table the copy names.

---

## Edge Cases

- IF a stored check-in row predates this feature THEN the system SHALL read it on the Hooper scale (UIR-03 AC3).
- IF a night record is a replay of the same idempotency key THEN the answer SHALL carry Energia before equal to after (U4).
- WHEN the player has a single recorded v1 night THEN the mean debt SHALL be that night's debt (UIR-04 AC1).
- IF the week requested is the current one and today is Sunday THEN the summary SHALL be the ending week, as before (daruma-habitos HAB-09 AC10).
- IF a `Sparkline` series is all empty THEN it SHALL render nothing (UIR-02 AC16 covers fewer than two).

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| UIR-01 | P1: Design system foundations | Tasks | Pending |
| UIR-02 | P1: Design system components | Tasks | Pending |
| UIR-03 | P1: Scales read in the direction of their words | Tasks | Pending |
| UIR-04 | P1: Energia counts an unrecorded night as the player's average | Tasks | Pending |
| UIR-05 | P1: Each record answers with its effect | Tasks | Pending |
| UIR-06 | P1: Semana shows the week it names | Tasks | Pending |
| UIR-07 | P1: Início leads with today's actions | Tasks | Pending |
| UIR-08 | P2: Recording forms start from what is known | Tasks | Pending |
| UIR-09 | P2: Charts show their values | Tasks | Pending |
| UIR-10 | P1: Every screen has the same skeleton | Tasks | Pending |
| UIR-11 | P2: Numbers and dates are written the way they are read | Tasks | Pending |
| UIR-12 | P1: Conta says what export and delete cover | Tasks | Pending |

**Coverage:** 12 total, 12 mapped to tasks, 0 unmapped.

---

## Sources

- Review findings (session scratchpad, not in the repo): `review/ux.md` (UX-1..UX-20), `review/design.md` (DS-1..DS-18 and "Direção proposta"), `review/data.md` (DN-1..DN-20), and the summary page with the ten approved themes. No capture binds: the screenshots show the current app, the problems, not a target design.
- `.specs/features/daruma-habitos/spec.md` U7, U10, U22, H48, HAB-08 AC6, HAB-09 AC13 - the rules this feature supersedes in part (U3, U15).
- `.specs/features/daruma-v0/spec.md` D15 - "no Storybook in v0", lifted by U17.
- `frontend/.storybook/`, `frontend/src/components/typography/base/`, `frontend/src/index.css` - the setup the design system mirrors.
- `backend/.../account/repository/AccountExportRepository.java`, `DarumaAccountService.java` - what export and delete cover (UIR-12).

---

## Success Criteria

- [ ] At 390×844 no digit under 24 px is drawn in the pixel font, and no "S" stands for a "5" anywhere.
- [ ] Recording a night never lowers Energia when the night is no worse than the average, and the notice says how Energia moved.
- [ ] Every screen of the final walk has a title, an active tab and no content under the navigation.
