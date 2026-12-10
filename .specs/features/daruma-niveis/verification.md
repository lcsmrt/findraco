# Daruma Níveis verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 19e0dc1b
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `LadderTest` `theLadderHasEightTiersOfFourDivisionsFromIvToI` | yes |
| C2 | `LadderTest` `positionMapsToTierByStartsAndToDivisionByQuarters` | yes |
| C3 | `AttributeEngineTest` `forcaRanksEachLiftOnTheLadderAndTheAttributeOnTheMeanPosition` | yes |
| C4 | `AttributeEngineTest` `aboveEliteTheRatioExtrapolatesToOneHundredAndCapsAtLendaI` | yes |
| C5 | `AttributeEngineTest` `resistenciaRanksVo2maxBetweenTheFloorTheCooperPointsAndTheTop` | yes |
| C6 | `AttributeEngineTest` `vigorIsItsOwnPositionAndSabedoriaRanksThePagesOfTheLastYear` | yes |
| C7 | `AttributeEngineTest` `aLevelFallsWhenDetrainingLowersItsMeasure` | yes |
| C8 | `CharacterEngineGoldenTest` `goldenValuesUnderRulesV6` | yes |
| C9 | `SheetIT` `sheetCarriesEachAttributesLevelAndNextStep` | yes |
| C10 | `SheetPage.test.tsx` `shows one line per attribute with its tier, division and next step` | yes |
| C11 | `SheetPage.test.tsx` `says topo da escada at Lenda I` | yes |
| C12 | `SheetPage.test.tsx` `shows one line per attribute with its tier, division and next step` | yes |
| C13 | `DarumaMcpToolsIT` `verFichaNamesEachAttributesTierDivisionAndNextStep` | yes |
| C14 | `SheetPage.test.tsx` `opening a line lists the eight tiers with the player's tier and division marked` | yes |
| C15 | `SheetPage.test.tsx` `each detail says what the position means for that attribute` | yes |
| C16 | `SheetPage.test.tsx` `opening a line lists the eight tiers with the player's tier and division marked` | yes |
| C17 | `SheetPage.test.tsx` `lists each lift with its level, ratio, source set and the load for its next division` | yes |
| C18 | `AttributeEngineTest` `nextLoadIsTheSourceRepsLoadThatReachesTheNextDivisionRoundedUp` | no - passes on the four worked loads, but the rule breaks where the inverse lands exactly on a 2.5 kg step (see findings) |
| C19 | `SheetPage.test.tsx` `lists each lift with its level, ratio, source set and the load for its next division` | yes |
| C20 | `AttributeEngineTest` `nextVo2maxVigorAndPagesReachTheNextDivision` | no - passes on 42.5 / 66.7 / 600 / 0, but a next VO2max that lands exactly on a tenth does not reach the division (see findings) |
| C21 | `SheetPage.test.tsx` `each detail shows its measure and the measure that reaches the next division` | yes |
| C22 | `SheetPage.test.tsx` `each detail shows its measure and the measure that reaches the next division` | yes |
| C23 | `SheetPage.test.tsx` `each detail shows its measure and the measure that reaches the next division` | yes |
| C24 | `SheetPage.test.tsx` `a new player's Ficha says what earns each first level` | yes |
| C25 | `SheetPage.test.tsx` `a new player's Ficha says what earns each first level` | yes |
| C26 | `SheetPage.test.tsx` `with a profile it asks for a ruler set and a VO2max` | yes |
| C27 | `SheetPage.test.tsx` `with a profile it asks for a ruler set and a VO2max` | yes |
| C28 | `SheetPage.test.tsx` `a new player's Ficha says what earns each first level` | yes |
| C29 | `SheetPage.test.tsx` `a new player's Ficha says what earns each first level` | yes |
| C30 | `SheetIT` `missingReasonsFollowTheProfileTheRulerSetsAndTheVo2max` | yes - but only for a profile missing all three fields; bodyweight alone is not covered (see findings) |
| C31 | `AttributeEngineTest` `forcaRanksEachLiftOnTheLadderAndTheAttributeOnTheMeanPosition` | yes |
| C32 | `SheetPage.test.tsx` `draws each month's position on a fixed 0-100 scale with the tier starts` | yes |
| C33 | `seriesView.test.ts` `fewer than three months read as text` | yes |
| C34 | `seriesView.test.ts` `the same division in every month reads stable` | yes |
| C35 | `seriesView.test.ts` `each column keeps its month's slot and its position as height` | yes |
| C36 | `SheetIT` `resistenciaKeepsItsLevelWithoutBodyweightWhileForcaAsksForTheProfile` | yes - added in the fix round (a35291c0); tightened by the orchestrator to assert the same level with and without a weight |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| The next load can fail to reach the next division, and can equal the load he already lifted (NIV-05 AC4) | Throwaway sweep at HEAD (6 profiles x 3 lifts x reps 1-10 x 0-260 kg, 11,281 cases): male 30, 80 kg, supino 30 kg × 10 shows `nextKg` 35, but 35 kg × 10 is still Iniciante III (position 9.99999…, not 10); at 35 kg × 10 itself `nextKg` is again 35. Same for supino 37.5/40 × 10 (next 40), agachamento 55-65 × 10 (next 65), female 56, 80 kg, supino 62.5 × 1 (next 62.5). Cause: `nextKg` subtracts `ROUNDING_TOLERANCE` before `ceil`, so an inverse that is exactly a 2.5 kg multiple keeps that load, and the forward map of that load lands a float hair under the division start | Make "reaches" hold on the forward map: after rounding, rank the candidate load through the same forward path and add a step while it does not reach the next division (or put the tolerance in `Ladder.level` at step starts); add the 30 kg × 10 / 35 kg × 10 case to C18's test || e9fb195a - C18 |
| The next VO2max can fail to reach the next division (NIV-06 AC5) | Same sweep: female 76 (band 70: 25.9/28.1/30.9/36.7), VO2max 32.4-33.8 shows `nextVo2max` 33.8 → Avançado II, but 33.8 ranks Avançado III (Avançado II starts at 87.5 = exactly 33.8 in decimal, 87.4999… in float); female 20, 36.6-37.8 shows 37.8 → Praticante I, which 37.8 does not reach. `ceilTenth`'s tolerance has the same flaw; Vigor's `nextValue` shares `ceilTenth`. Sabedoria pages passed the sweep (0-37,000) | Same fix as above for `ceilTenth` (verify the rounded value ranks at the next step); add the female-76 33.8 case to C20's test || e9fb195a - C20 |
| Resistência ranks with no bodyweight, where the spec says it shows "Complete o perfil" (NIV-07 AC2) | Spec P2 AC2: "IF the profile lacks bodyweight, birth date or sex THEN Força and Resistência SHALL each show…". `AttributeEngine.resistencia` sets `profileMissing` only on sex or birth date (design.md:150, 177 narrowed it). Throwaway: male 30, VO2max 42.5, no weight → Resistência Intermediário IV, Força PROFILE. C30 only tests a profile missing all three | Either confirm the design's narrower rule by appending a criterion to the spec (Resistência needs only sex and birth date) with a check, or make Resistência's PROFILE include bodyweight; test the bodyweight-only case || a35291c0 - C36 (NIV-09) |
