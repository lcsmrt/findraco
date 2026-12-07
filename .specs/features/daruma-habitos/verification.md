# Daruma v1 habits verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at c2156ecd
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `SleepRecordIT recordStoresOneImmutableNightFact` | yes |
| C2 | `SleepTimesTest withoutNightTakesLatestFinishedPairAndNoonSplitsNights` | yes |
| C3 | `SleepRecordIT unfinishedNightIsRefusedAndStoresNothing` | yes |
| C4 | `SleepRecordIT sleepOutsideThirtyMinutesToSixteenHoursIsRefused` | yes |
| C5 | `SleepRecordIT correctionScoresNewestAndKeepsBoth` | yes |
| C6 | `SleepRecordIT oldNightScoresLikeNextMorning` | yes |
| C7 | `NightScoringTest durationPointFromSevenToNineHoursInclusive` | yes |
| C8 | `NightScoringTest timingPointForAMidpointFromTwoToFourInclusive` | yes |
| C9 | `SleepRegularityTest sriMatchesTheFormulaOnAKnownFixture` ; `SleepRegularityTest pointAtEightySixAndNotAtEightyFiveNine` ; `SleepRegularityTest intervalOverlapEqualsTheMinuteGridOnEveryFixture` | yes - closed in 4ef13c2d: a sleep past noon counts in the next day, SRI 75 on the alternating fixture |
| C10 | `SleepRegularityTest twoPairsGiveNoIndexAndNoPoint` | yes - asserts no index and no point; the "sem dados de regularidade" text is asserted in `SleepRecordIT:74` |
| C11 | `NightScoringTest goodWithTwoOrThreePointsAndNotWithOneOrZero` | yes - updated by U27 (41cca6ba): duration is the floor; `NightScoringTest durationIsTheFloorOfAGoodNight`, `ConditionEngineTest constantFiveHourNightsNeverEndPrivadoDeSono` |
| C12 | `CharacterEngineTest howYouWokeChangesNothingInTheDerivedState` ; `NightScoringTest howYouWokeNeverChangesAPoint` | yes |
| C13 | `SleepRecordIT replyCarriesWakeDriftAgainstTheWeekdayTarget` | yes |
| C14 | `SleepRecordIT retryWithSameKeyStoresOneFact` | yes |
| C15 | `CheckinRecordIT checkinStoredForGameDayAndSuperseded` | yes |
| C16 | `CheckinRecordIT ratingOutOfRangeIsRefusedWithField` | yes |
| C17 | `ConditionEngineTest aNoAnswerEndsDorThatDayAndOtherGroupsStay` | yes |
| C18 | `ConditionEngineTest anActiveDorAsksStillOnceUntilAnsweredThatDay` ; `ConditionEngineTest privadoDeSonoAsksNothing` | yes |
| C19 | `StatusEngineTest energiaIsTheSameWithAndWithoutAnyCheckin` | yes - extreme check-ins (1/7) leave Energia equal |
| C20 | `StatusEngineTest divergenceNoticeForGoodReportOnLowSleepOrBadReportOnGoodSleep` | yes |
| C21 | `TrainingConfigIT gymReplacesItsBaseWeights` | yes |
| C22 | `TrainingConfigIT routineReplacesSameCode` | yes |
| C23 | `TrainingConfigIT exerciseOutsideCatalogIsRefused` | yes |
| C24 | `WorkoutRecordIT sessionStoresSetsWithSnapshottedBase` | yes |
| C25 | `WorkoutRecordIT exercisesOutsideTheRoutineAreAccepted` | yes |
| C26 | `StatusEngineTest sessionLoadIsEffortTimesMinutes` | yes |
| C27 | `AttributeEngineTest aSetTotalLoadIsBasePlusAdded` | yes |
| C28 | `WorkoutRecordIT sameSessionKeyMakesNewVersionAndKeepsOld` | yes |
| C29 | `AttributeEngineTest progressionIsPerGymExceptForRulerLiftsWhichCompareTotalLoadAcrossGyms` | yes |
| C30 | `TrainingConfigIT weekPlanReplacesDays` | yes |
| C31 | `ReadingRecordIT bookIsStored` | yes |
| C32 | `ReadingRecordIT bookWithoutGenreOrDifficultyOrUnknownAreaIsRefused` | yes |
| C33 | `ReadingRecordIT readingStoredForTheGameDay` | yes |
| C34 | `WeekEngineTest aDayWithOnePageIsAReadingDayAndADayWithoutReadingIsNot` ; `DarumaMcpToolsIT correctionAfterRemovalIsEffectiveAgain` | yes |
| C35 | `StatusEngineTest sevenSixHourNightsGiveEnergiaSixteenAndAnEightHourNightRaisesItToTwentyEight` ; `StatusEngineTest anOlderDebtAboveFiveHoursLowersEnergiaByFourPerHourBeyond` | yes |
| C36 | `StatusEngineTest energiaIsSemDadosWithoutAV1NightAmongTheLastSeven` | yes |
| C37 | `StatusEngineTest fadigaFollowsYesterdayTimesTheNightsRecoveryFactorAndTheRestDayBonus` ; `StatusEngineTest recoveryFactorsForNotGoodLongNightShortNightAndUnrecordedNight` | yes |
| C38 | `StatusEngineTest aCheckinAveragesFadigaWithTheReportedValueBeforeTheDaysSessionsAndTheNextDayContinues` | yes |
| C39 | `StatusEngineTest estresseIsTheMeanOfTheLastThreeDaysAndNoneWithoutACheckin` | yes |
| C40 | `WeekEngineTest saudeMovesMinusEightMinusSixAndPlusThreePerClosedWeek` ; `WeekEngineTest saudeStaysWithinZeroAndOneHundredAndStartsAtOneHundred` | yes - closed in a7b551e8: the 0 floor is asserted (92 -> 78 ... 8 -> 0) |
| C41 | `HomeIT homeAlwaysCarriesEnergiaAndSaude` | yes - closed in 7a93f112: fixed clock, no weekday dependence |
| C42 | `StatusEngineTest fadigaIsShownFromFortyOrReportedFiveAndEstresseFromFifty` | yes |
| C43 | `StatusEngineTest rendimentoMultipliesTheBandsAndCapsAtOneHundredTen` | yes - bands, Privado, Descansado and cap; Energia 70/40 boundaries not exercised |
| C44 | `ConditionEngineTest effortSevenWithFourChestSetsSetsDorMuscularThroughDayPlusTwo` ; `ConditionEngineTest effortSixOrThreeSetsDoNotSetDorMuscular` | yes |
| C45 | `ConditionEngineTest sorenessFiveOnTheLastDayExtendsDorByOneDayAndFourDoesNot` | yes |
| C46 | `ConditionEngineTest twoConsecutiveShortNightsSetPrivadoAndTwoGoodOnesEndIt` ; `ConditionEngineTest oneShortNightOrTwoWithAGapDoNotSetPrivado` | yes |
| C47 | `ConditionEngineTest fadigaAtSeventyOnTenOfFourteenDaysSetsSobrecarregadoAndNineDoNot` ; `ConditionEngineTest threeDaysUnderFiftyEndSobrecarregado` | yes |
| C48 | `ConditionEngineTest sixGoodNightsOfSevenSetDescansadoThatLastsTwoDaysAfterItStopsHolding` | yes |
| C49 | `ConditionEngineTest everyConditionCarriesOriginEffectEndAndAnExitSentence` | yes - closed in a7b551e8: origin, effect and exit asserted exactly for the four conditions |
| C50 | `AttributeEngineTest vigorIsMeanPointsTimesOneHundredOverThreeWithItsTier` ; `AttributeEngineTest vigorHasNoValueUnderSevenNights` | yes |
| C51 | `AttributeEngineTest epleyGivesSeventyForSixtyByFiveTheLoadForOneRepAndNothingAboveTwelve` | yes |
| C52 | `AttributeEngineTest benchSixtyByFiveAtEightyKgIsNovatoAndAQuarterWayToIntermediario` ; `AttributeEngineTest aHeavyLegPressChangesNoForcaTierAndAboveFortyAddsOnePercentPerYear` | yes |
| C53 | `SheetIT missingProfileShowsE1rmWithoutTier` | yes |
| C54 | `MeasurementIT vo2maxStoredWithSourceAndCooperConverted` | yes |
| C55 | `AttributeEngineTest resistenciaRanksByTheCooperBandOfAgeAndSex` | yes - one value per band; exact thresholds and the 40th birthday band switch not exercised |
| C56 | `AttributeEngineTest forcaDecaysAfterThreeWeeksDownToSeventyFivePercent` ; `AttributeEngineTest resistenciaDecaysAfterTwoWeeksWithoutASessionDownToEightyPercent` | yes |
| C57 | `AttributeEngineTest sabeoriaCarriesTotalPagesPagesPerAreaAndBooksFinished` | yes |
| C58 | `AttributeEngineTest everyTieredAttributeCarriesTheNextTierProgressAndTheChangeAgainstThirtyDaysBefore` | yes - closed in a7b551e8: next tier, progress and the Vigor/Resistência change asserted exactly |
| C59 | `AttributeEngineTest recordsHoldTheBestE1rmPerExerciseAndPerGymOffTheRulerTheLongestGoodRunAndTheMostPages` | yes |
| C60 | `AttributeEngineTest theMonthlySeriesHasTwelveMonthEndValuesPerAttribute` | yes - closed in a7b551e8: month-end values 46 / 43,24 / 36,8 asserted |
| C61 | `CharacterEngineTest measuredValuesAreTheSameUnderAnyEnergiaOrConditionAndAV0NightScoresNothing` | yes - closed in a7b551e8: slept durations asserted under each state |
| C62 | `WeekEngineTest aWeekIsGoodAtFiveGoodNightsTargetSessionsAndTargetReadingDays` | yes |
| C63 | `WeekEngineTest aGoodWeekWithoutAFolgaEarnsOneAndAFourthIsLostAtThreeHeld` ; `WeekEngineTest aWeekMadeGoodByAFolgaEarnsNone` | yes |
| C64 | `FolgaIT folgaSpentCountsForItsHabitOnly` | yes |
| C65 | `FolgaIT folgaRefusals` | yes |
| C66 | `WeekEngineTest aSonoFolgaChangesNoOtherHabitAndNotSaudesSleepRule` | yes - closed in d1ce829e: a folga that makes the week good adds no Saúde |
| C67 | `CharacterEngineTest aDayWithNoRecordIsNeutralForDebtConditionsAndReading` | yes |
| C68 | `WeekEngineTest streaksRecordMilestonesAtTwoFourEightAndTwelveAndRestartAfterAWeekThatIsNotGood` ; `WeekEngineTest streaksRecordTheLongMilestonesAtTwentySixAndFiftyTwoWeeks` | yes |
| C69 | `WeekEngineTest raisingTheTrainingTargetKeepsEarlierWeeksJudgedByTheOldOne` | yes |
| C70 | `AppNav > shows the Início, Ficha and Semana tabs and the Conta link` | yes |
| C71 | `HomePage > shows companion, status, conditions, today and habits` | yes |
| C72 | `spritePath > picks the sprite of the animal and mood` | yes |
| C73 | `SheetPage > saves the chosen animal` | yes |
| C74 | `NightFormPage > records the night and returns to Início with its points` | yes |
| C75 | `CheckinFormPage > records the check-in with the still answers` | yes |
| C76 | `SheetPage > shows the four attributes with tier, bar, change, records and chart` | yes - closed in 48aa01e8: tier and ratio, no bare position; the fixture carries a position the API can return |
| C77 | `TrainingPage > shows routines, sessions and progression` | yes |
| C78 | `WeekPage > shows agenda, habit progress, suggestions and summary` | yes |
| C79 | `WeekIT sundayLeadsWithTheEndingWeekSummary` ; `WeekPage > leads with the ending week on Sunday` | yes |
| C80 | `WeekIT legacyNightsShownAsRegistroAntigo` | yes |
| C81 | `NightFormPage > keeps the form when the API is unreachable` | yes |
| C82 | walk (see below) | yes - walked against the real backend (see walk) |
| C83 | walk (see below) | yes - walked; values come from responses (see walk); the Força label is finding 4 |
| C84 | `DarumaMcpToolsIT toolListHoldsTheV1Tools` | yes |
| C85 | `DarumaMcpToolsIT writeToolsReturnStructuredResultAndTemplateNarration` | yes - closed in 64aab825: exact narration for perfil, metas, rotina and plano |
| C86 | `DarumaToolScopeIT writeToolWithoutWriteScopeIs403AndStoresNothing` | yes - registrar_noite and registrar_peso; every write tool is declared WRITE in its tool table |
| C87 | `DarumaMcpToolsIT removalMakesRecordAbsentAndKeepsRows` | yes |
| C88 | `DarumaMcpToolsIT catalogListsExercisesGroupsRulerLiftsAndAreas` | yes - count of exercises, one exercise's group/equipment, the four ruler lifts, 12 areas |
| C89 | `LegacyNightsMigrationIT v0NightsSurviveV3Unchanged` | yes |
| C90 | `CharacterEngineTest aV0NightCountsAsNoRecordAndAV1NightOfTheSameDateReplacesIt` | yes |
| C91 | `DarumaAccountIT exportCarriesEveryFactAndConfiguration` | yes |
| C92 | `DarumaAccountIT deleteErasesV1RowsOnly` | yes |
| C93 | `CharacterReadsIT responsesCarryRulesVersionThree` ; `CharacterEngineGoldenTest rulesVersionThreeGoldenSet` | yes - closed in e6c7f1b3: female, Sobrecarregado, Descansado and Privado scenarios pinned; mutations of five rule values fail it |
| C94 | `ArchitectureTest productsDoNotDependOnEachOther` | yes |
| C95 | `CharacterPerformanceIT tenYearsAnswerUnder300msAtP95` | yes - passed twice on this host during verification |
| C96 | `LogHygieneIT darumaRecordLogsNoFactContent` | yes - closed in 248bf95b: workout, routine, book and reading content absent from the logs |
| C97 | `WeekIT v1NightHidesLegacyOfSameDate` | yes |
| C98 | `SleepRecordIT nightJudgedInTheFactsZone` | yes |
| C99 | `HomeIT emptyPlayerHome` | yes |
| C100 | `WorkoutRecordIT unknownGymIsRefused` | yes |
| C101 | `ReadingRecordIT unknownBookIsRefused` | yes |
| C102 | `DarumaMcpToolsIT correctionAfterRemovalIsEffectiveAgain` | yes |
| C103 | `SleepRecordIT twoFactsOfTheSameNightAtTheSameInstantFallToTheHigherId` | yes - added in ff0ecfb2 |
| C104 | `ReadRoutesAuthIT readingNeedsTheReadScope` ; `ReadRoutesAuthIT aTokenForAnotherAudienceIsUnauthenticated` ; `ReadRoutesAuthIT withoutATokenTheAnswerIsAnUnauthenticatedDarumaProblem` ; `ReadRoutesAuthIT aReadScopeTokenReadsEveryRoute` | yes - added in ff0ecfb2 |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| 1. C41's test depends on the real weekday: on a Wednesday or Thursday game day Saúde is 92, not 100, and `HomeIT#homeAlwaysCarriesEnergiaAndSaude` fails (Major, flaky) | `HomeIT.java:67,79` seed 7 nights of 23:00-05:00 before `gameToday()`; the first three have no regularity (1 point), so on Wed/Thu the last closed week holds ≥4 recorded and ≤2 good nights → −8. Throwaway probe over Mon..Sun: Saúde 100,100,92,92,100,100,100 | pin the clock (pass an instant to the service as the other ITs do) or seed nights that cannot form a very bad week | 7a93f112 - `HomeIT` pins a fixed Monday clock; C41 `HomeIT homeAlwaysCarriesEnergiaAndSaude` |
| 2. SRI drops sleep after noon: a night that wakes after 12:00 is clipped to its noon-to-noon day, so minutes asleep after noon never compare with the next day (Minor) | `SleepRegularity.java:54-55` `Math.clamp(..., 0, DAY_MINUTES)`. Probe: six nights alternating 04:00-15:00 and 04:00-12:00 → SRI 100 and the point; on the real 24 h timeline 180 min differ per pair → SRI 75, no point. `intervalOverlapEqualsTheMinuteGridOnEveryFixture` compares two methods sharing the same `span()`, so it cannot catch it | compare the asleep state on a continuous minute timeline (or carry the overflow into the next day's window) and add a fixture that wakes after noon | 4ef13c2d - SRI reads the continuous timeline; C9 `SleepRegularityTest aSleepRunningPastNoonCountsInTheNextDay` (SRI 75, no point) |
| 3. A Sono folga that makes a week good adds Saúde +3, though U17 says it counts "for the week's goal only" and HAB-08 AC 5 says a folga never changes Saúde's sleep rule (Minor, spec ambiguity) | `WeekEngine.java:188` uses the folga-inclusive `good()`. Probe: week 2 with 4 good nights + Sono folga → Saúde 97 vs 94 without. C66's test only uses a folga that leaves the week not good | judge the +3 on the count without folgas (as the −8 rule already does), or record the decision in the spec; add the case to C66's test | d1ce829e - Saúde's +3 judged on real records (U26); C66 `WeekEngineTest aSonoFolgaThatMakesTheWeekGoodAddsNoSaude` |
| 4. Ficha shows the mean tier position as "Razão geral" (e.g. "Razão geral 2,5" for lifts at ×1,46 and ×0,88 bodyweight); the app shows a number with the wrong meaning, and C76's fixture hides it (Major) | `daruma-web/src/copy/pt-BR.ts:110`; `ForcaResponse.overall` is the position (design.md:173); `daruma-web/src/test/sheetFixture.ts:16` uses `overall: 1.1` with Intermediário lifts. Seen on the real-backend walk | label it as the tier position (or show tier + progress only) and give the fixture a value the API can produce | 48aa01e8 - Força shows tier and ratios (U25), realistic fixture; C76 `SheetPage > shows the four attributes with tier, bar, change, records and chart` |
| 5. The golden set does not fail on a change to rules its fixture never reaches (female/deadlift/OHP standards, female or other-age VO2max bands, Sobrecarregado, Privado, Descansado thresholds) (Minor) | `CharacterEngineGoldenTest.java:25` summarises one male, two-lift, no-Sobrecarregado scenario; e.g. `sobrecarregadoFadiga` 70→80 leaves the summary unchanged | also pin `Rules.CURRENT` itself (its `toString()` or a hash) in the golden entry | e6c7f1b3 - two more golden scenarios (female, Sobrecarregado/Descansado, Privado) and tier positions; C93 `CharacterEngineGoldenTest rulesVersionThreeGoldenSet` |
| 6. C85 accepts any non-blank narration for 9 of its 14 tools; three write tools (configurar_perfil, configurar_metas, definir_rotina) have no exact template asserted anywhere (Minor) | `DarumaMcpToolsIT.java:161` `isNotBlank()` | assert the template text per tool | 64aab825 - exact narration for perfil, metas, rotina and plano; C85 `DarumaMcpToolsIT writeToolsReturnStructuredResultAndTemplateNarration` |
| 7. C96/HAB-11 AC 8 is probed for a night only; loads, pages and titles are not checked absent from logs (Minor) | `LogHygieneIT.java:180` and around | add a workout and a reading to the hygiene IT with their values in the `noneMatch` list | 248bf95b - workout, routine, book and reading probed; C96 `LogHygieneIT darumaWorkoutAndReadingLogNoFactContent` |
| 8. Assertions looser than their criterion: C40 never tests the 0 floor; C58 asserts next tier `isNotNull` and progress `isBetween(0,100)`; C60 asserts presence, not the month-end value; C61 skips durations; C49 asserts `isNotBlank` (Minor) | `WeekEngineTest.java:269-272`; `AttributeEngineTest.java:258-259`; see the Checks rows | assert the exact values the criteria fix | a7b551e8 - exact values asserted; C40 `WeekEngineTest saudeStopsAtZeroWhenWeeksKeepFallingBelowIt`, C49, C58 `AttributeEngineTest vigorAndResistenciaChangeAgainstThirtyDaysBefore`, C60, C61 |

Observations (not findings against a check; the 5 h one was decided in U27 and closed in 41cca6ba, the v0 auth cases and the equal-instant tie-break returned in ff0ecfb2 as C103 and C104): with constant 5 h nights at a 03:00 midpoint, from the fourth night each scores timing + regularity = 2 points, so it is "noite boa", Privado de sono ends after two of them and a 5 h week can be a good Sono week — the spec's rules taken literally (U12, HAB-01 AC 11); seen on the walk (Privado gone while Energia is 0). Worth Lucas's review.

v0 → v1: `LegacyNightsMigrationIT` migrates a V2 schema holding fiz/falhei/folga/removida rows and compares every column of every row after V3 (holds). Retired v0 tests and their v1 replacements: `NightRecordIT` → `SleepRecordIT` (store, default night, unfinished, correction, late record, zone, idempotency), `FolgaIT` (folga rules), `CheckinRecordIT`; `ScoreEngineTest`/`ScoreEngineGoldenTest` → `CharacterEngineTest`, `StatusEngineTest`, `WeekEngineTest`, `CharacterEngineGoldenTest`; `ScorePerformanceIT` → `CharacterPerformanceIT`; `CharacterIT` → `HomeIT`, `WeekIT`, `CharacterReadsIT`; XP/level/HP/weekly-bonus/deadline tests retired with their rules (U2, U5). Not re-proved after retirement: the v0 auth cases of `CharacterIT` (no token, wrong audience, missing read scope) on the new read routes, and the equal-instant tie-break of `ScoreEngineTest`. `DarumaMcpToolsIT` at HEAD holds the methods C84, C85, C87, C88 and C102 name.

Rulers: strength ratios (Iniciante..Elite, M/F, 4 lifts) match Strength Level's published bodyweight-ratio standards and rise monotonically; the VO2max bands match the Cooper Institute table on the cited Garmin page for every age band and sex, monotonic within rows and falling with age. `Rules.java` names both sources; the spec Sources list the URLs.

Flakiness: daruma-web unit suite ran 3 times, 77/77 each; no real clock, timers or shared state found in the web tests. `CharacterPerformanceIT` passed twice. Real-clock backend tests: `HomeIT` (finding 1), `SheetIT`, `DarumaMcpToolsIT`, `DarumaAccountIT` use `gameToday()`/`Instant.now()`; only HomeIT's assertions depend on the weekday.

**Walked:** 2026-12-07, verifier, real backend (`spring-boot:run` on :3000 against a throwaway `postgres:16-alpine` with `roles-test.sql`) + `pnpm dev` on :5174, headless Chromium 390x844. Signed in through `/api/account/session/daruma/login`, recorded 7 nights via `POST /api/daruma/sleep`, seeded profile, weight and a workout by SQL. Início: cat cansado, Energia 0 with its reason, Saúde 100, Dor muscular with exit and "Ainda com dor em peito?", today, habits. Ficha: four attributes, bars, records, chart; "Razão geral 2,5" (finding 4). Semana: agenda, habits, suggestions, closed-week summary. Treino: session with rendimento 70%. Night form (no night named) recorded and returned with "Noite de 06/12 registrada · 3 pontos". Check-in form shows the still question. Fonts: headings Pixelify Sans, body Nunito Variable; companion on a plain panel. No API errors or console errors. Everything started was stopped.
