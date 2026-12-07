# Daruma: UI review fixes and design system Design

**Spec**: `.specs/features/daruma-ui-review/spec.md`
**Status**: Approved (unattended run, approach chosen on the user's behalf)

Project decisions this design conforms to: AD-031 (Daruma isolated in `com.lcs.daruma`), AD-033 (design system + Storybook), AD-034 (sleep rating converted at the boundary), AD-035 (Energia Rules v4). Confirmed lessons: none in the store.

---

## Architecture Overview

Three layers change, in this order: the design system (`daruma-web/src/components`, `index.css`, `.storybook`), the backend read and write answers (`com.lcs.daruma`), then the screens that compose both. Every rule a user sees (Energia, week scoping, suggestions, relative days, mood reason, record feedback) runs in the backend; the front formats and lays out, and its formatting helpers and week-grid marks are pure, unit-tested `.ts` modules.

```mermaid
flowchart TD
    subgraph web[daruma-web]
      DS[components/ design system<br/>tokens · type · icons · components] --> Screens[features/*View]
      Fmt[lib/ formatters<br/>duration · notices] --> Screens
      Grid[features/week/utils/weekGrid] --> Screens
      Pages[features/*Page containers] --> Screens
      Pages --> Hooks[api/services hooks]
    end
    Hooks -->|POST /sleep, /checkin| Ctrl[sleep/checkin controllers]
    Hooks -->|GET /home, /week, /sheet| CharCtrl[character controllers]
    MCP[mcp tools registrar_noite / registrar_checkin] --> RFS
    Ctrl --> RFS[character.service.RecordFeedbackService]
    RFS -->|view before| CS[CharacterService]
    RFS -->|write| SS[SleepService / CheckinService]
    RFS -->|view after| CS
    CharCtrl --> CS
    CS --> Engine[character.model engines<br/>StatusEngine Rules v4 · Suggestions · Companion]
```

```mermaid
sequenceDiagram
    participant PWA as Night form
    participant C as SleepController
    participant R as RecordFeedbackService
    participant CS as CharacterService
    participant S as SleepService
    PWA->>C: POST /api/daruma/sleep {night?, slept, woke, wakeFeeling}
    C->>R: recordNight(player, command)
    R->>CS: view(player) → Energia before
    R->>S: record(player, command) → SleepRecordedResponse
    R->>CS: view(player) → Energia after, Sono week of the night
    R-->>C: SleepRecordedResponse + energiaBefore/After, shortfallMinutes, sleepWeek
    C-->>PWA: 200
    PWA->>PWA: navigate("/", {recorded: nightNotice(answer)})
```

---

## Code Reuse Analysis

### Existing Components to Leverage

| Component | Location | How to Use |
| --------- | -------- | ---------- |
| Storybook 9 setup | `frontend/.storybook/{main.ts,preview.tsx,vitest.setup.ts}`, `frontend/vite.config.ts` (project `storybook`) | Copy the shape: addons docs, a11y, vitest; `a11y: { test: "error" }`; no i18n (daruma is pt-BR only); decorator paints `bg-background p-4` |
| Typography pattern | `frontend/src/components/typography/base/{Text,Heading,typographyVariants}.ts(x)` | Same API (`as`, `variant`, `numeric`), roles extended with `stat`, `tab`, `option` |
| Lint bans | `daruma-web/eslint.config.js` (`PALETTE_CLASS`, `TYPOGRAPHY_CLASS`) | Add `SPACING_CLASS` beside them |
| Sprite generator | `.specs/features/daruma-habitos/assets/sprites/generate.py` (`Spr`, outline `3b2a2a`, rect runs) | Same approach for the 32×32 icon |
| Record notice plumbing | `daruma-web/src/lib/recordedNotice.ts` | Keeps router state; the message becomes `{ title, detail? }` |
| Character read | `CharacterService.view`, `HomeResponse.of`, `WeekResponse.of` | Extended, not replaced |
| Narration | `mcp/tool/DarumaNarration.java` | New sentences for check-in and the Energia line |
| Test harness | `daruma-web/src/test/*` fixtures and `*.handlers.ts`; backend `AbstractDarumaIT`, golden test | Fixtures follow the contract in T19 |

### Integration Points

| System | Integration Method |
| ------ | ------------------ |
| `daruma-openapi.json` | Regenerated in each backend task that changes a request or response (`DarumaOpenApiSnapshotIT -Dopenapi.update=true`) |
| CI `daruma-web` job | Installs Playwright Chromium (cached, same steps as the `frontend` job) before `pnpm test` |
| `checkin_facts.sleep_quality` | Unchanged column, unchanged meaning (Hooper); conversion at the edges (AD-034) |

---

## Design system

### Tokens (`daruma-web/src/index.css`)

Two layers: palette primitives (`--pal-*`, never used by components) and semantic tokens exposed to Tailwind through `@theme inline` as `--color-<token>`. Components use only semantic classes (`bg-action`, `text-ink-muted`). Starting values below; the contrast test (T2) decides, and a value moves only if the test says so.

| Token | Meaning | Start value |
| ----- | ------- | ----------- |
| `background` | the night page | `#1c1626` |
| `surface` | parchment panel | `#f1e1bf` |
| `surface-sunken` | meter track, disabled button, pressed rating | `#d9c08c` |
| `foreground` / `foreground-muted` | text on the night | `#f6ead8` / `#b9a9c9` |
| `ink` / `ink-muted` | text on parchment | `#3a2a2a` / `#6b5442` |
| `border` | pixel outline and raised shadow | `#3a2a2a` |
| `border-on-night` | outline of controls sitting on the night | `#e0b04a`-ish gold, distinct value from `accent` (e.g. `#c99a3a`) |
| `ring` | focus outline | `#f6ead8` |
| `action` / `action-foreground` | the primary button | `#b8402a` / `#fff7ea` |
| `danger` / `danger-foreground` | destroy | `#7f1d16` / `#fff1ea` |
| `accent` / `accent-foreground` | selected, active tab, reward | `#e0b04a` / `#2a1f1f` |
| `health` | Saúde | `#4f7f2e` |
| `energy` | Energia | `#d0761f` |
| `habit` | habit and attribute progress | `#3f6fa8` |
| `good` | goal reached, success, good end of a scale | `#5f9a35` |
| `bad` | Fadiga, Estresse | `#8a4a9a` |

`pixel-panel` no longer redefines `--foreground`/`--destructive`: inside a panel, components use `ink`, `ink-muted`, `danger` directly. `color-scheme: light` is set on `.pixel-panel` so native date/time/select glyphs are dark on parchment.

Units and elevation:

```css
:root { --px: 2px; }
@utility pixel-border { box-shadow: 0 calc(-1*var(--px)) 0 0 var(--border), 0 var(--px) 0 0 var(--border),
  calc(-1*var(--px)) 0 0 0 var(--border), var(--px) 0 0 0 var(--border); }
@utility pixel-raised { /* pixel-border + 0 calc(2*var(--px)) 0 0 var(--border) */ }
@utility pixel-pressed { /* pixel-border + inset var(--px) var(--px) 0 0 var(--border); translate: 0 calc(2*var(--px)) */ }
@utility font-pixel-safe { font-variant-ligatures: none; font-synthesis: none; -webkit-font-smoothing: antialiased; }
```

Spacing: Tailwind's default 4-px scale; allowed steps for gap/padding/margin/space: 0, 1, 2, 3, 4, 6. Roles: 4 inside an item (`gap-1`), 12 between items (`gap-3`), 16 between blocks and the panel padding (`gap-4`, `p-4`), 24 between panels (`gap-6`). Arbitrary values (`pb-[calc(...)]`) stay allowed for safe-area math.

### Type scale (`components/typography/typeScale.ts` + `@theme` tokens)

| Role | Family | Size / line / weight | Notes |
| ---- | ------ | -------------------- | ----- |
| display | pixel | 48 / 48 / 400 | login brand only |
| headline | pixel | 32 / 36 / 400 | `PageHeader` title |
| title | pixel | 24 / 28 / 400 | panel titles |
| stat | pixel | 24 / 24 / 400, tabular | hero numbers (Energia value, notice points) |
| option | Nunito | 18 / 24 / 800, tabular | rating digits |
| body | Nunito | 16 / 24 / 400 | running text |
| label | Nunito | 15 / 20 / 700 | field labels, row labels, buttons |
| secondary | Nunito | 14 / 20 / 400, `ink-muted`/`foreground-muted` by context | captions of rows |
| tab | Nunito | 13 / 16 / 700 | nav tabs |
| caption | Nunito | 12 / 16 / 400 | anchors, axis ends |

`typeScale.ts` exports the table as data (`TYPE_SCALE: Record<Role, { family: "pixel" | "nunito"; size: number; leading: number; weight: number; tabular: boolean }>`); `typographyVariants` maps each role to literal classes (`text-title font-pixel`), and a unit test checks the invariants (pixel ⇒ size ≥ 24 and weight 400) and that `index.css` declares `--text-<role>: <size>px` and its line height for every role. Only `@fontsource/pixelify-sans/400.css` is imported. `numeric` adds `tabular-nums` only. `Heading` takes `level` and `variant` (default `title`); `Text` takes `as`, `variant`, `numeric`, `className`.

Secondary text colour: `Text` variants `secondary` and `caption` apply `text-muted`, where `--color-muted` is set to `foreground-muted` on the page and redefined to `ink-muted` inside `.pixel-panel` (the one context switch the system has, documented in the README).

### Icons (`components/icon/`)

`icons.ts` holds each icon as a list of `[x, y, w, h]` rects on an 8×8 grid: `chevron-left`, `chevron-right`, `chevron-down`, `check`, `x`, `arrow-left`. `Icon({ name, size = 16 | 24, label? })` renders `<svg viewBox="0 0 8 8" shape-rendering="crispEdges" fill="currentColor">`, `aria-hidden` unless `label` (then `role="img"` + `aria-label`).

### Components (each with `Xxx.stories.tsx` and, where the spec asserts behaviour, `Xxx.test.tsx` in jsdom)

| Component | Location | Interface | Notes |
| --------- | -------- | --------- | ----- |
| `Button`, `LinkButton` | `components/button/` | `variant: primary \| outline \| danger`, `block`, `disabled` | `pixel-raised`; `active:` → pressed utility; disabled = `bg-surface-sunken text-ink-muted`, no opacity |
| `Panel` | `components/panel/` | `title?`, `tone: default \| danger \| success` | inset 1 `--px` of `accent` / `danger` / `good` |
| `Notice` | `components/feedback/` | `tone: success \| error`, `title`, `detail?` | Panel tone success/danger, check/x icon, `role` status/alert |
| `EmptyState` | `components/feedback/` | `message`, `action?: { to, label }` | |
| `LoadingState` | `components/feedback/` | none | Companion normal (animal `cat` before the player is known), CSS `steps(2)` blink, `role="status"` |
| `Companion` | `components/companion/` | `animal`, `mood`, `scale?` | `onError` → `<animal>-normal.svg`; `mood.toLowerCase()` in `spritePath` |
| `Meter` | `components/meter/` | `label`, `caption`, `value?`, `max?`, `tone: energy \| health \| habit \| bad` | goal reached on `habit` → `good` |
| `RatingField` | `components/form/` | `max`, `anchors`, `goodEnd: "min" \| "max"` | option role digits; selected = `pixel-pressed bg-accent` |
| `FormField`, `SelectField`, `TimeField` | `components/form/` | as today + `TimeField` (type time) | `appearance-none` + chevron-down icon on select |
| `ActionRow` | `components/list/` | `to`, `label`, `detail?`, `status: "done" \| "todo"`, `secondaryAction?: { to, label }` | the Hoje "mission" row: whole row is the link, check or chevron on the right, `min-h-11` |
| `PageHeader` | `components/navigation/` | `title`, `back?: { to, label }` | `h1` headline; back = arrow-left + "Voltar para <label>" |
| `NavBar` | `components/navigation/` | `tabs: { to, label }[]`, `activeTo` | fixed, opaque `bg-background`, `border-on-night` top line, safe-area padding; the active tab gets `bg-accent` and `aria-current="page"` |
| `activeTab(pathname)` | `components/navigation/activeTab.ts` | `(pathname: string) => TabPath` | parent mapping of spec UIR-02 AC14; unit-tested |
| `Sparkline` | `components/chart/` (replaces `AreaChart`) | `label`, `points: { label, value }[]` (oldest first, nulls dropped before), `format: (n) => string` | height 48 px, columns 1 unit wide per point with `crispEdges`, y domain `min − 10% of span` to `max`; ends written "first → last"; fewer than two points → only the formatted value |

The README (`components/README.md`) has one section per token group (colour table with meanings, type roles, spacing roles, `--px`, elevation and pressed), the icon list, and per component its props, variants and when to use it; it closes with the rules (one primary per screen, role decides font, colour by meaning).

---

## Backend changes

### Check-in scale (AD-034)

- `checkin.model.SleepQualityScale` (new, pure): `static int toStored(int told)` = `8 - told`, `static int toTold(int stored)` = `8 - stored`, both for 1..7.
- `CheckinController` and `CheckinTools` pass `toStored(...)` into `RecordCheckinCommand` (which keeps the Hooper meaning, javadoc updated).
- `CheckinResponse.from` answers `toTold(stored)`; `RecordCheckinRequest` javadoc and OpenAPI description say 1 = péssima … 7 = muito bem.
- `CheckinTools` schema text "Qualidade do sono: 1 péssima a 7 muito bem."; description updated; `DarumaNarration.checkin` per spec UIR-03 AC5 (it reads the told value from the response).

### Energia (AD-035)

`StatusEngine.energia(lastNight, nights, firstRecordedNight, rules)`:

```
window = lastNight .. lastNight − 13
recorded = nights in window
mean = recorded.isEmpty ? 0 : Σ debt(recorded) / |recorded|
for each night n in window:
  debt(n) = recorded(n) ? debt : (n ≥ firstRecordedNight ? mean : 0)
recent = Σ debt over nights 1..7; older = Σ debt over nights 8..14
if no recorded night in 1..7 → sem dados
value = clamp(100 − 8·recent − 4·max(0, older − 5))
```

`EnergiaState` gains `imputedNights` (count of unrecorded nights counted by the mean in 1..14). `Rules.CURRENT.version` → 4; `CharacterEngineGoldenTest` re-baselined with the version bump (its own guard). The Energia reason (`HomeResponse.energia`) formats hours as "2 h 24" through a backend `Durations.hoursAndMinutes(double hours)` (`character.model`), and appends the imputed note.

### Record feedback (`character.service.RecordFeedbackService`)

```java
public SleepRecordedResponse recordNight(PlayerRef ref, RecordSleepCommand command)
public CheckinResponse recordCheckin(PlayerRef ref, RecordCheckinCommand command)
```

Both `@DarumaTransactional`; `recordNight` reads `view` before, delegates to `SleepService.record`, reads `view` after and returns `answer.withFeedback(energiaBefore, energiaAfter, shortfallMinutes, sleepWeek)`. Shortfall = `max(0, needMinutes − durationMinutes)` from `Rules.CURRENT`. `sleepWeek` = `SleepWeekResponse(weekStart, done, target, good)` from `weeks.week(Habit.SLEEP, mondayOf(night))` after the record. `recordCheckin` delegates and returns `answer.withStatus(fadiga, estresse)` from `view` after (`status.fadiga()` rounded; `status.estresse()` rounded, nullable). Controllers and the two MCP tools switch to it; `DarumaNarration.sleep` appends "Energia a → b." when both are present.

Response additions (records stay flat; one public type per file):

| Record | New fields |
| ------ | ---------- |
| `SleepRecordedResponse` | `@Nullable Integer energiaBefore`, `@Nullable Integer energiaAfter`, `int shortfallMinutes`, `@Nullable SleepWeekResponse sleepWeek` |
| `SleepWeekResponse` (new, `sleep.response`) | `LocalDate weekStart, int done, int target, boolean good` |
| `CheckinResponse` | `@Nullable Integer fadiga`, `@Nullable Integer estresse` |

### Home (`HomeResponse`, `TodayResponse`, `CompanionResponse`)

| Record | Shape |
| ------ | ----- |
| `HomeResponse` | adds `LocalDate gameDay` |
| `CompanionResponse` | adds `@Nullable String reason` (U12, built beside `Companion.mood`) |
| `TodayResponse` | `LocalDate expectedNight` (gameDay − 1), `boolean anyNight`, `@Nullable TodayNightResponse night`, `@Nullable CheckinResponse checkin` (told scale; replaces the boolean), `@Nullable String wakeTarget` (HH:mm of today), `@Nullable String lastSleptAt` (HH:mm of the most recent recorded night, in its zone), `@Nullable PlannedRoutineResponse routine`, `int workouts`, `int pages` |
| `TodayNightResponse` | adds `String sleptAt`, `String wokeAt` (HH:mm in the night's zone), `int wakeFeeling` |
| `PlannedRoutineResponse` (new) | `String code, String name` (name from `TrainingConfigService`; `CharacterService.home` passes the code → name map) |
| `HabitResponse` | adds `String name` (sentence case from `Habit.displayName()`); `folgas` becomes `@Nullable Integer` (null outside the current week) |
| `AchievementResponse` | text of GOOD_WEEK: "Semana de dd/MM: boa de <label>" (built in `CharacterEngine`) |

### Week (`WeekResponse`)

- adds `LocalDate gameDay`, `boolean current` (start == mondayOf(gameDay)).
- `suggestions` = `current ? state.suggestions() : List.of()`.
- `summary`: current week → as today (ending week on Sunday, else last closed); a closed week (sunday < gameDay's monday) → `summary(view, monday)`; a future week → null.
- `habits(weeks, monday, current)` passes `folgas = current ? balance : null`.
- `DayNightResponse` adds `@Nullable String wokeAt` and `@Nullable String wakeTarget` (target of `night + 1`, the one `NightScoring.wakeDrift` uses).
- `WeekSummaryResponse` adds `@Nullable Integer saudeAfter` (Saúde at the end of that week).

### Server sentences

- `character.model.RelativeDay.of(LocalDate date, LocalDate today)` → "hoje" / "amanhã" / "dd/MM"; used by `ConditionEngine` exits ("Passa hoje, ou ...") and `Suggestions` ("Evite treinar quadríceps até hoje."). Needs `today` where the condition texts are built; `ConditionEngine` already runs for a game day.
- `Suggestions.of` takes `Map<LocalDate, String> plans`; training line per U10 with short weekday names (`TextStyle.SHORT` pt-BR, trailing "." removed: "seg", "ter").

### Front data and screens

- `api/dtos.ts`, `*.handlers.ts`, `src/test/*Fixture.ts` follow every contract change in one task (T19) so screen tasks start green.
- `lib/duration.ts`: `formatDuration(minutes)`, `nightDuration(slept, woke)` (minutes across midnight), `withUnit(value, unit)` (NBSP). `lib/numbers.ts` `formatNumber` for integers too. `lib/recordedNotice.ts`: `nightNotice(answer)`, `checkinNotice(answer)` return `{ title, detail? }`; router state carries that object.
- `features/week/utils/weekGrid.ts`: `weekGrid(days, gameDay)` → per day `{ date, label, marks: { night, checkin, training, reading }, detail: string[] }` (U9); unit-tested; `AgendaPanel` renders rows as disclosure buttons (`aria-expanded`).
- `features/home/utils/todayRows.ts` is not needed: the Hoje panel maps API fields one to one with copy; its decisions are asserted in `HomePage.test.tsx`.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Old client sends the old sleep direction | Not detectable (same field, same range); window closes at next app open (autoUpdate) | Accepted risk, one user (spec assumption) |
| Sprite 404 / unknown mood | `Companion` `onError` → normal sprite, once (guard against loops) | Companion always visible |
| Record answer lacks Energia (sem dados) | Notice shows only the first line | No "null → null" text |
| Home fetch fails on `/noite` | The form still works with empty prefill | Form usable offline-first as before |
| Storybook browser missing in CI | CI step installs Chromium (cached) | Job fails loudly instead of skipping |

---

## Risks & Concerns

| Concern | Location (file:line) | Impact | Mitigation |
| ------- | -------------------- | ------ | ---------- |
| `Habit.label` doubles as the tool lookup key | `character/model/Habit.java:26` | Capitalising it would break `usar_folga`-style matching | New `displayName()`; label untouched (U23) |
| Golden test pins every rule value | `CharacterEngineGoldenTest` | Energia change fails it | Bump to v4 and re-baseline in the same task, as its javadoc requires |
| Record feedback doubles the character computation on writes | `RecordFeedbackService` | Write latency ~2× a Home read | Writes are rare; the p95 budget (daruma-habitos U23) is for reads; `CharacterPerformanceIT` untouched |
| Many server strings asserted by ITs and the narration test | `HomeIT`, `WeekIT`, `DarumaNarrationTest` | Copy changes ripple into tests | Each task updates the assertions it changes; never loosened |
| `pixel-panel` overrides tokens today | `daruma-web/src/index.css` | Renamed tokens could leave stale overrides | T2 rewrites the utility; the token test fails on an unknown token |
| Storybook adds a browser project to `pnpm test` | `daruma-web/vite.config.ts`, CI | Slower gate, needs Chromium locally | Same setup as `frontend`, which already runs locally and in CI |
| `react-refresh/only-export-components` and `local/component-logic-cap` | `eslint.config.js` | Larger views (Home, Week) may pass 60 lines | Extract hooks/utils per the existing rule; never disable |

---

## Tech Decisions (only non-obvious ones)

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Living reference | Storybook 9 (as `frontend`), not a `/design` route | Same tool and a11y gate as the sibling app (AD-033) |
| Where the sleep conversion lives | At the API/MCP boundary, stored column untouched | No migration; past rows keep their meaning (AD-034) |
| Feedback orchestration | `RecordFeedbackService` in `character.service` | `CharacterService` already depends on the write services; the reverse would be a cycle |
| DS assertions | jsdom unit tests on DOM/role/class + a tooling test over `index.css` | Deterministic proof lines; stories stay the catalog with a11y |
| Muted text colour | One `muted` context token redefined inside `.pixel-panel` | Secondary text reads right on both surfaces without a prop |
| Chart | Stepped `Sparkline` replaces `AreaChart` | Review DS-12/DN-8/DN-9: values at the ends, no empty months |
