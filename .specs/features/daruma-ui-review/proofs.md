# daruma-ui-review proofs

**HEAD**: c9f3343d
**Tree**: clean
**Shell**: /bin/sh
**Result**: 98 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run daruma / ✓ design tokens > defines every semantic colour token with a distinct value` | pass |
| C2 | `run daruma / ✓ design tokens > text tokens reach 4.5:1 and fills 3:1 on their surfaces` | pass |
| C3 | `run daruma / ✓ type scale > defines size, line height and weight per role as the spec lists` | pass |
| C4 | `run daruma / ✓ Text > uses the pixel font only for display, headline, title and stat` | pass |
| C5 | `run daruma / ✓ Text > numeric adds tabular digits without changing the family` | pass |
| C6 | `run daruma / ✓ type scale > pixel font has ligatures and synthetic bold off and loads only weight 400` | pass |
| C7 | `run daruma / ✓ spacing scale > refuses steps outside 0, 1, 2, 3, 4 and 6` | pass |
| C8 | `run daruma / ✓ design tokens > draws pixel borders and the raised shadow from --px in solid border` | pass |
| C9 | `run daruma / ✓ Icon > draws each icon as crisp rects on an 8 by 8 grid, hidden unless labelled` | pass |
| C10 | `cd daruma-web && pnpm exec vitest run --project=storybook` | pass |
| C11 | `run daruma / ✓ design system files > every component under src/components has a sibling story` | pass |
| C12 | `run daruma / ✓ design system files > the README names every token group, type role and component` | pass |
| C13 | `run daruma / ✓ Button > sinks when pressed and greys out without opacity when disabled` | pass |
| C14 | `run daruma / ✓ Button > offers primary, outline and danger in Button and LinkButton` | pass |
| C15 | `run daruma / ✓ Panel > draws the default, danger and success insets` | pass |
| C16 | `run daruma / ✓ Notice > success is a status with a check and error an alert with an x` | pass |
| C17 | `run daruma / ✓ EmptyState > shows the sentence and the next-step link` | pass |
| C18 | `run daruma / ✓ LoadingState > shows the blinking normal companion with the loading status` | pass |
| C19 | `run daruma / ✓ Companion > falls back to the normal sprite and lower-cases the mood` | pass |
| C20 | `run daruma / ✓ Meter > fills with its tone and turns good when a habit reaches its target` | pass |
| C21 | `run daruma / ✓ RatingField > draws digits in the option role and colours the good end` | pass |
| C22 | `run daruma / ✓ RatingField > renders the selected option pressed and checked` | pass |
| C23 | `run daruma / ✓ form fields > use the light colour scheme and a pixel chevron on the select` | pass |
| C24 | `run daruma / ✓ PageHeader > renders the title as h1 and the back link` | pass |
| C25 | `run daruma / ✓ NavBar > is fixed, full width and opaque at the bottom with safe-area padding` | pass |
| C26 | `run daruma / ✓ activeTab > maps child routes to their parent tab` | pass |
| C27 | `run daruma / ✓ Sparkline > writes first and last values and starts at the first value` | pass |
| C28 | `run daruma / ✓ Sparkline > shows only the value with fewer than two points` | pass |
| C29 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#sleepQualityIs` | pass (report) |
| C30 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarChec` | pass (report) |
| C31 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#aStoredRowIsRe` | pass (report) |
| C32 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#answerTellsThe` | pass (report) |
| C33 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarChec` | pass (report) |
| C34 | `run daruma / ✓ CheckinFormPage > labels each rating with its ends and colours the good one` | pass |
| C35 | `run daruma / ✓ NightFormPage > labels Como acordou from péssimo to ótimo with ótimo in good` | pass |
| C36 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#unrecordedNightCou` | pass (report) |
| C37 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#nightsBeforeTheFir` | pass (report) |
| C38 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#noRecordInTheLastS` | pass (report) |
| C39 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#recordingANightNoW` | pass (report) |
| C40 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#goldenVal` | pass (report) |
| C41 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='HomeIT#energiaReasonNamesNight` | pass (report) |
| C42 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#answerCarriesEne` | pass (report) |
| C43 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#answerCarriesF` | pass (report) |
| C44 | `run daruma / ✓ nightNotice > writes the points and the week the night counts in` | pass |
| C45 | `run daruma / ✓ nightNotice > writes the Energia line with the shortfall or sono completo` | pass |
| C46 | `run daruma / ✓ checkinNotice > writes Fadiga and Estresse` | pass |
| C47 | `run daruma / ✓ HomePage > shows the record notice as a success status` | pass |
| C48 | `run daruma / ✓ nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta` | pass |
| C49 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#sleepNarrationA` | pass (report) |
| C50 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#goodWeekAchieve` | pass (report) |
| C51 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#otherWeeksCarryNoSugges` | pass (report) |
| C52 | `run daruma / ✓ WeekPage > shows a closed week as its summary only` | pass |
| C53 | `run daruma / ✓ WeekPage > titles the current week's summary Semana passada` | pass |
| C54 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#futureWeekHasNoSummary'` | pass (report) |
| C55 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#otherWeeksCarryNoFolgaB` | pass (report) |
| C55 | `run daruma / ✓ WeekPage > shows folgas used and earned, never kept, outside the current week` | pass |
| C56 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#dayNightCarriesTheWakeT` | pass (report) |
| C57 | `run daruma / ✓ weekGrid > marks each column as decided` | pass |
| C57 | `run daruma / ✓ weekGrid > writes the wake line against the target of the day the player woke` | pass |
| C58 | `run daruma / ✓ WeekPage > expands and collapses a day's detail` | pass |
| C59 | `run daruma / ✓ saudeLine > writes no change, already at max and the signed change with the value` | pass |
| C60 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SuggestionsTest#trainingLineListsPl` | pass (report) |
| C61 | `run daruma / ✓ HomePage > orders the notice, companion, Hoje, Condições, Hábitos and Conquistas` | pass |
| C62 | `run daruma / ✓ HomePage > shows the mood with its reason` | pass |
| C63 | `run daruma / ✓ HomePage > shows a recorded night with Corrigir` | pass |
| C64 | `run daruma / ✓ HomePage > shows the expected night as not recorded, or no night at all for a new player` | pass |
| C65 | `run daruma / ✓ HomePage > shows one check-in row with the still questions under it` | pass |
| C66 | `run daruma / ✓ HomePage > shows a done check-in with Corrigir` | pass |
| C67 | `run daruma / ✓ HomePage > shows today's planned routine` | pass |
| C68 | `run daruma / ✓ HomePage > fills each bar with its meaning` | pass |
| C69 | `run daruma / ✓ HomePage > shows habit names in sentence case` | pass |
| C70 | `run daruma / ✓ HomePage > states a condition's end once` | pass |
| C71 | `run daruma / ✓ NightFormPage > prefills from today's wake target and the last sleep time` | pass |
| C72 | `run daruma / ✓ NightFormPage > names the night and reveals the date on outra noite` | pass |
| C73 | `run daruma / ✓ NightFormPage > shows the duration while both times are filled` | pass |
| C74 | `run daruma / ✓ NightFormPage > opens a recorded night with its values and the replace notice` | pass |
| C75 | `run daruma / ✓ CheckinFormPage > opens today's check-in with its ratings and the replace notice` | pass |
| C76 | `run daruma / ✓ SheetPage > draws each attribute's sparkline with its first and last values` | pass |
| C88 | `run daruma / ✓ TrainingPage > draws each progression with its first and last e1RM in kg` | pass |
| C77 | `run daruma / ✓ AppRouter > shows each screen's title in its header` | pass |
| C78 | `run daruma / ✓ AppRouter > links secondary screens back to their parent` | pass |
| C79 | `run daruma / ✓ AppRouter > shows the Daruma brand only on the login screen` | pass |
| C92 | `run daruma / ✓ AccountPage > puts each section in a panel with delete in danger and the version last` | pass |
| C80 | `run daruma / ✓ ProfilePage > uses outline buttons for its four sections` | pass |
| C80 | `run daruma / ✓ AppRouter > gives every signed-in screen at most one primary button` | pass |
| C81 | `run daruma / ✓ SheetPage > marks the chosen companion pressed in accent` | pass |
| C91 | `run daruma / ✓ app icon > is 32 by 32 rects on the background colour and the theme colour matches` | pass |
| C82 | `run daruma / ✓ formatDuration > writes 45 min, 1 h 35, 2 h 24 and 3 h` | pass |
| C83 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='HomeIT#energiaReasonWritesHour` | pass (report) |
| C84 | `run daruma / ✓ withUnit > joins number and unit with a no-break space` | pass |
| C86 | `run daruma / ✓ copy > writes 1 página and 1.234 páginas` | pass |
| C85 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#dorExitNamesThe` | pass (report) |
| C87 | `run daruma / ✓ SheetPage > writes Vigor out of 100 and VO2max with its unit` | pass |
| C89 | `run daruma / ✓ AccountPage > says export covers everything Daruma keeps` | pass |
| C90 | `run daruma / ✓ AccountPage > says delete covers everything and keeps the account` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component whose only JSX is a fragment, at 61 lines 5ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning a JSX variable at 61 lines 6ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning a render call at 61 lines 14ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component at 61 lines 5ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > an early return counts as logic 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component inside memo, named by its variable 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > an arrow assigned to a PascalCase name 3ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning JSX conditionally, counted to its last top-level return 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > without a final return, counting runs to the end of the body 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a multi-line statement counts each of its lines 3ms

 Test Files  57 passed (57)
      Tests  212 passed (212)
   Start at  21:31:16
   Duration  11.47s (transform 887ms, setup 6.42s, collect 5.74s, tests 10.58s, environment 24.21s, prepare 2.72s)
```

`cd daruma-web && pnpm exec vitest run --project=storybook` - exit 0

```
 ✓ |storybook (chromium)| src/components/form/YesNoField.stories.tsx (3 tests) 139ms
 ✓ |storybook (chromium)| src/components/list/ActionRow.stories.tsx (3 tests) 141ms
 ✓ |storybook (chromium)| src/components/feedback/Notice.stories.tsx (3 tests) 164ms
 ✓ |storybook (chromium)| src/components/feedback/LoadFailedView.stories.tsx (1 test) 47ms
 ✓ |storybook (chromium)| src/components/navigation/PageHeader.stories.tsx (2 tests) 95ms
 ✓ |storybook (chromium)| src/components/companion/Companion.stories.tsx (4 tests) 145ms
 ✓ |storybook (chromium)| src/components/feedback/EmptyState.stories.tsx (2 tests) 109ms
 ✓ |storybook (chromium)| src/components/button/LinkButton.stories.tsx (3 tests) 146ms
 ✓ |storybook (chromium)| src/components/habits/HabitList.stories.tsx (1 test) 44ms
 ✓ |storybook (chromium)| src/components/feedback/LoadingState.stories.tsx (1 test) 53ms

 Test Files  22 passed (22)
      Tests  74 passed (74)
   Start at  21:31:29
   Duration  3.20s (transform 0ms, setup 3.10s, collect 1.15s, tests 4.55s, environment 0ms, prepare 69.19s)
```
