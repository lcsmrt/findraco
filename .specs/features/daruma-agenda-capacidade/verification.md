# Daruma: agenda capacity verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 5fcad269 (HEAD 69917d34 adds only `proofs.md`)
**Verifier**: independent sub-agent (author != verifier)

Own examples ran at HEAD as a throwaway `AgendaEngine`/`AgendaHistory` unit test, then deleted:
a done untimed reading at 23:45 and at 20:00 today; now (20:00) inside a 19:00-21:00 block; Plantão Friday
22:00-02:00 against Saturday's derived sleep; Sunday with wake 09:00 and Monday's 06:00; two sleep series where the
later change has the earlier start; a Treino planned at the habit time with the habit time changed after 00:00.
The now-inside-a-block, Saturday clash and varying-wake examples came out right. The rest are findings 1-3.

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `AgendaEngineTest#sleepIsDerivedFromTheNextWakeTarget` | yes - 07:00, 06:00 and no target each fix start and end; placement on the day is held by C8/C10/C21 |
| C2 | `AgendaToolsIT#horarioSonoSeriesChangesEveryNightFromItsStart` | yes - nights before the start and off-series weekdays keep the derived sleep; misses a second series (finding 2) |
| C3 | `AgendaToolsIT#horarioSonoOnOneDayChangesOnlyThatNight` | yes |
| C4 | `AgendaMoveIT#aSleepBlockIsNeverMovable` | yes - series and single: movable false, no days, 409 move-not-allowed on both |
| C5 | `AgendaToolsIT#removerSonoDropsOneNightOnly` | yes |
| C6 | `AgendaToolsIT#removingTheSleepSeriesIsRefused` | yes - three call shapes refused, sleep unchanged, series row kept, 422 type and status |
| C7 | `AgendaToolsIT#aRecordedNightKeepsThePlannedSleep` | yes |
| C8 | `AgendaEngineTest#freeTimeIsTheDayMinusEveryBlock` | yes - spec Friday 380, overlap once, a block past midnight counts its part |
| C9 | `AgendaEngineTest#aBlockAcrossMidnightCountsItsPartOnEachDay` | partly - Friday's count is asserted; Saturday's is not, and its 00:00-02:00 part sits inside the derived 00:00-07:00 sleep, so Saturday counts the same whether the part counts or not (finding 4) |
| C10 | `AgendaEngineTest#todayCountsFromNow` | yes - ignoring now gives 960, not 180; a block that holds the current minute is not tried (own example: correct) |
| C11 | `AgendaEngineTest#aPastDayHasNoFreeTime` | partly - free null holds; "no over minutes" is asserted on a day that is not overloaded, so it would pass if a past day reported over (finding 5) |
| C12 | `AgendaWeek.stories.tsx` `Does Not Fit` | partly - holds the row copy "Não cabe: passa 1h30" from story data; the rule that yields `overMinutes` is held by `AgendaEngineTest#anOverloadedDayReportsHowMuchPassesTheDay`, which no check names and no proof runs (finding 6) |
| C13 | `agendaLayout.test.ts` `places a block on the 24-hour bar` | yes - left and width of three blocks, including 00:00 and 24:00 ends |
| C14 | `AgendaWeek.stories.tsx` `Clash` | yes for the row; the day's `clash` flag is computed in C15's test |
| C15 | `AgendaEngineTest#overlappingBlocksBothClash` | yes - both clash, the non-overlapping Lazer and Sono do not, day flag true |
| C16 | `AgendaEngineTest#touchingBlocksDoNotClash` | yes - Sono ends 07:00 where Trabalho begins; a `<=` mutation fails it |
| C17 | `DayView.stories.tsx` `Normal` | yes - 00:00, 12:00 and 24:00 marks |
| C18 | `DayView.stories.tsx` `Continues Tomorrow` | yes |
| C19 | `DayView.stories.tsx` `From Yesterday` | yes |
| C20 | `DayView.stories.tsx` `Whole Block` | yes - hidden before the tap, "sex 22:00 - sáb 02:00" after; the first-day part is held by `agendaLayout.test.ts` `reads the whole block of a part that crosses midnight` |
| C21 | `WeekIT#saturdaySleepShowsOnNextWeeksSunday` | yes - Sunday of the next week carries 00:00-06:00, fromPrevious, full start and end |
| C22 | `AgendaHistoryIT#everyChangeIsKept` | yes - 14 changes in order, moments, before and after on create, edit, cancel, retime, move, delete, series end/continue/remove, habit time |
| C23 | `AgendaHistoryIT#aDaysPlanIsAsItStoodAtMidnight` | yes on its case - a UTC midnight or "now" mutation fails it; the case is a block with its own time, not a habit-timed one (finding 3) |
| C24 | `AgendaHistoryIT#editingAPastDayKeepsItsPlan` | yes on its case (same gap as C23) |
| C25 | `AgendaHistoryIT#theHistoryHasNoRouteOrTool` | yes |
| C26 | `AgendaEngineTest#aBlockEndingAtMidnightStaysOnItsDay` | yes - a `>=` mutation puts it on Saturday and fails |
| C27 | `AgendaEngineTest#sleepPiecesTouchingDoNotClash` | yes |
| C28 | `AgendaEngineTest#todayAfterEveryBlockIsTheRestOfTheDay` | yes |
| C29 | `AgendaEngineTest#todayLeavesOutADoneUntimedBlock` | yes - judged in round 2 by the orchestrator (not its author): the same day with the reading open reads over 15, so counting a done block would fail it |
| C30 | `AgendaEngineTest#aFinishedBlockAcrossMidnightIsDoneOnBothDays` | yes - round 2: the second part is asserted done with the first day's session and not done without it |
| C31 | `AgendaToolsIT#aLaterSleepChangeWinsFromItsOwnStartEvenWhenItStartsEarlier` | yes - round 2: nights after the first series' start must read 22:00; latest-start precedence would read 23:00 |
| C32 | `AgendaHistoryIT#aHabitTimedWorkoutKeepsTheHabitTimeItHadWhenTheDayBegan` | yes - round 2: the plan must carry 18:30 while the live agenda reads 19:30; a dropped or live habit time fails it |
| C33 | `AgendaEngineTest#anOverloadedDayReportsHowMuchPassesTheDay` | yes - round 2: computes over 60 from blocks the engine lays out, the rule half C12's story does not hold |

## Deviations judged

- B1 (5) a finished workout across midnight shows `done` false on its second-day part: the day before shows the
  check, the next day the same block reads not done. The spec's model is one event read as one thing on both days
  (MID story, "a block across midnight" assumption). Finding 7.
- B2 (5) "Nada planejado" when only Sono blocks exist: accepted. Sleep is on every day, so the note would otherwise
  never show; the bar still draws the sleep, and no criterion fixes the empty note.
- B2 (6) only a part that crosses midnight is tappable: accepted. MID-04 speaks of the parts of a block across
  midnight; a block inside its day already shows its whole start and end.
- B1 (6) today counts from `now` on the game day: between 00:00 and 04:00 the game day's row reads 0 free and the
  calendar day just begun counts as a future day, with its minutes already past counted as free. With the usual
  00:00-07:00 sleep those minutes are covered by sleep; accepted, but it compounds finding 1 (an untimed block done
  that day reads "Não cabe" from 00:00 to 04:00).
- B1 (3) the latest `starts_on` wins among sleep series: departs from SLEEP-02. Finding 2.
- B1 (8) `planOn` does not resolve habit times: departs from HIST-02. Finding 3.
- B1 (1), (2), (4), (7), B2 (1)-(4): consistent with the spec and design.

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| 1 (Major) A done untimed block still counts against today's time left: today at 23:45 with the reading done and sleep from 00:00 reads "Não cabe: passa 0h15"; at 20:00 it reads livre 2h30 instead of 3h00 | `AgendaEngine.capacity` sums every untimed block's duration, done or not, against the minutes from now; throwaway run: `doneReading2345 free=0 over=15`, `doneReading2000 free=150` | on today, leave done untimed blocks out of what is subtracted from the time left (DAY-03, DAY-05: a done block no longer needs time); append a criterion if the rule needs its own ID, and a test: today 23:45, done 30-min Leitura, sleep from 00:00, free 15 and over 0 | 5fab70fa; C29 (DAY-07) |
| 2 (Major) A sleep series changed with an earlier start than an existing one is silently ignored from the existing one's start: series from 20/12 at 23:00, then horario_sono from 15/12 at 22:00 - the night of 22/12 still reads 23:00 while Claude answers "Agendado" | `AgendaEngine.sleepOf` picks the series with the latest `starts_on`; throwaway run: `seriesNight22 start=2026-12-22T23:00 seriesId=1` | make the latest change win on every night from its start (end the covering sleep series of the same weekdays the day before the new start, or order by creation), and test the two-series case in `AgendaToolsIT` (SLEEP-02) | aa995b0f; C31 |
| 3 (Major) The rebuilt plan loses a habit block's time: a Treino at the habit time 18:30, the habit time changed after 00:00 to 19:30 - `planOn` returns the Treino with no start, so the plan cannot read 18:30, the spec's own HIST independent test | `AgendaService.planOn` returns `AgendaEngine.occurrences`, whose `start` is only the event's own; `planAt` keeps the habit time (`TRAINING=18:30`) but it is dropped; C23/C24 use a Compromisso with its own time | have `planOn` return each occurrence with its start resolved from the rebuilt habit times (as `AgendaEngine.startOf` does), and add the spec's Treino B case to `AgendaHistoryIT` | 8053b5a1; C32 |
| 4 (Minor) C9 does not prove the second day counts the part | the test asserts Saturday's part fields but not Saturday's planned or free, and the part 00:00-02:00 lies inside the derived sleep, so the union is 420 either way | assert Saturday's `plannedMinutes`/`freeMinutes` with a sleep that does not cover 00:00-02:00 (e.g. Saturday wake 10:00, sleep 03:00-10:00: planned 540) | cd5995ce; C9 |
| 5 (Minor) C11 asserts "no over minutes" on a day that could not be over | `aPastDayHasNoFreeTime` uses a 9-hour Trabalho; `overMinutes` would be 0 even if a past day reported over | make the past day overloaded (e.g. 16 h timed plus 120 untimed) and assert `freeMinutes` null and `overMinutes` 0 | cd5995ce; C11 |
| 6 (Minor) C12's rule half has no check: the story reads `overMinutes` from story data | `agendaStoryData.agenda` computes `overMinutes` itself; `AgendaEngineTest#anOverloadedDayReportsHowMuchPassesTheDay` holds the rule but is not named, so `check_proofs.py` never runs it | name `AgendaEngineTest#anOverloadedDayReportsHowMuchPassesTheDay` as C12's proof (or add a check for DAY-05's computation beside the story) | 41190a46; C33 (and C12) |
| 7 (Minor) A finished workout across midnight reads done on its first day and not done on its second | `AgendaEngine.day` builds yesterday's parts with `done` false (B1 deviation 5); MID story: a block across midnight reads as one thing on both days | carry the occurrence's own `done` to its second-day part (the facts of D-1's sessions), and add an engine test with a session on the first day | 23892d2f; C30 |
