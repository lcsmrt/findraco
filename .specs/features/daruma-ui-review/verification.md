# Daruma UI review verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 7bc0107e
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `tokens.test.ts` `design tokens > defines every semantic colour token with a distinct value` | yes - all 21 names, @theme mapping, distinct resolved values |
| C2 | `tokens.test.ts` `design tokens > text tokens reach 4.5:1 and fills 3:1 on their surfaces` | yes - computes WCAG ratio per pair the criterion lists |
| C3 | `typeScale.test.ts` `type scale > defines size, line height and weight per role as the spec lists` | yes - all ten roles in typeScale.ts and index.css |
| C4 | `Text.test.tsx` `Text > uses the pixel font only for display, headline, title and stat` | yes |
| C5 | `Text.test.tsx` `Text > numeric adds tabular digits without changing the family` | yes - both families |
| C6 | `typeScale.test.ts` `type scale > pixel font has ligatures and synthetic bold off and loads only weight 400` | yes |
| C7 | `eslint/eslintConfig.test.ts` `spacing scale > refuses steps outside 0, 1, 2, 3, 4 and 6` | yes - real ESLint run on 8 refused and 9 accepted classes |
| C8 | `tokens.test.ts` `design tokens > draws pixel borders and the raised shadow from --px in solid border` | yes |
| C9 | `Icon.test.tsx` `Icon > draws each icon as crisp rects on an 8 by 8 grid, hidden unless labelled` | yes |
| C10 | `pnpm exec vitest run --project=storybook` (every story, `a11y.test: "error"` in preview.tsx) | yes |
| C11 | `designSystem.test.ts` `design system files > every component under src/components has a sibling story` | yes |
| C12 | `designSystem.test.ts` `design system files > the README names every token group, type role and component` | yes |
| C13 | `Button.test.tsx` `Button > sinks when pressed and greys out without opacity when disabled` | yes |
| C14 | `Button.test.tsx` `Button > offers primary, outline and danger in Button and LinkButton` | yes |
| C15 | `Panel.test.tsx` `Panel > draws the default, danger and success insets` | yes |
| C16 | `Notice.test.tsx` `Notice > success is a status with a check and error an alert with an x` | yes - roles and icon rects differ |
| C17 | `EmptyState.test.tsx` `EmptyState > shows the sentence and the next-step link` | yes |
| C18 | `LoadingState.test.tsx` `LoadingState > shows the blinking normal companion with the loading status` | yes |
| C19 | `Companion.test.tsx` `Companion > falls back to the normal sprite and lower-cases the mood` | yes |
| C20 | `Meter.test.tsx` `Meter > fills with its tone and turns good when a habit reaches its target` | yes |
| C21 | `RatingField.test.tsx` `RatingField > draws digits in the option role and colours the good end` | yes - both goodEnd values |
| C22 | `RatingField.test.tsx` `RatingField > renders the selected option pressed and checked` | yes |
| C23 | `formFields.test.tsx` `form fields > use the light colour scheme and a pixel chevron on the select` | yes |
| C24 | `PageHeader.test.tsx` `PageHeader > renders the title as h1 and the back link` | yes |
| C25 | `NavBar.test.tsx` `NavBar > is fixed, full width and opaque at the bottom with safe-area padding` | yes |
| C26 | `activeTab.test.ts` `activeTab > maps child routes to their parent tab` | yes - AppNav wires `activeTab(pathname)` |
| C27 | `Sparkline.test.tsx` `Sparkline > writes first and last values and starts at the first value` | yes |
| C28 | `Sparkline.test.tsx` `Sparkline > shows only the value with fewer than two points` | yes |
| C29 | `CheckinRecordIT#sleepQualityIsToldHighIsGoodAndStoredHooper` | yes - REST 1->7 and 7->1 read from the table |
| C30 | `DarumaMcpToolsIT#registrarCheckinStoresEightMinusQualidadeSono` | yes - tool 6 -> stored 2 |
| C31 | `CheckinRecordIT#aStoredRowIsReadOnTheHooperScale` | yes - stored 1 below the boundary raises the divergence notice |
| C32 | `CheckinRecordIT#answerTellsTheStoredRatingBack` | yes - answer and replay 6 over stored 2 |
| C33 | `DarumaMcpToolsIT#registrarCheckinDescribesAndNarratesQualityHighIsGood` | yes |
| C34 | `CheckinFormPage.test.tsx` `CheckinFormPage > labels each rating with its ends and colours the good one` | yes |
| C35 | `NightFormPage.test.tsx` `NightFormPage > labels Como acordou from péssimo to ótimo with ótimo in good` | yes |
| C36 | `StatusEngineTest#unrecordedNightCountsTheWindowMeanFromTheFirstRecord` | yes - 96.5 and 100, imputed 3 and 0 |
| C37 | `StatusEngineTest#nightsBeforeTheFirstRecordAddNoDebt` | yes - older debt 0, value 64 |
| C38 | `StatusEngineTest#noRecordInTheLastSevenIsSemDados` | yes |
| C39 | `StatusEngineTest#recordingANightNoWorseThanTheMeanNeverLowersEnergia` | partly - only nights recorded after the first record; a night recorded before it lowers Energia (finding 1) |
| C40 | `CharacterEngineGoldenTest#goldenValuesUnderRulesV4` | yes - full snapshot keyed by `Rules.CURRENT.version()` = 4 |
| C41 | `HomeIT#energiaReasonNamesNightsCountedByTheMean` | yes - plural and singular |
| C42 | `SleepRecordIT#answerCarriesEnergiaShortfallAndSleepWeek` | yes - at the service the controller and tool both call |
| C43 | `CheckinRecordIT#answerCarriesFadigaAndEstresse` | yes - 33 and 25 |
| C44 | `recordedNotice.test.ts` `nightNotice > writes the points and the week the night counts in` | yes |
| C45 | `recordedNotice.test.ts` `nightNotice > writes the Energia line with the shortfall or sono completo` | yes (absent case in the sibling test) |
| C46 | `recordedNotice.test.ts` `checkinNotice > writes Fadiga and Estresse` | yes |
| C47 | `HomePage.test.tsx` `HomePage > shows the record notice as a success status` | yes |
| C48 | `nights.test.ts` `nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta` | yes |
| C49 | `DarumaNarrationTest#sleepNarrationAddsTheEnergiaChange` | yes |
| C50 | `CharacterEngineTest#goodWeekAchievementNamesItsWeek` | yes |
| C51 | `WeekIT#otherWeeksCarryNoSuggestions` | yes - past, future empty; current non-empty |
| C52 | `WeekPage.test.tsx` `WeekPage > shows a closed week as its summary only` | yes |
| C53 | `WeekPage.test.tsx` `WeekPage > titles the current week's summary Semana passada` | yes |
| C54 | `WeekIT#futureWeekHasNoSummary` | yes |
| C55 | `WeekIT#otherWeeksCarryNoFolgaBalance` | yes for the API; the page half of UIR-06 AC5 has no test (finding 2) |
| C56 | `WeekIT#dayNightCarriesTheWakeTimeAndTargetOfTheWakeDay` | yes - Saturday's 08:00, not Friday's 06:00, drift −95 |
| C57 | `weekGrid.test.ts` `weekGrid > marks each column as decided` | yes for the marks; the wake line the claim names sits in another test no check names (finding 5) |
| C58 | `WeekPage.test.tsx` `WeekPage > expands and collapses a day's detail` | yes |
| C59 | `saudeLine.test.ts` `saudeLine > writes no change, already at max and the signed change with the value` | yes |
| C60 | `SuggestionsTest#trainingLineListsPlannedThenFreeShortDays` | yes - planned only, planned+free, free only, session day excluded |
| C61 | `HomePage.test.tsx` `HomePage > orders the notice, companion, Hoje, Condições, Hábitos and Conquistas` | yes |
| C62 | `HomePage.test.tsx` `HomePage > shows the mood with its reason` | yes |
| C63 | `HomePage.test.tsx` `HomePage > shows a recorded night with Corrigir` | no - the check icon the criterion names is not asserted (finding 4) |
| C64 | `HomePage.test.tsx` `HomePage > shows the expected night as not recorded, or no night at all for a new player` | yes |
| C65 | `HomePage.test.tsx` `HomePage > shows one check-in row with the still questions under it` | yes |
| C66 | `HomePage.test.tsx` `HomePage > shows a done check-in with Corrigir` | no - the check icon is not asserted (finding 4) |
| C67 | `HomePage.test.tsx` `HomePage > shows today's planned routine` | yes |
| C68 | `HomePage.test.tsx` `HomePage > fills each bar with its meaning` | yes |
| C69 | `HomePage.test.tsx` `HomePage > shows habit names in sentence case` | yes - fixture label is lower case, name is read |
| C70 | `HomePage.test.tsx` `HomePage > states a condition's end once` | yes |
| C71 | `NightFormPage.test.tsx` `NightFormPage > prefills from today's wake target and the last sleep time` | yes (empty case in the sibling test) |
| C72 | `NightFormPage.test.tsx` `NightFormPage > names the night and reveals the date on outra noite` | yes |
| C73 | `NightFormPage.test.tsx` `NightFormPage > shows the duration while both times are filled` | yes |
| C74 | `NightFormPage.test.tsx` `NightFormPage > opens a recorded night with its values and the replace notice` | yes |
| C75 | `CheckinFormPage.test.tsx` `CheckinFormPage > opens today's check-in with its ratings and the replace notice` | yes |
| C76 | `SheetPage.test.tsx` `SheetPage > draws each attribute's sparkline with its first and last values` | yes |
| C77 | `AppRouter.test.tsx` `AppRouter > shows each screen's title in its header` | yes |
| C78 | `AppRouter.test.tsx` `AppRouter > links secondary screens back to their parent` | yes |
| C79 | `AppRouter.test.tsx` `AppRouter > shows the Daruma brand only on the login screen` | yes |
| C80 | `ProfilePage.test.tsx` `ProfilePage > uses outline buttons for its four sections` | no - claims no screen has more than one primary, tests Perfil only (finding 3) |
| C81 | `SheetPage.test.tsx` `SheetPage > marks the chosen companion pressed in accent` | yes |
| C82 | `duration.test.ts` `formatDuration > writes 45 min, 1 h 35, 2 h 24 and 3 h` | yes |
| C83 | `HomeIT#energiaReasonWritesHoursAndMinutes` | yes |
| C84 | `duration.test.ts` `withUnit > joins number and unit with a no-break space` | yes |
| C85 | `ConditionEngineTest#dorExitNamesTheEndRelativeToToday` | yes - amanhã, hoje, em dd/mm |
| C86 | `pt-BR.test.ts` `copy > writes 1 página and 1.234 páginas` | yes |
| C87 | `SheetPage.test.tsx` `SheetPage > writes Vigor out of 100 and VO2max with its unit` | yes |
| C88 | `TrainingPage.test.tsx` `TrainingPage > draws each progression with its first and last e1RM in kg` | yes |
| C89 | `AccountPage.test.tsx` `AccountPage > says export covers everything Daruma keeps` | yes |
| C90 | `AccountPage.test.tsx` `AccountPage > says delete covers everything and keeps the account` | yes |
| C91 | `appIcon.test.ts` `app icon > is 32 by 32 rects on the background colour and the theme colour matches` | yes |
| C92 | `AccountPage.test.tsx` `AccountPage > puts each section in a panel with delete in danger and the version last` | yes |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| Recording a night no worse than the mean lowers Energia when the night is older than the first recorded night (UIR-04 AC4, goal "never cheaper to skip") | Throwaway `StatusEngine.compute` at 2026-12-08: night 1 back of 6 h 30 alone gives Energia 92; adding a 7 h 30 night (debt 0) 10 nights back gives 68 - the first record moves back and nights 2..9 are imputed at the new mean 0.5 h (imputed=8). C39's test only records nights after the first record. | Decide with Lucas how a record before the first record moves the boundary (AC1+AC2 as written produce this); append a criterion and a check that records a night before the first record and asserts Energia does not fall | deferred by Lucas in c9f3343d (Handoff "Deferred"); no check yet |
| The page half of UIR-06 AC5 has no test: outside the current week a habit shows "<n> folga(s) usada(s)" and never "guardada" | `HabitList.tsx:26-28` branches on `folgas == null`; no test renders `folgas: null` with `folgaUsed > 0`; C55 is the API only | Add a WeekPage (or HabitList) test with `folgas: null, folgaUsed: 2, folgaEarned: 1` asserting "2 folgas usadas" and "folga ganha" and no "guardada", and name it in C55 | 6aca70fa: `WeekPage.test.tsx` `shows folgas used and earned, never kept, outside the current week`, named in C55 |
| C80 claims no screen has more than one primary button; its test checks Perfil only | `ProfilePage.test.tsx` `uses outline buttons for its four sections` | Add an AppRouter loop over every signed-in route asserting at most one `bg-action` button, and point C80 at it | 6aca70fa: `AppRouter.test.tsx` `gives every signed-in screen at most one primary button`, named in C80 |
| C63 and C66 do not assert the check icon UIR-07 AC3 and AC6 name | `HomePage.test.tsx` `shows a recorded night with Corrigir` / `shows a done check-in with Corrigir` assert text and hrefs only | Assert the check icon's rects (as `Notice.test.tsx` does) in the night and check-in rows | 6aca70fa: `HomePage.test.tsx` rows assert the check icon rect (6,2) in C63 and C66's tests |
| The day detail's wake line (UIR-06 AC6, page half) is proven by no named check; C57 claims it but names the marks test | `weekGrid.test.ts` `writes the wake line against the target of the day the player woke` exists, unnamed | Name that test in a proof for UIR-06 AC6 (C56 page half or a new check) | 6aca70fa: `weekGrid.test.ts` `writes the wake line against the target of the day the player woke`, named in C57 |
