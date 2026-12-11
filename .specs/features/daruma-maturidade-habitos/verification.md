# Daruma: habit maturity and focus habit verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at acfe0a99
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `MaturityEngineTest` `aHabitWithoutFactsIsNovoAtZero` | yes |
| C2 | `MaturityEngineTest` `anOnTimeRepetitionAddsOnePoint` | yes |
| C3 | `MaturityEngineTest` `aRepetitionRecordedAfterTheNextGameDayAddsNothing` | yes - 03:59 vs 04:00 two days after the night |
| C4 | `MaturityEngineTest` `aClosedWeekSubtractsTheMissedReferenceOpportunities` | yes |
| C5 | `MaturityEngineTest` `theScoreNeverGoesBelowZero` | yes - unfloored would give -2 |
| C6 | `MaturityEngineTest` `stagesFollowTheBounds` | yes |
| C7 | `MaturityIT` `aCorrectionKeepsTheTimeOfItsFirstRecording` | yes for Leitura - Sono and Treino use their own new `first_recorded` subqueries that no correction test reaches |
| C8 | `HomePage.test.tsx` `shows each habit's maturity stage and points to the next stage` | yes |
| C9 | `DarumaMcpToolsIT` `verPersonagemNarratesEachHabitsStageAndScore` | yes |
| C10 | `FocusIT` `choosingAFocusAddsItWhenEveryFocusIsStable` | no - never chooses a habit that already left the foci at Consolidado; that choice is silently dropped (finding 2) |
| C11 | `FocusIT` `choosingAFocusWhileOneIsBelowEstavelIsRefused` | yes |
| C12 | `FocusIT` `choosingACurrentFocusAgainChangesNothing` | yes |
| C13 | `FocusIT` `removingAFocusDropsIt` | yes |
| C14 | `FocusEngineTest` `aFocusThatReachesConsolidadoLeavesTheFoci` | no - only reaches 66 at a closed week; a habit that reaches 66 in the open week and closes it below 66 comes back into focus (finding 1) |
| C15 | `HomePage.test.tsx` `shows the focus habit first with its stage` | yes - order comes from the API, held by C9's narration order |
| C16 | `HomePage.test.tsx` `invites to choose a focus when there is none` | yes |
| C17 | `MaturityEngineTest` `habitsOutsideTheFociKeepScoring` | yes |
| C18 | `DarumaMcpToolsIT` `focarHabitoAddsRefusesAndRemoves` | yes |
| C19 | `HomePage.test.tsx` `shows no Saúde meter` | yes |
| C20 | `WeekPage.test.tsx` `shows no Saúde change in the summary` | yes - the field also left `WeekSummaryResponse` |
| C21 | `DarumaMcpToolsIT` `narrationNeverMentionsSaude` | yes |
| C22 | `MaturityEngineTest` `anOpenWeekCountsItsRepetitionsWithoutSubtracting` | yes |
| C23 | `MaturityEngineTest` `aHabitWithoutFactsIsNovoAtZero` | yes |
| C24 | `MaturityEngineTest` `scoresFollowTheReferenceInTheRules` | yes |
| C25 | `CharacterEngineGoldenTest` `goldenValuesUnderRulesV7` | yes |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| A focus that touches Consolidado in the open week leaves the foci, then comes back when the week closes below 66 (HAB-14: "stays out if the score falls"); no test fails | `MaturityEngine.java:85-93` stores the open week's running score, which the week's close then replaces; `FocusEngine.java:30` reads only that latest value. Probe at HEAD: Treino 63 after 9 closed weeks, 3 sessions in week 10 - Wednesday score 66, foci `[]`; next Monday score 65, foci `[TRAINING]` | Decide leaving on the score the focus showed (record that the focus reached 66 at any moment, not only at week ends), and add a C14 case with a peak inside an open week that closes below 66 | d33fab34 |
| Choosing again a habit that left the foci at Consolidado is stored and answered 200, but the habit never returns to the foci, even after its score falls to Estável (HAB-10) | `FocusEngine.java:23` `putIfAbsent` keeps the first choice's day, so `reachedConsolidadoSince` keeps finding the old 66. Probe at HEAD: Treino chosen 2026-09-07, 70 at 11-16, 62 on 12-01, chosen again 12-01 - `canAddFocus` true, foci after the choice `[]` | Let an automatic leave end that choice (a new add starts a new `chosenOn` day), and add a C10 case choosing a habit after it left at Consolidado | b78a7823 |
| C7 holds the first-recording rule only for Leitura; Sono and Treino got their own new `first_recorded` subqueries with no correction test (one case of three) | `MaturityIT.java` records readings only; `SleepFactRepository.java:24-26` and `WorkoutRepository.java:35-36` are untested for a correction | Extend C7's IT with a Sono night and a Treino session corrected a week later under the same key, asserting the first recording's time | 628735a8 |
