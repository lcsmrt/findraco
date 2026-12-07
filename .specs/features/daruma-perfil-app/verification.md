# Daruma: edit the profile in the app verification

**Verdict**: PASS (after fixes)
**Proofs**: `proofs.md` at 0d60eef9
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `ProfileAppIT#readsEverythingTheFormShows` | yes - after e85be625: asserts every field, with an older weight and VO2max recorded last and a same-day weight replaced; before it, one weight could not tell newest from oldest |
| C2 | `ProfileAppIT#nothingStoredReadsNullsAndDefaults` | yes - nulls, `cat`, 3/5, null effectiveFrom, empty wake |
| C3 | `ProfileAppIT#targetsReadAreTheRowAlreadyInForce` | yes - three rows, the future one ignored, the middle one read |
| C4 | `ProfileAppIT#vo2maxReadCarriesTheCooperDistanceOnlyForCooper` | yes - 2800 for Cooper, null after a newer watch reading |
| C5 | `ProfileAppIT#putProfileChangesOnlyWhatIsSent` | yes - response and row both keep birth date and companion |
| C6 | `ProfileAppIT#aBirthDateInTheFutureIsRefused` | yes - tomorrow, slug and detail, no row |
| C7 | `ProfileAppIT#anUnknownSexIsRefused` | yes - 400 and no row |
| C8 | `ProfileAppIT#putTargetsStoresARowFromMondayCopyingTheRest` | yes - Monday, copied reading and wake, older row intact |
| C9 | `ProfileAppIT#targetsOutOfRangeAreRefused` | yes - 0 and 8 for both targets, no row |
| C10 | `ProfileAppIT#aNullWakeTimeClearsThatDay` | yes - Monday cleared, Tuesday kept, Wednesday set |
| C11 | `ProfileAppIT#weightIsStoredForTodayFromThePwa` | yes - day, kg and source `pwa` in the row |
| C12 | `ProfileAppIT#weightOutsideTheRangeIsRefused` | yes - 29/301 refused with the text, 30/300 stored |
| C13 | `ProfileAppIT#weightOfAFutureDayIsRefused` | yes - detail asserted, no row |
| C14 | `ProfileAppIT#vo2maxLabStoresTheValue` | yes - 48.2, `lab`, `pwa`, no distance |
| C15 | `ProfileAppIT#cooperDistanceIsConverted` | yes - 51.3 and 2800 in answer and row |
| C16 | `ProfileAppIT#vo2maxRefusalsStoreNothing` | yes - every named case plus lab without a value, no row |
| C17 | `ProfileAppIT#aReadOnlyTokenCannotWrite` | yes - after c8064c83: the VO2max case was a PUT on a POST route (403 came from the filter, the app's route was never called) |
| C18 | `ProfilePage.test.tsx` `fills every section and shows the latest weight and VO2max` | yes - every field value and both exact Último lines |
| C19 | `ProfilePage.test.tsx` `shows the load-failed notice and loads again on retry` | yes |
| C20 | `ProfilePage.test.tsx` `saves only the filled fields of Dados` | yes - exact body `{ sex: "F" }` from an empty profile |
| C21 | `ProfilePage.test.tsx` `asks for the birth date or the sex when Dados is empty` | yes - text and zero writes |
| C22 | `ProfilePage.test.tsx` `records the weight typed with a comma and updates the last weight` | yes - body 82.5, sentence and new Último line |
| C23 | `ProfilePage.test.tsx` `refuses a weight outside 30 to 300 before sending` | yes - empty, 29, 301; zero writes at the end |
| C24 | `ProfilePage.test.tsx` `shows four sections with their own buttons` | yes - one button per region |
| C25 | `ProfilePage.test.tsx` `saves the targets with the seven wake times and names the Monday` | yes - exact body with nulls and the Monday sentence |
| C26 | `ProfilePage.test.tsx` `refuses a target outside 1 to 7 before sending` | yes - empty, 0, 8; zero writes |
| C27 | `ProfilePage.test.tsx` `records a VO2max from the watch` | yes - exact body and sentence |
| C28 | `ProfilePage.test.tsx` `asks for the Cooper distance and shows the converted value` | yes - value field gone, exact body and sentence |
| C29 | `ProfilePage.test.tsx` `refuses a VO2max or a distance out of range before sending` | yes - 9/91 and 499/5001; zero writes |
| C30 | `ProfilePage.test.tsx` `shows the rule's text when the API refuses a save and keeps the values` | yes - on the weight section only; the four sections share `recordErrorMessage` and `SectionFeedback` |
| C31 | `ProfilePage.test.tsx` `shows the offline notice when the API is unreachable` | yes - same scope as C30 |
| C32 | `ProfilePage.test.tsx` `keeps the unsaved values of the other sections` | yes |
| C33 | `AccountPage.test.tsx` `opens Perfil from the link` | yes - location becomes `/perfil` |
| C34 | `SheetPage.test.tsx` `links the missing-profile notice to Perfil` | yes - href `/perfil` |
| C35 | `AppRouter.test.tsx` `keeps Perfil behind the session` | partly - holds that Perfil is not rendered outside the session, but passed with the route removed (catch-all to Início, then sign-in); C37 added |
| C36 | walk (Handoff `**Walked:**`) | yes - 390 px window, scrollWidth 390, controls >= 44 px; walked against a stand-in API, the real contract checked below |
| C37 | `AppRouter.test.tsx` `opens Perfil at its address for a player with a session` | yes - fails with the `/perfil` route removed (tried) |

## Own examples

Run at e09fb09a as a throwaway IT against the real backend (Testcontainers Postgres), not committed:

- Four weights: 90 kg six days ago recorded last, 84 then 82.5 kg yesterday: GET answers yesterday, the replaced value. Holds.
- The exact targets body the PWA sends (seven keys, `HH:mm`, nulls) is accepted; GET answers `wake` as `HH:mm` with cleared days absent, so the form's `^\d{2}:\d{2}$` check accepts its own prefill. The PUT answer encodes `HH:mm:ss` (U2), which the app does not read. Holds.
- `Time-Zone: Pacific/Kiritimati`: the weight without a day lands on that zone's game today (2026-12-08 while the default zone is on 12-07) and the GET with the same header reads it. Holds.
- No token: GET and POST answer 401. PUT on the VO2max route with a write token answers 405 - which is how C17's PUT case was found to miss the route.

Contract: `daruma-openapi.json` matches `daruma-web/src/api/dtos.ts` for all five routes (field names, nullability, `lab|watch|cooper`, `Sex` M/F). Every new route sits under `/api/daruma/**` (GET needs `daruma.read`, the rest `daruma.write`). v1: all `com.lcs.daruma` ITs plus `DarumaOpenApiSnapshotIT` pass at 0d60eef9 (MCP tools, Ficha, night, measurement ITs unchanged).

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| C1 does not tell the newest weight or VO2max from the oldest | one weight and one VO2max seeded; a `reduce` keeping the first would pass | seed an older day recorded last and a same-day replacement | e85be625 - C1 |
| C17 never calls the VO2max route the app uses | the read-only token was sent as PUT to a POST route; with a write token that answers 405 | send POST to `/profile/vo2max` | c8064c83 - C17 |
| C35 passes with `/perfil` not registered at all | removing the route keeps it green: the catch-all redirects to Início, which sends to sign-in | render Perfil at `/perfil` for a signed-in player (new C37) | 0d60eef9 - C37 |

## Notes for the user (not defects against the approved spec)

- A Cooper distance of 500-949 m or about 4533-5000 m passes the form ("Use de 500 a 5000 m.", PERF-04 AC 11) but converts to a VO2max outside 10-90, so the API refuses it with "VO2max fora do intervalo: use de 10 a 90 ml/kg/min." in the section's alert. Same bounds as the MCP tool; changing them would be a new criterion.
- The form refuses 9.96 and 90.04 while the API rounds them to 10.0 and 90.0 and accepts; the form is the stricter side.
