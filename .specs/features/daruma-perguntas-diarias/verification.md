# Daruma: daily questions verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at a917aabf for C1-C32; C7, C11, C33 and C34 re-judged at 290e7996 (36 pass)
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `DailyQuestionsTest#asksAboutTheExpectedNightWhenItHasNoRecord` | yes - `containsExactly("SLEEP@2026-12-09")` with only older nights |
| C2 | `DailyQuestionsTest#asksAboutYesterdaysPlannedWorkout` | yes - exact list and routine "A" |
| C3 | `DailyQuestionsTest#asksAboutYesterdaysReadingWithTheLastReadBookFirst` | yes - order SAPIENS (12-07) before MEDITACOES (12-05) |
| C4 | `DailyQuestionsTest#asksNothingThatWasNotExpected` | yes - unplanned day at 20:00 and a book never read both empty |
| C5 | `DailyQuestionsTest#aBookIsInProgressWithinFourteenDaysAndBelowItsTotal` | yes - 14th day (11-26) in, 15th (11-25) out, pages equal to total out; window shifted by one fails it |
| C6 | `DailyQuestionsTest#asksAboutTodayFromEighteenUntilTheRollover` | yes - 18:00 and 02:00 exact ordered list, 17:59 only yesterday |
| C7 | `CharacterEngineGoldenTest#goldenValuesUnderRulesV8` | yes (re-judged after 0d26d944) - asserts `Rules.CURRENT.questions()` equals `(18:00, 14)` beside the v8 goldens |
| C8 | `DailyQuestionsTest#aRecordAnAnswerOrAFolgaClosesTheQuestion` | yes - each of record / answer / folga closes all three habits; unrecorded 12-08 plan not asked |
| C9 | `DailyQuestionsTest#aNewPlayerIsAskedOnlyAboutTheNight` | yes - plans and a book at 20:00, only the night |
| C10 | `DailyQuestionsIT#homeListsTheOpenQuestions` | yes - habits order, `when`, `day`, routine `{code,name}`, book id/title |
| C11 | `DailyQuestionsIT#theSleepQuestionIsPrefilled` | yes (re-judged after 05a87fe3) - an older night (12-03, 21:15-05:45) recorded after the 12-05 one; 22:40 / 06:30 picks the latest night, not the first or last recorded |
| C12 | `DailyQuestionsIT#removingTheRecordOpensTheQuestionAgain` | yes - empty, remove reading, `containsExactly("reading")` |
| C13 | `SleepRecordIT#recordsANightWithoutWakeFeeling` | yes - 200, duration 450, `wake_feeling IS NULL` row |
| C14 | `DarumaMcpToolsIT#registrarNoiteTakesOnlyTheTimes` | yes - schema properties and required exact, NULL row |
| C15 | `ReadingRecordIT#recordsAReadingOnTheGivenDay` | yes - stored day/pages/key, 2001 is 422 on `pages`, one fact |
| C16 | `DailyQuestionsIT#aNegativeAnswerClosesTheQuestion` | yes - response, questions empty, one `pwa` row |
| C17 | `DailyQuestionsIT#aNegativeAnswerChangesNoCount` | yes - home habits/maturity/energia, sheet and week byte-equal (reading only; the engine reads answers nowhere else) |
| C18 | `DailyQuestionsIT#answeringAClosedQuestionIsRefused` | yes - 409 type and exact detail, for answered and never-open, one row |
| C19 | `DailyQuestionsIT#aRecordAfterANegativeAnswerCounts` | yes - reading days 1 -> 2 |
| C20 | `DarumaMcpToolsIT#verPersonagemListsTheOpenQuestions` | yes - result list and narration text (sleep only) |
| C21 | `DarumaMcpToolsIT#responderPerguntaClosesTheQuestion` | yes - narration, next list empty, repeat refused |
| C22 | `useQuestionService.test.ts` `posts the answer and refreshes home` | yes - path, body, home invalidated |
| C23 | `NightFormPage.test.tsx` `sends the night without como acordou` | yes - no label, body has no `wakeFeeling` |
| C24 | `HomePage.test.tsx` `lists the open questions first` | yes - panel precedes companion and Hoje, labels "Treino · hoje" etc.; order inside the panel is the server's (C6) |
| C25 | `HomePage.test.tsx` `hides the questions panel when there is none` | yes |
| C26 | `HomePage.test.tsx` `prefills the sleep question` | yes - 23:10 / 07:00 |
| C27 | `HomePage.test.tsx` `confirms the night from its question` | yes - body night/slept/woke, panel gone after refetch |
| C28 | `HomePage.test.tsx` `shows the reading question with the book chosen` | yes - first book selected, both options |
| C29 | `HomePage.test.tsx` `records the pages from the reading question` | yes - bookId 2, pages 4, question day |
| C30 | `HomePage.test.tsx` `refuses a reading answer without valid pages` | yes - empty and 2001 both refused, no POST |
| C31 | `HomePage.test.tsx` `opens the register filled from the workout question` | yes - href `rotina=A&dia=2026-12-07`; the register's prefill from those params is existing code |
| C32 | `HomePage.test.tsx` `closes a question with a negative answer` | yes - path and body, panel gone |
| C33 | `DailyQuestionsIT#answeringUsesTheRequestZone` | yes - same body is 409 without the header (São Paulo noon) and 200 with `Time-Zone: Asia/Tokyo` (00:00, before rollover); ignoring the header fails the second call |
| C34 | `DailyQuestionsIT#retryingAnAnswerWithItsKeyAnswersTheStoredOne` | yes - same key twice, both 200 with habit/day, one row; checking "open" before the key fails the second call |

Own examples (throwaway, removed): a book last read 20 days ago and read again today is not in progress yesterday; a book finished today was in progress yesterday; 03:59 asks today, 04:00 does not - all held. A home read with `Time-Zone: Asia/Tokyo` for a player stored in São Paulo (fixed clock 15:00Z) listed "reading hoje 2026-12-07", and `POST /questions/answers` for it with the same header answered 409 `question-not-open` - see F1. `CharacterPerformanceIT` passes at HEAD (one extra indexed query and a linear pass over readings; low risk).

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| F1 - "Não li"/"Não treinei"/"Não lembro" can be refused for a question Início shows: the answer endpoint judges in the stored player zone, while home judges in the request's `Time-Zone` header | `QuestionController.java:33` reads no `Time-Zone` header; `DailyAnswerService.java:55-56` locks with `null` zone and views with `player.zone()`; throwaway IT: home with Tokyo header lists today's reading, answer with same header is 409 | read `PlayerZones.HEADER` in `QuestionController` like `ReadingController`, pass it to `lockForWrite` and to `characters.view`; add an IT with a header zone differing from the stored one | f2ed4f8a |
| F2 - C7 does not hold the 18:00 and 14-day values it claims | `CharacterEngineGoldenTest.java:550` prints only `state.questions()`, which is `[]` in all three v8 scenarios; changing `Rules.Questions` leaves C7 green | assert `Rules.CURRENT.questions()` equals `(18:00, 14)` in C7, or give a golden scenario an open question at an evening time | 0d26d944 |
| F3 - C11 cannot tell the last bedtime / last wake time from an older one | `DailyQuestionsIT.java:137-155` records a single night per player; `max` -> `min` in `HomeResponse.questions` would stay green | record two nights with different times and assert the newer night's bedtime and (no target) wake time | 05a87fe3 |
| F4 - the answer's idempotency key is stored but never honoured: a retry of an answer that reached the server gets 409 instead of the stored answer, and the web shows the error without refreshing | `DailyAnswerService.java:57-61` checks "open" before any key lookup; `useRecordMutation` resends the same key after a failure | look up `daily_answers` by `(player_id, idempotency_key)` first and return that answer; IT posting the same key twice expects 200 both times and one row | c5b0ccc7 |
