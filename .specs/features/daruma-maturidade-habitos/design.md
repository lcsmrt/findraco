# Daruma: habit maturity and focus habit Design

**Spec**: `.specs/features/daruma-maturidade-habitos/spec.md`
**Status**: Approved (unattended run, user: "pode seguir até o final")

---

## Architecture Overview

Maturity is derived, like every other value: the pure engine recomputes it from the facts on each read. The only
new stored fact is the focus choice (append-only, like folgas). The rule "may add a focus" runs in the service
against the engine's view, under the player's write lock (the `FolgaService` pattern).

```mermaid
flowchart TD
    F[sleep_facts / workout_sessions / reading_facts] -->|effective fact + first recorded local time| CI[CharacterInput]
    FF[focus_facts] -->|FocusInput events| CI
    CI --> CE[CharacterEngine]
    CE --> WE[WeekEngine: weeks, folgas]
    WE -->|funded folga days| ME[MaturityEngine]
    CE --> ME
    ME --> FE[Foci: replay + Consolidado drop]
    ME --> CS[CharacterState.maturity]
    FE --> CS
    CS --> HR[HomeResponse.maturity / canAddFocus]
    CS --> MCP[ver_personagem narration]
    POST[POST/DELETE /api/daruma/focus, MCP focar_habito] --> FS[FocusService]
    FS -->|view, lockForWrite| CE
    FS --> FF
```

---

## Code Reuse Analysis

| Component | Location | How to use |
| --------- | -------- | ---------- |
| Effective-fact queries | `SleepFactRepository.effective`, `WorkoutRepository` (`WITH e AS (SELECT DISTINCT ON ...)`), `ReadingRepository.effective` | Add the first recording of the same `entry_key`: `(SELECT min(x.recorded_at) FROM <table> x WHERE x.player_id = f.player_id AND x.entry_key = f.entry_key)`, converted to `LocalDateTime` in the fact's `time_zone` |
| Week judging | `WeekEngine` (`countingDays`, `HabitWeek.fundedFolgaDays`, `mondayOf`, `closed` = today after Sunday) | Repetitions start from the same counting days; folgas from the funded days |
| Write under lock | `FolgaService.use` (`players.lockForWrite`, `characters.view`, `FactStamp.of`) | `FocusService` copies it |
| Append-only fact table | `folga_uses` (V3), `FolgaUseRepository` | `focus_facts` and `FocusRepository` |
| Refusal | `CharacterExceptions.FolgaRefusedException`, `DarumaProblemType.ofSlug` | `FocusNotStableException`, 409, slug `focus-not-stable` |
| Rules versioning | `Rules.CURRENT`, `CharacterEngineGoldenTest` | `Rules.Maturity`, version 7, a v7 golden entry |
| MCP tools | `DarumaCharacterTools` (`usar_folga`), `DarumaNarration` | `focar_habito`; maturity lines in `ver_personagem` |
| Início | `features/home/components/HabitsPanel.tsx`, `CompanionPanel.tsx`, `useHomeService`, `home.handlers.ts` | Maturity rows and focus actions in the Hábitos panel |

---

## Components

### Fact inputs carry their first recording

- `SleepNight`, `WorkoutInput`, `ReadingInput` gain a last component `LocalDateTime firstRecorded`: the first
  `recorded_at` of the fact's `entry_key`, in the zone stored on the effective fact. A correction (same key) keeps
  the first time; a removal already drops the fact.
- Every constructor site in main and test code passes it (tests: a time on the fact's own day, so existing
  scenarios stay on time).

### Rules v7

```java
public record Maturity(
        Map<Habit, Integer> referencePerWeek,   // SLEEP 7, TRAINING 4, READING 7
        List<Integer> stageStarts,              // [0, 10, 30, 66]: Novo, Em formação, Estável, Consolidado
        int onTimeDaysAfter,                    // 1: by the end of the game day after the fact's day
        LocalTime dayRollover) {}               // 04:00, the game day's rollover (NightClock)
```

`Rules` gains `Maturity maturity` (last component); `CURRENT.version` = 7; `CharacterEngineGoldenTest` gets a v7
entry whose summary adds each habit's score and the foci.

### MaturityStage (enum, model)

`NOVO("Novo")`, `EM_FORMACAO("Em formação")`, `ESTAVEL("Estável")`, `CONSOLIDADO("Consolidado")`;
`static MaturityStage of(int score, List<Integer> starts)` = the last start ≤ score.

### MaturityEngine (pure, `character.model`)

- **Input**: today, the effective nights with their `NightScore`, sessions, readings, `WeekEngine` (funded folga
  days per habit and week), focus events, rules.
- **On time**: `firstRecorded < day.plusDays(1 + onTimeDaysAfter).atTime(dayRollover)`, where `day` is the fact's
  day (a night's date for Sono). For a day with several facts (two sessions, two readings), the day is on time
  when any of its facts that make it count is on time; for Leitura, the day counts on time when the on-time
  readings of that day sum ≥ 1 page.
- **Repetitions**: Sono = good nights recorded on time; Treino = days with a session recorded on time; Leitura =
  days with ≥ 1 page recorded on time.
- **Weeks**: from the Monday of the habit's first fact to the current week. For each closed week:
  `score = max(0, score + reps - max(0, reference - reps - fundedFolgas))`. The open week adds its reps and
  subtracts nothing.
- **Output per habit** `HabitMaturity(habit, score, stage, @Nullable Integer pointsToNext, @Nullable MaturityStage next)`:
  `pointsToNext` = next start - score, null at Consolidado. The engine keeps the score after each week to answer
  `reachedConsolidadoSince(habit, day)`.
- **Worked values** (rules v7):
  - Treino, week of 2026-11-30 closed: sessions Mon, Tue, Wed recorded on their day, Thu recorded Sat 10:00 (late,
    deadline Sat 04:00) → reps 3, missed 4 - 3 = 1 → score 2, Novo, 8 to Em formação.
  - Next week with no session: max(0, 2 - 4) = 0.
  - Sono week closed: 5 good nights on time + 1 funded folga → missed 1 → +5 - 1 = 4.
  - On-time edge: night 2026-11-30, first recorded 2026-12-02T03:59 local → on time; 04:00 → late.
  - Open week: last closed score 10, 2 reps on time so far → 12, Em formação.
  - Stages: 9 Novo (1 to next), 10 Em formação, 29 Em formação (1), 30 Estável, 65 Estável (1), 66 Consolidado (null).
  - The 2025 books (readings recorded 2026-12-10) give no point.

### Foci (in `MaturityEngine` or a small `FocusEngine`)

- `FocusInput(Habit habit, boolean add, Instant recordedAt, LocalDate day)` in `CharacterInput` (new last
  component `focus`).
- Replay in `recordedAt` order: add appends when absent; remove drops. Then a focus whose habit reached
  Consolidado (a closed-week score or the open week's running score ≥ 66) in a week whose Monday is on or after the
  Monday of its add day leaves the foci.
- `canAddFocus` = every current focus is Estável or above (true with no focus).
- `CharacterState` gains `List<HabitMaturity> maturity`, `List<Habit> foci`, `boolean canAddFocus`.

### focus_facts (migration `V7__habit_focus.sql`)

Same columns as `folga_uses` (`player_id`, `entry_key`, `recorded_at`, `time_zone`, `schema_version`,
`rules_version`, `source`, `idempotency_key`) plus `habit varchar(16) NOT NULL CHECK (habit IN ('sleep','training','reading'))`
and `action varchar(8) NOT NULL CHECK (action IN ('add','remove'))`; FK to `players` ON DELETE CASCADE; index
`(player_id, recorded_at)`. Named constraints as V3 does. Entry key: `focus:<habit>:<epoch millis>`.

### FocusService (`character.service`)

- `add(ref, habit, source, now)`: lock, view; already a focus → return the foci unchanged, store nothing (HAB-12);
  `!canAddFocus` → `FocusNotStableException` (409, slug `focus-not-stable`, detail
  "Seu foco atual ainda não está Estável."); else insert `add`.
- `remove(ref, habit, source, now)`: not a focus → unchanged; else insert `remove`.
- Returns `FociResponse(List<String> foci)` (habit codes, in focus order).

### FocusController

- `POST /api/daruma/focus` body `ChooseFocusRequest(@NotBlank @Size(max=16) String habit)` → `FociResponse`.
- `DELETE /api/daruma/focus/{habit}` → `FociResponse`.
- Unknown habit → the existing bad-input problem (as `usar_folga` does with `Habit.parse`). Routes in
  `CharacterRoutes.FOCUS`; OpenAPI snapshot regenerated.

### Responses

- `HomeResponse`: drop `saude`; add `List<HabitMaturityResponse> maturity` (foci first, in focus order, then the
  others in `Habit` order) and `boolean canAddFocus`.
  `HabitMaturityResponse(String habit, String name, String stage, int score, @Nullable Integer pointsToNext, @Nullable String nextStage, boolean focus)`.
- `WeekSummaryResponse`: drop `saudeChange` and `saudeAfter`. `WeekEngine` still computes Saúde (no reader).

### MCP

- `ver_personagem`: no "Saúde"; adds "Hábitos: Treino (foco) Novo, 2 pontos, faltam 8 para Em formação; Sono
  Novo, 0 pontos, faltam 10 para Em formação; ..." and, with no focus, "Nenhum hábito em foco.".
- Week narration: no "Saúde" change.
- New tool `focar_habito(habito, acao)` where `acao` is `adicionar` (default) or `remover`; answers
  "Foco: Treino." / "Nenhum hábito em foco." or the refusal text. Registered like `usar_folga`; tool scope lists
  updated.

### daruma-web

- Remove the Saúde meter (`CompanionPanel`), the Saúde line (`SummaryPanel`, `saudeLine.ts` + test), the DTO
  fields and fixtures, and their copy.
- `useFocusService`: `useAddFocus`, `useRemoveFocus` mutations; on success invalidate the home query; a 409 shows
  the problem detail through the app's existing mutation feedback. MSW handlers `focus.handlers.ts`.
- Hábitos panel: a maturity row per habit (name, stage, "faltam N para <próximo>" or "Consolidado"), the foci first
  marked "Foco"; "Focar" on a non-focus habit when `canAddFocus`; "Tirar foco" on a focus. With no focus, the panel
  starts with "Escolha um hábito para focar." Copy in `copy/pt-BR.ts`.
- Release `0.2.0-beta.7`.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Add focus while a focus is below Estável | 409 `focus-not-stable` | "Seu foco atual ainda não está Estável." |
| Unknown habit | existing bad-input problem (400/422 as `usar_folga`) | the habit list |
| Add an existing focus / remove a non-focus | 200, foci unchanged, nothing stored | none |
| Two adds at once | `lockForWrite` serializes; the second sees the first | none |

---

## Risks & Concerns

| Concern | Location | Impact | Mitigation |
| ------- | -------- | ------ | ---------- |
| ~45 constructor sites of the fact records | tests under `character`, `training`, `reading` | Mechanical churn | One task (T1), done first, tests keep their behaviour with an on-time time |
| `min(recorded_at)` per key in three hot queries | effective queries | Read cost on every view | Indexes `(player_id, entry_key, recorded_at)` already exist; `CharacterPerformanceIT` guards it |
| Saúde keeps being computed with no reader | `WeekEngine.computeSaude` | Dead-ish code until the redesign | Kept on purpose (spec: hidden, not removed) |
| A focus added under old rules may break the "Estável" gate after a rules change | foci replay | A stored add is never re-judged | Accepted: foci are the player's facts |

---

## Tech Decisions

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Where "on time" is judged | Pure engine, from a local first-recorded time the repository supplies | The rule stays unit-testable; the repository only converts |
| Focus storage | Append-only add/remove facts, replayed | Same pattern as every Daruma fact; recomputable |
| Saúde | Removed from responses, kept in the engine | Spec: hidden until its own redesign |
