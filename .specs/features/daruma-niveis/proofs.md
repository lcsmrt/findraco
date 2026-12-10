# daruma-niveis proofs

**HEAD**: 19e0dc1b
**Tree**: clean
**Shell**: /bin/sh
**Result**: 38 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='LadderTest#theLadderHasEightTier` | pass (report) |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='LadderTest#positionMapsToTierByS` | pass (report) |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaRanksEa` | pass (report) |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aboveEliteTh` | pass (report) |
| C5 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#resistenciaR` | pass (report) |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorIsItsOw` | pass (report) |
| C7 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aLevelFallsW` | pass (report) |
| C8 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#golden` | pass (report) |
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#sheetCarriesEachAtt` | pass (report) |
| C10 | `run daruma / ✓ SheetPage > shows one line per attribute with its tier, division and next step` | pass |
| C11 | `run daruma / ✓ SheetPage > says topo da escada at Lenda I` | pass |
| C12 | `run daruma / ✓ SheetPage > shows one line per attribute with its tier, division and next step` | pass |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verFichaNa` | pass (report) |
| C14 | `run daruma / ✓ SheetPage > opening a line lists the eight tiers with the player's tier and division marked` | pass |
| C15 | `run daruma / ✓ SheetPage > each detail says what the position means for that attribute` | pass |
| C16 | `run daruma / ✓ SheetPage > opening a line lists the eight tiers with the player's tier and division marked` | pass |
| C17 | `run daruma / ✓ SheetPage > lists each lift with its level, ratio, source set and the load for its next divisio` | pass |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#nextLoadIsTh` | pass (report) |
| C19 | `run daruma / ✓ SheetPage > lists each lift with its level, ratio, source set and the load for its next divisio` | pass |
| C20 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#nextVo2maxVi` | pass (report) |
| C21 | `run daruma / ✓ SheetPage > each detail shows its measure and the measure that reaches the next division` | pass |
| C22 | `run daruma / ✓ SheetPage > each detail shows its measure and the measure that reaches the next division` | pass |
| C23 | `run daruma / ✓ SheetPage > each detail shows its measure and the measure that reaches the next division` | pass |
| C24 | `run daruma / ✓ SheetPage > a new player's Ficha says what earns each first level` | pass |
| C25 | `run daruma / ✓ SheetPage > a new player's Ficha says what earns each first level` | pass |
| C26 | `run daruma / ✓ SheetPage > with a profile it asks for a ruler set and a VO2max` | pass |
| C27 | `run daruma / ✓ SheetPage > with a profile it asks for a ruler set and a VO2max` | pass |
| C28 | `run daruma / ✓ SheetPage > a new player's Ficha says what earns each first level` | pass |
| C29 | `run daruma / ✓ SheetPage > a new player's Ficha says what earns each first level` | pass |
| C30 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#missingReasonsFollo` | pass (report) |
| C31 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaRanksEa` | pass (report) |
| C32 | `run daruma / ✓ SheetPage > draws each month's position on a fixed 0-100 scale with the tier starts` | pass |
| C33 | `run daruma / ✓ seriesView > fewer than three months read as text` | pass |
| C34 | `run daruma / ✓ seriesView > the same division in every month reads stable` | pass |
| C35 | `run daruma / ✓ seriesView > each column keeps its month's slot and its position as height` | pass |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/lib/dates.test.ts > dates, steps > steps a day by a week across a month and a year end 0ms
 ✓ |unit| src/components/designSystem.test.ts > design system files > every component under src/components has a sibling story 4ms
 ✓ |unit| src/components/designSystem.test.ts > design system files > the README names every token group, type role and component 3ms
 ✓ |unit| src/components/chart/trimSeries.test.ts > trimSeries > drops the periods without a value 2ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > picks the sprite of the animal and mood 2ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > points at a sprite file that ships with the app 0ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > fewer than three months read as text 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > the same division in every month reads stable 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > each column keeps its month's slot and its position as height 0ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms

 Test Files  64 passed (64)
      Tests  262 passed (262)
   Start at  23:39:53
   Duration  13.91s (transform 1.06s, setup 7.85s, collect 5.96s, tests 15.28s, environment 29.40s, prepare 3.09s)
```
