# daruma-habitos proofs

**HEAD**: 0908c944
**Tree**: clean
**Shell**: /bin/sh
**Result**: 136 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#recordStoresOneI` | pass |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepTimesTest#withoutNightTakesLat` | pass |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#unfinishedNightI` | pass |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#sleepOutsideThir` | pass |
| C5 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#correctionScores` | pass |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#oldNightScoresLi` | pass |
| C7 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#durationPointFromS` | pass |
| C8 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#timingPointForAMid` | pass |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#sriMatchesTheFo` | pass |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#pointAtEightySi` | pass |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#intervalOverlap` | pass |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#aSleepRunningPa` | pass |
| C10 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#twoPairsGiveNoI` | pass |
| C11 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#goodWithTwoOrThree` | pass |
| C11 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#durationIsTheFloor` | pass |
| C11 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#constantFiveHou` | pass |
| C12 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#howYouWokeChang` | pass |
| C12 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#howYouWokeNeverCha` | pass |
| C13 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#replyCarriesWake` | pass |
| C14 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#retryWithSameKey` | pass |
| C15 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#checkinStoredF` | pass |
| C16 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#ratingOutOfRan` | pass |
| C17 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#aNoAnswerEndsDo` | pass |
| C18 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#anActiveDorAsks` | pass |
| C18 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#privadoDeSonoAs` | pass |
| C19 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#energiaIsTheSameWi` | pass |
| C20 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#divergenceNoticeFo` | pass |
| C21 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#gymReplacesIt` | pass |
| C22 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#routineReplac` | pass |
| C23 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#exerciseOutsi` | pass |
| C24 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#sessionStoresS` | pass |
| C25 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#exercisesOutsi` | pass |
| C26 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#sessionLoadIsEffor` | pass |
| C27 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aSetTotalLoadIs` | pass |
| C28 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#sameSessionKey` | pass |
| C29 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#progressionIsPe` | pass |
| C30 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#weekPlanRepla` | pass |
| C31 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#bookIsStored' ` | pass |
| C32 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#bookWithoutGen` | pass |
| C33 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#readingStoredF` | pass |
| C34 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aDayWithOnePageIsARe` | pass |
| C34 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#correctionAft` | pass |
| C35 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#sevenSixHourNights` | pass |
| C35 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#anOlderDebtAboveFi` | pass |
| C36 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#energiaIsSemDadosW` | pass |
| C37 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#fadigaFollowsYeste` | pass |
| C37 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#recoveryFactorsFor` | pass |
| C38 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#aCheckinAveragesFa` | pass |
| C39 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#estresseIsTheMeanO` | pass |
| C40 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#saudeMovesMinusEight` | pass |
| C40 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#saudeStaysWithinZero` | pass |
| C40 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#saudeStaysWithinZero` | pass |
| C40 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#saudeStopsAtZeroWhen` | pass |
| C41 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='HomeIT#homeAlwaysCarriesEnergi` | pass |
| C42 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#fadigaIsShownFromF` | pass |
| C43 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#rendimentoMultipli` | pass |
| C44 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#effortSevenWith` | pass |
| C44 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#effortSixOrThre` | pass |
| C45 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#sorenessFiveOnT` | pass |
| C46 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#twoConsecutiveS` | pass |
| C46 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#oneShortNightOr` | pass |
| C47 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#fadigaAtSeventy` | pass |
| C47 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#threeDaysUnderF` | pass |
| C48 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#sixGoodNightsOf` | pass |
| C49 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#everyConditionC` | pass |
| C50 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorIsMeanPoin` | pass |
| C50 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorHasNoValue` | pass |
| C51 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#epleyGivesSeven` | pass |
| C52 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#benchSixtyByFiv` | pass |
| C52 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aHeavyLegPressC` | pass |
| C53 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#missingProfileShowsE1r` | pass |
| C54 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MeasurementIT#vo2maxStoredWith` | pass (report) |
| C55 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#resistenciaRank` | pass |
| C56 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaDecaysAfte` | pass |
| C56 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#resistenciaDeca` | pass |
| C57 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#sabeoriaCarries` | pass |
| C58 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#everyTieredAttr` | pass |
| C58 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorAndResiste` | pass |
| C59 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#recordsHoldTheB` | pass |
| C60 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#theMonthlySerie` | pass |
| C61 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#measuredValuesA` | pass |
| C62 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aWeekIsGoodAtFiveGoo` | pass |
| C63 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aGoodWeekWithoutAFol` | pass |
| C63 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aWeekMadeGoodByAFolg` | pass |
| C64 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FolgaIT#folgaSpentCountsForIts` | pass |
| C65 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FolgaIT#folgaRefusals' -Dsuref` | pass |
| C66 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aSonoFolgaChangesNoO` | pass |
| C66 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aSonoFolgaThatMakesT` | pass |
| C67 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#aDayWithNoRecor` | pass |
| C68 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#streaksRecordMilesto` | pass |
| C68 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#streaksRecordTheLong` | pass |
| C69 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#raisingTheTrainingTa` | pass |
| C70 | `run daruma / ✓ AppNav > shows the Início, Ficha and Semana tabs and the Conta link` | pass |
| C71 | `run daruma / ✓ HomePage > shows companion, status, conditions, today and habits` | pass |
| C72 | `run daruma / ✓ spritePath > picks the sprite of the animal and mood` | pass |
| C73 | `run daruma / ✓ SheetPage > saves the chosen animal` | pass |
| C74 | `run daruma / ✓ NightFormPage > records the night and returns to Início with its points` | pass |
| C75 | `run daruma / ✓ CheckinFormPage > records the check-in with the still answers` | pass |
| C76 | `run daruma / ✓ SheetPage > shows the four attributes with tier, bar, change, records and chart` | pass |
| C77 | `run daruma / ✓ TrainingPage > shows routines, sessions and progression` | pass |
| C78 | `run daruma / ✓ WeekPage > shows agenda, habit progress, suggestions and summary` | pass |
| C79 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#sundayLeadsWithTheEndin` | pass |
| C79 | `run daruma / ✓ WeekPage > leads with the ending week on Sunday` | pass |
| C80 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#legacyNightsShownAsRegi` | pass |
| C81 | `run daruma / ✓ NightFormPage > keeps the form when the API is unreachable` | pass |
| C82 | `walk - pnpm --filter daruma-web run build && pnpm --filter daruma-web run preview with the API: Início, Ficha ` | pass (Walked) |
| C83 | `walk - read daruma-web/src/features/**: every number, label state and list rendered comes from a response fiel` | pass (Walked) |
| C84 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#toolListHolds` | pass |
| C85 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#writeToolsRet` | pass |
| C86 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#writeToolWit` | pass |
| C87 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#removalMakesR` | pass |
| C88 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#catalogListsE` | pass |
| C89 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LegacyNightsMigrationIT#v0Nigh` | pass |
| C90 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#aV0NightCountsA` | pass |
| C91 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#exportCarriesE` | pass |
| C92 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#deleteErasesV1` | pass |
| C93 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterReadsIT#responsesCarr` | pass |
| C93 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#rulesVers` | pass |
| C94 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ArchitectureTest#productsDoNotDepen` | pass |
| C95 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterPerformanceIT#tenYear` | pass |
| C96 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaRecordLogsN` | pass |
| C96 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaWorkoutAndR` | pass |
| C97 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#v1NightHidesLegacyOfSam` | pass |
| C98 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#nightJudgedInThe` | pass |
| C99 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='HomeIT#emptyPlayerHome' -Dsure` | pass |
| C100 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#unknownGymIsRe` | pass |
| C101 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#unknownBookIsR` | pass |
| C102 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#correctionAft` | pass |
| C103 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#twoFactsOfTheSam` | pass |
| C104 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadRoutesAuthIT#withoutAToken` | pass |
| C104 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadRoutesAuthIT#aTokenForAnot` | pass |
| C104 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadRoutesAuthIT#readingNeedsT` | pass |
| C104 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadRoutesAuthIT#aReadScopeTok` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning a render call at 61 lines 6ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component at 61 lines 6ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > an early return counts as logic 9ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component inside memo, named by its variable 7ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > an arrow assigned to a PascalCase name 8ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning JSX conditionally, counted to its last top-level return 8ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > without a final return, counting runs to the end of the body 22ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a multi-line statement counts each of its lines 6ms
 ✓ |unit| src/features/checkin/CheckinFormPage.test.tsx > CheckinFormPage > asks for every rating and every answer before sending anything 175ms
 ✓ |unit| src/features/checkin/CheckinFormPage.test.tsx > CheckinFormPage > keeps the form when the API is unreachable 235ms

 Test Files  29 passed (29)
      Tests  107 passed (107)
   Start at  09:08:25
   Duration  5.31s (transform 3.08s, setup 12.59s, collect 14.63s, tests 13.27s, environment 37.03s, prepare 4.27s)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify '-Dit.test=SleepRecordIT#correctionScores` - exit 0

```
2026-12-07T09:09:15.067-03:00  INFO 1276631 --- [           main] [0eb98a7b-91b7-414b-bd8f-6bc7437f3cb5] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 10ms userId=hygiene-trainee planId=-
2026-12-07T09:09:15.075-03:00  INFO 1276631 --- [           main] [902c4065-1fcc-48ac-9670-5544bc38c204] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=definir_rotina player=hygiene-trainee outcome=ok durationMs=6
2026-12-07T09:09:15.075-03:00  INFO 1276631 --- [           main] [902c4065-1fcc-48ac-9670-5544bc38c204] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 7ms userId=hygiene-trainee planId=-
2026-12-07T09:09:15.087-03:00  INFO 1276631 --- [           main] [6c0b9234-e1f8-496a-8535-9bf0eed31040] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_treino player=hygiene-trainee outcome=ok durationMs=9
2026-12-07T09:09:15.087-03:00  INFO 1276631 --- [           main] [6c0b9234-e1f8-496a-8535-9bf0eed31040] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 11ms userId=hygiene-trainee planId=-
2026-12-07T09:09:15.097-03:00  INFO 1276631 --- [           main] [546c9578-15f2-4c88-ae00-e8bbb8883b03] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=cadastrar_livro player=hygiene-trainee outcome=ok durationMs=7
2026-12-07T09:09:15.097-03:00  INFO 1276631 --- [           main] [546c9578-15f2-4c88-ae00-e8bbb8883b03] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 9ms userId=hygiene-trainee planId=-
2026-12-07T09:09:15.104-03:00  INFO 1276631 --- [           main] [50c7ec1c-ae4a-470e-93f7-249437d7910e] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_leitura player=hygiene-trainee outcome=ok durationMs=4
2026-12-07T09:09:15.104-03:00  INFO 1276631 --- [           main] [50c7ec1c-ae4a-470e-93f7-249437d7910e] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 6ms userId=hygiene-trainee planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test '-Dtest=SleepTimesTest#withoutNightTakesLat` - exit 0

```
09:09:23.086 [main] INFO com.tngtech.archunit.core.PluginLoader -- Detected Java version 25.0.5
09:09:25.569 [main] INFO com.tngtech.archunit.core.PluginLoader -- Detected Java version 25.0.5
```
