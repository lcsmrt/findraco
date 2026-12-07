# daruma-perfil-app proofs

**HEAD**: 0d60eef9
**Tree**: clean
**Shell**: /bin/sh
**Result**: 40 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#readsEverythingTh` | pass (report) |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#nothingStoredRead` | pass (report) |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#targetsReadAreThe` | pass (report) |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#vo2maxReadCarries` | pass (report) |
| C5 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#putProfileChanges` | pass (report) |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#aBirthDateInTheFu` | pass (report) |
| C7 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#anUnknownSexIsRef` | pass (report) |
| C8 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#putTargetsStoresA` | pass (report) |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#targetsOutOfRange` | pass (report) |
| C10 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#aNullWakeTimeClea` | pass (report) |
| C11 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#weightIsStoredFor` | pass (report) |
| C12 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#weightOutsideTheR` | pass (report) |
| C13 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#weightOfAFutureDa` | pass (report) |
| C14 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#vo2maxLabStoresTh` | pass (report) |
| C15 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#cooperDistanceIsC` | pass (report) |
| C16 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#vo2maxRefusalsSto` | pass (report) |
| C17 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ProfileAppIT#aReadOnlyTokenCan` | pass (report) |
| C18 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > fills every section and shows the lat` | pass |
| C19 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > shows the load-failed notice and load` | pass |
| C20 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > saves only the filled fields of Dados` | pass |
| C21 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > asks for the birth date or the sex wh` | pass |
| C22 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > records the weight typed with a comma` | pass |
| C23 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > refuses a weight outside 30 to 300 be` | pass |
| C24 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > shows four sections with their own bu` | pass |
| C25 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > saves the targets with the seven wake` | pass |
| C26 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > refuses a target outside 1 to 7 befor` | pass |
| C27 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > records a VO2max from the watch` | pass |
| C28 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > asks for the Cooper distance and show` | pass |
| C29 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > refuses a VO2max or a distance out of` | pass |
| C30 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > shows the rule's text when the API re` | pass |
| C31 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > shows the offline notice when the API` | pass |
| C32 | `run daruma / ✓ src/features/profile/ProfilePage.test.tsx > ProfilePage > keeps the unsaved values of the other` | pass |
| C33 | `run daruma / ✓ src/features/account/AccountPage.test.tsx > AccountPage > opens Perfil from the link` | pass |
| C34 | `run daruma / ✓ src/features/sheet/SheetPage.test.tsx > SheetPage > links the missing-profile notice to Perfil` | pass |
| C35 | `run daruma / ✓ src/app/routing/AppRouter.test.tsx > AppRouter > keeps Perfil behind the session` | pass |
| C37 | `run daruma / ✓ src/app/routing/AppRouter.test.tsx > AppRouter > opens Perfil at its address for a player with ` | pass |
| C36 | `walk - Perfil opened in a 390 px window shows four stacked panels, buttons and fields tall enough for a thumb ` | pass (Walked) |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning JSX conditionally, counted to its last top-level return 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > without a final return, counting runs to the end of the body 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a multi-line statement counts each of its lines 4ms
 ✓ |unit| src/features/profile/ProfilePage.test.tsx > ProfilePage > saves the targets with the seven wake times and names the Monday 99ms
 ✓ |unit| src/features/profile/ProfilePage.test.tsx > ProfilePage > refuses a target outside 1 to 7 before sending 75ms
 ✓ |unit| src/features/profile/ProfilePage.test.tsx > ProfilePage > fills every section and shows the latest weight and VO2max 20ms
 ✓ |unit| src/features/profile/ProfilePage.test.tsx > ProfilePage > shows four sections with their own buttons 21ms
 ✓ |unit| src/features/profile/ProfilePage.test.tsx > ProfilePage > records a VO2max from the watch 59ms
 ✓ |unit| src/features/profile/ProfilePage.test.tsx > ProfilePage > asks for the Cooper distance and shows the converted value 59ms
 ✓ |unit| src/features/profile/ProfilePage.test.tsx > ProfilePage > refuses a VO2max or a distance out of range before sending 130ms

 Test Files  31 passed (31)
      Tests  132 passed (132)
   Start at  13:56:09
   Duration  6.47s (transform 3.70s, setup 16.11s, collect 15.93s, tests 17.67s, environment 41.39s, prepare 4.60s)
```
