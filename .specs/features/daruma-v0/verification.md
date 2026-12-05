# Daruma v0 verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at fdfa835e (reviewed range 6f4b0535..dedacefc; second pass at fdfa835e: C58 and the pause removal D16, 162e8fd8 + fdfa835e)
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `NightRecordIT` `recordStoresAnImmutableFact` | yes - owner (issuer, subject), night, result, recorded_at, zone, schema and rules version read from the row |
| C2 | `NightClockTest` `nightWithoutDateIsTheLatestStarted` | yes - 19:59 / 20:00 / 02:00 / 03:59 / 04:00 / 12:00 |
| C3 | `NightRecordIT` `notStartedNightIsRefused` | yes - future night via REST, today 19:59:59 vs 20:00:00, message and zero rows (players too) |
| C4 | `NightRecordIT` `correctionSupersedesAndKeepsBoth` | yes - both rows, newer one scores (state FALHEI, xpGained -10) |
| C5 | `NightRecordIT` `folgaAfterDeadlineIsRefused` | yes - 23:30:01 refused with the message, 23:30:00 accepted |
| C6 | `DarumaMcpToolsIT` `futureFolgaIsAcceptedAndRemovableUntilItsDeadline`, `aFolgaCanBeRemovedUntilExactly2330OfItsNight` | yes - both tests selected since F4; the second holds the 23:30 boundary |
| C7 | `NightRecordIT` `secondFolgaInAWeekIsRefused` | yes - second folga and a planned-ahead one refused, re-marking the same night and the next week allowed |
| C8 | `CharacterIT` `nightWithoutFactIsSemRegistro` | yes |
| C9 | `NightRecordIT` `lateRecordScoresLikeOnTime` | yes - whole sheet equal, 80 XP |
| C10 | `NightRecordIT` `recordAfterWindowIsRefused` | yes - 23:59:00 accepted, 00:00 refused for record and correction, rows unchanged (see F2 for 23:59:xx) |
| C11 | `DarumaMcpToolsIT` `registrarNoiteReturnsScoreAndTemplateNarration` | yes - structured fields and the template text with the same values |
| C12 | `DarumaToolScopeIT` `writeToolWithoutWriteScopeIs403AndStoresNothing` | yes - 403, `insufficient_scope` challenge, no fact, no player |
| C13 | `CharacterPage.test.tsx` `shows the character and the seven nights of the week` | yes |
| C14 | `CharacterPage.test.tsx` `shows week progress over 5` | yes |
| C15 | `CharacterPage.test.tsx` `shows Finanças as em breve without a score` | yes |
| C16 | `CharacterPage.test.tsx` `records the default night and confirms it` | yes - request body night + result and the confirmation text |
| C17 | `CharacterPage.test.tsx` `offers to change a night already registered` | yes |
| C18 | `CharacterPage.test.tsx` `keeps the buttons enabled when the API is unreachable` | yes |
| C19 | `RequireSession.test.tsx` `sends an anonymous visitor to sign-in without requesting data` | yes - zero requests |
| C20 | walk | yes - walked; production manifest read-only probe: name "Daruma", own colours `#1b1412`, own icons |
| C21 | `ScoreEngineTest` `scoreIsDerivedFromFactsAndRules` | yes - exact XP, level, HP, done/goal, states, and a different XP under other rules |
| C22 | `ScoreEngineGoldenTest` `newRulesVersionRecomputesFromFacts` | yes - re-keyed to rules version 2 by D16 with every expected score unchanged (the diff touches only the key and the `ScoreInput` call); the return-window cases from F3 fail a window of 1 or 3 |
| C23 | `NightRecordIT` `correctionThatLowersXpKeepsTheLevel` | yes - the pause path of F1 no longer exists (D16) |
| C24 | `ScoreEngineTest` `returnBonusOncePerWeek` | yes - once per week, window of 2, first fiz only, across weeks |
| C25 | `ScoreEngineTest` `weeklyBonusThirtyOnceAtFive` | yes - 4 / 5 / 6 / folga; a bonus at 3 would fail the 4-night case |
| C26 | `ScoreEngineTest` `closedSemRegistroNightVoidsWeeklyBonus` | yes - 23:59 vs 00:00 and the all-recorded control |
| C27 | `ScoreEngineTest` `correctionBelowGoalRemovesBonus` | yes |
| C28 | `CharacterIT` `scoreResponsesCarryRulesVersion` | yes |
| C29 | `ScorePerformanceIT` `tenYearsOfFactsAnswerUnder200msAtP95` | yes - on the build machine; production number is M5 as the check says |
| C30 | `ResourceAudienceIT` `tokenAudienceAndScopesFollowTheResource` | yes for the server - audience and exact scopes, through two refreshes; but its consent post comes from `OAuthClientFlow`, which splits the scopes itself, not from the real page (F6) |
| C31 | `ResourceAudienceIT` `darumaTokensAreRefusedByFindraco` | yes |
| C32 | `ResourceAudienceIT` `findracoTokensAreRefusedByDaruma` | yes |
| C33 | `DarumaProtectedResourceMetadataIT` `metadataNamesDarumaResourceAndIssuer` | yes - also probed in production: `resource` = `https://daruma.lcsmrt.com/mcp`, scopes `daruma.read`/`daruma.write` |
| C34 | `DarumaSessionIT` `sessionsDoNotCrossProducts`, `cookieIsHostOnlyOnItsOwnPathAndNeverSentToFindracoRoutes` | yes - both tests selected since F4 |
| C35 | `LoginPage.test.tsx` `signs in through the Daruma session and opens the character` | yes |
| C36 | `DarumaIsolationIT` `playerIsIssuerAndSubjectWithNoForeignKey` | yes |
| C37 | `DarumaIsolationIT` `darumaRoleCannotReadFindracoAndHasItsOwnHistory` | yes - SQLSTATE 42501 and a separate history |
| C38 | `ArchitectureTest` `productsDoNotDependOnEachOther` | yes - verified by planting `com.lcs.daruma` -> `findraco.user.model.User`: the rule failed with 2 violations (plant removed) |
| C39 | `LogHygieneIT` `darumaRecordLogsNoFactContent` | yes |
| C40 | `AuthenticationIT`, `SessionIT`, `AuthorizationServerIT`, `OAuthRefreshIT`, `McpSecurityIT`, `McpCaptureToolsIT` | yes - none of the six files changed in the range; support helpers keep findraco defaults |
| C41 | `PauseIT` (deleted) | n/a - check removed by D16 |
| C42 | `PauseIT` (deleted) | n/a - check removed by D16 |
| C43 | `ScoreEngineTest` `pausedNightNeitherCountsNorCostsHp` (deleted) | n/a - check removed by D16 |
| C44 | `ScoreEngineTest` `pausedWeekScalesGoals` (deleted) | n/a - check removed by D16 |
| C45 | `PauseIT` (deleted) | n/a - check removed by D16 |
| C46 | `DarumaAccountIT` `exportReturnsFactsWithVersionAndZone` | yes - renamed by D16; the pause assertions went with the table, the exact three rows (size 3, another player's fact present in the DB) still hold the facts, version and zone |
| C47 | `DarumaAccountIT` `deleteErasesDarumaRowsOnly` | yes - every `public` table count compared |
| C48 | `AccountPage.test.tsx` `deletes only after typing APAGAR` | yes |
| C49 | `ScoreEngineTest` `semRegistroCostsNothing` | yes |
| C50 | `NightRecordIT` `nightIsJudgedInTheFactsZone` | yes - both directions |
| C51 | `NightRecordIT` `retryWithSameKeyStoresOneFact` | yes - service and REST |
| C52 | `CharacterIT` `emptyPlayerIsLevelOneWithFullHp` | yes |
| C53 | `NightRecordIT` `recordOnPausedNightIsRefused` (deleted) | n/a - check removed by D16 |
| C54 | `OAuthConsentPage.test.tsx` `lists what a findraco grant allows`, `lists what a Daruma grant allows` | yes for both grants since F4; but the Daruma bullet it pins, "Record nights and plan pauses", promises the pause D16 removed (F7) |
| C55 | `ScoreEngineTest` `openWeekListsUnrecordedNightsWithDeadline` | yes - exact nights and deadlines, closed week lists none |
| C56 | `DarumaMcpToolsIT` `replyListsOpenUnrecordedNightsAndDeadline` | yes - count matches the structured list; exact text held by `DarumaNarrationTest` |
| C57 | `CharacterPage.test.tsx` `shows the nights without a record and the deadline` | yes |
| C58 | `OAuthConsentPage.test.tsx` `posts each Daruma scope as its own field`; `DarumaConsentPostIT` | yes - the page test reads `FormData.getAll("scope")` from the real submit and expects `["daruma.read", "daruma.write"]`, so one space-joined field (the pre-dedacefc form) gives one value and fails; the IT posts the form's fields one `scope` per scope and asserts a code, the Daruma audience and exactly both scopes, and its sibling shows a folded field yields no code |

## Own examples

1. **Level never falls (DARUMA-03 AC 3)** - throwaway IT: fiz Mon-Thu (40 XP, level 1); on Friday 12:00 plan a pause Sat-Sun, so the goal scales to 4 and the week earns +30: the character reads **70 XP, level 2**. Cancel the pause at 13:00 (it has not started, so it is removed): the character reads **40 XP, level 1**. The level shown fell. Broken -> F1.
2. **Recording window "up to 23:59 of the Monday" (DARUMA-01 AC 8/11)** - throwaway IT: record Friday's night at Monday **23:59:30**: refused with "O prazo dessa noite acabou." (`weekClosed` is `now.isAfter(23:59:00)`). Broken -> F2.
3. **Boundary rule (C38)** - planted a Daruma class importing findraco's `User`; `productsDoNotDependOnEachOther` failed. Holds.

Throwaway files were deleted; nothing committed. The consent-page change that appeared in the tree during this run is the orchestrator's commit dedacefc, judged in F6.

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| F1 (Major) - The shown level falls after a recomputation that is not a night record: `max_level` is raised only in `NightService.record`, so a level reached through a pause (plan -> goal scales -> +30) is shown and then lost when the pause is cancelled; the same holds for a rules bump that raises the level until the next record | `NightService.java:104` is the only `raiseMaxLevel` call; `PauseService.java:51` (`plan`) and `:72` (`cancel`) never raise it; own example 1: level 2 -> 1 | raise `max_level` wherever a write can change the score (plan and cancel pause, remove folga) and decide whether a read under new rules raises it too; add an IT for plan-then-cancel keeping level 2 | a7c1dcba + 162e8fd8 - every score-moving write raises `max_level` (record, folga removal); the pause, the only path that moved the level without a record, is removed by D16, so the reported sequence no longer exists; `correctionThatLowersXpKeepsTheLevel` holds the floor |
| F2 (Minor) - A record at Monday 23:59:xx is refused although the deadline shown and specified is "23h59"; the window really ends at 23:59:00 | `NightClock.java:21` (`DEADLINE_TIME = 23:59`) with `weekClosed` at `:60` using `isAfter`; own example 2 | close the week at the end of the 23:59 minute (e.g. compare against Tuesday 00:00 with `isBefore`) and add the 23:59:30 case to `NightClockTest` / `NightRecordIT` | 0531797b - `weekClosed` compares with Tuesday 00:00, so 23:59:xx is open; `NightClockTest` `theLastMinuteOfTheDeadlineStillCountsAndTuesdayBeginsClosed` and 23:59:30 / 00:00:00 in `NightRecordIT` `recordAfterWindowIsRefused` |
| F3 (Minor) - The golden set does not fail when `returnWindowNights` changes without a version bump (its only return is one night after the falhei), so C22's second half is not held | `ScoreEngineGoldenTest.java:59` - week one answers Wednesday's falhei on Thursday; a window of 1 or 3 gives the same score | add a golden case whose fiz comes exactly 2 nights after a falhei, and one at 3 nights | 4e8c213b - three golden cases (return 2 nights after a falhei earns, 3 does not, a second return in the week does not); a window of 1 or 3 fails the golden test |
| F4 (Minor) - Three proofs select a test that holds only half of their check; the other half sits in a sibling test the proof does not run | C6 (`aFolgaCanBeRemovedUntilExactly2330OfItsNight`), C34 (`cookieIsHostOnlyOnItsOwnPathAndNeverSentToFindracoRoutes`), C54 (findraco bullets not asserted in `lists what a Daruma grant allows`) | point each proof at both tests (or move the assertions into the selected test) and assert findraco's bullets on the consent page | 3918addc, 463d11b9 - C6 and C34 name both tests; C54 also runs the new `lists what a findraco grant allows` |
| F5 (Minor) - The PWA records the night named by its last character load, not the night rule 2 picks at tap time: a screen loaded before 20:00 and tapped after it (without a refocus refetch) records the previous night; no test covers it | `daruma-web/src/features/character/CharacterPage.tsx:27` sends `character.defaultNight` | omit `night` from the PWA's default record so the server resolves it (rule 2), or refetch the character before recording; add a flow test | 476efd4e - the PWA sends no `night` and the server picks it; `CharacterPage.test.tsx` `records the night the server picks at tap time, not the one loaded earlier` (fake clock 19:00 -> 20:05) |
| F6 (Major) - Connecting Claude to Daruma looped on the consent page (fixed in dedacefc) and no check could catch it: the page posted Daruma's two scopes as one space-separated `scope` value, while C30's IT posts consent through `OAuthClientFlow`, which sends each scope as its own param (`.param("scope", scope.split(" "))`), and C54's test asserts only the bullets, never the posted fields. The two halves of the contract were tested against different shapes, and findraco's single scope hid the difference | `backend/src/test/java/com/lcs/findraco/support/OAuthClientFlow.java` consent post; `frontend/src/features/oauth/OAuthConsentView.tsx` (pre-dedacefc `<input name="scope" value={scope}>`); dedacefc adds `posts each Daruma scope as its own field`, which no check names | add a check (DARUMA-04 AC 1) whose proof runs `posts each Daruma scope as its own field`, and make the IT side assert the same wire shape the page sends (e.g. a backend IT posting consent exactly as the form does, both one-per-field and, for regression, refusing or accepting the space-separated form explicitly) | 8128d4a8, 3918addc - new check C58 naming `posts each Daruma scope as its own field` and `DarumaConsentPostIT` (one `scope` field per scope: code and Daruma-audience token; both scopes folded in one field: no code) |
| F7 (Minor) - The Daruma consent page still promises the removed pause: the `daruma.write` bullet reads "Record nights and plan pauses" / "Registrar noites e planejar pausas", and C54's test and the consent story pin that text, so the D16 sweep left a user-facing promise no tool keeps | `frontend/src/i18n/en.json:487`, `pt-BR.json:487` (`oauth.consent.recordNights`); `OAuthConsentPage.test.tsx:70,82`; `OAuthConsentView.stories.tsx:53` | reword the bullet to record nights and folgas only (both locales) and update the test and story | ad2cb44d - the bullet reads "Record nights and mark folgas" / "Registrar noites e marcar folgas"; C54's test and the story assert the new text |
