# Daruma: edit the profile in the app Specification

**Approved**: 2026-12-07 - user: "Ta, e a parte de fazer pelo app?" (unattended run delegated: "Não quero decidir nada")

## Problem Statement

Daruma's profile (birth date, sex), body weight, targets and VO2max can only be set by telling Claude (MCP tools `configurar_perfil`, `configurar_metas`, `registrar_peso`, `registrar_vo2max`). The app writes only the night, the check-in and the companion. Lucas wants to edit all of it in the PWA too, so a missing birth date or a new weight does not need a chat.

## Goals

- [ ] `GET /api/daruma/profile` answers everything the form needs in one call; four write routes reuse the services the MCP tools call.
- [ ] A "Perfil" page at `/perfil` edits Dados, Peso, Metas and VO2max, each prefilled from the server and saved on its own.
- [ ] The page is reached from Conta and from the Ficha's "complete o perfil" notice.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Choosing the companion on Perfil | Already on Ficha (`CompanionPicker`); one place only (U11). |
| Weight or VO2max history, charts, editing or deleting a past record | The request asks to register and show the last one; the Ficha already shows the series. |
| Picking the day of a weight or VO2max in the app | The request says "peso de hoje"; the API accepts an optional day for later use (U13). |
| Picking the day targets start | The request fixes it: this week's Monday, past weeks unchanged (U12). |
| A fifth tab in the bottom navigation | Four tabs fill 390 px; Perfil is a sub-screen of Conta and Ficha (U9). |
| Clearing the birth date or the sex | The tool cannot either: only what is sent changes (U16). |
| Gyms, routines, books, reading logs, training | Still through Claude (daruma-habitos U3). |
| New MCP tools or a change to the existing ones | Untouched; the app reuses the same services. |

---

## Unattended decisions (taken on the user's behalf)

Lucas, 2026-12-07: "Não quero decidir nada." Each decision below was taken on his behalf and can be changed after he sees the finished version.

- **U1 - Routes.** `GET /api/daruma/profile`, `PUT /api/daruma/profile` (birth date, sex), `PUT /api/daruma/profile/targets`, `POST /api/daruma/profile/weight`, `POST /api/daruma/profile/vo2max`, constants in `ProfileRoutes`. The existing `PUT .../profile/companion` stays.
- **U2 - Read shape.** `{ birthDate, sex, companion, targets: { effectiveFrom, trainingPerWeek, readingDaysPerWeek, wake }, weight: { day, kg } | null, vo2max: { day, value, source, cooperDistanceMeters } | null }`. Missing values are `null`; `companion` is `cat` until chosen. `wake` is an object keyed `MONDAY`..`SUNDAY` with `HH:mm` text values, a day without a time absent. (The answer of the targets write keeps the existing `TargetsResponse` encoding, `HH:mm:ss`; the app does not read its wake.)
- **U3 - Targets in force** are the row in force on the game's today in the request's zone (`Time-Zone` header, else the player's zone, else the default); a row that starts later is not shown. With no row, the defaults of `Rules.CURRENT` apply, `effectiveFrom` is `null` and `wake` is empty.
- **U4 - Latest** weight and VO2max are the effective value (newest of the newest day, removals honoured) the Ficha already uses; VO2max also carries its source and, for a Cooper run, the distance.
- **U5 - Source.** The four writes store `source = pwa`.
- **U6 - Sources of VO2max on the wire** are `lab`, `watch` and `cooper` only (the stored words); the Portuguese aliases stay an MCP convenience.
- **U7 - One page, four independent forms.** Each section has its own button, request and feedback; saving one never resends or resets another, and there is no "save all".
- **U8 - Feedback stays on the page.** The night and check-in forms leave for Início because they finish a ritual; Perfil is a settings screen where several sections are edited in a row, so a success is a `role="status"` sentence under the section's button and a failure is a `role="alert"` sentence in the same spot and style as the night form's (`recordErrorMessage`: the rule's own text for a 422, the offline notice, a generic line).
- **U9 - Navigation.** Conta gets a "Perfil" link (`LinkButton`) above Meus dados; the Ficha's "Complete o perfil" notice gains a link to Perfil. The bottom tabs do not change.
- **U10 - Components.** `FormField` gains an `inputMode` prop (pt-BR numbers are typed with a comma, so number fields are text inputs with a decimal keypad); a new `SelectField` joins `components/form` for sex and VO2max source, styled like `FormField`.
- **U11 - Companion** is not repeated on Perfil.
- **U12 - Targets** apply from this week's Monday (the service's default); the form sends all of training/week, reading days/week and the seven wake times, an empty time sending `null` (clears that weekday).
- **U13 - Weight and VO2max** are recorded for today in the app (no `day` sent); the API takes an optional `day` like the tools.
- **U14 - Validation lives in two places.** The form refuses out-of-range values with pt-BR text before sending; the API validates the same ranges (weight 30-300 kg and VO2max 10-90 in the service with their pt-BR details, training and reading 1-7, Cooper distance 500-5000 m by bean validation). A request that bypasses the form and breaks a bean constraint gets the generic 422 `validation-failed`.
- **U15 - A Cooper save** shows the converted value ("VO2max de 51,3 registrado (teste de Cooper, 2800 m)").
- **U16 - Dados** sends only the filled fields; with both empty the form asks for at least one and sends nothing.
- **U17 - Prefill refresh.** A successful save refreshes the `daruma` queries (Ficha, Início too), so the "último" lines and the prefilled values show what was saved.

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Decimal separator in kg and VO2max | Comma or dot accepted, sent as a number | pt-BR keyboard (U10) | y - delegated |
| Time of a wake field | `type="time"`, sent as `HH:mm` | Same input as the night form | y - delegated |
| Sex options | "Masculino" (M), "Feminino" (F), plus an empty choice "Não informado" that sends nothing | The tool takes M or F only (U16) | y - delegated |
| Reading the profile creates no row | A read never writes (CharacterService rule) | existing rule | y - code settles it |

**Open questions:** none - all resolved or logged above (unattended run; see Unattended decisions).

---

## User Stories

### P1: Read the profile ⭐ MVP

**User Story**: As Lucas, I want one call that tells the app everything the profile form shows.

**Acceptance Criteria**:

1. WHEN a player with a profile, targets, a weight and a VO2max requests `GET /api/daruma/profile` THEN the API SHALL answer 200 with `birthDate`, `sex`, `companion`, `targets` (`effectiveFrom`, `trainingPerWeek`, `readingDaysPerWeek`, `wake`), `weight` (`day`, `kg`) and `vo2max` (`day`, `value`, `source`, `cooperDistanceMeters`) as stored.
2. WHEN a player with nothing stored requests it THEN the API SHALL answer 200 with `birthDate`, `sex`, `weight` and `vo2max` null, `companion` `cat`, the default `trainingPerWeek` and `readingDaysPerWeek`, `effectiveFrom` null and an empty `wake`.
3. WHILE a targets row starts after the game's today, the API SHALL answer the newest row that has already started.
4. WHEN the latest VO2max is a Cooper run THEN the API SHALL answer its `cooperDistanceMeters`; for another source it SHALL be null.

**Independent Test**: set values through Claude, open the route, see them.

### P1: Write the profile

**User Story**: As Lucas, I want to save my birth date and sex, my targets, my weight and my VO2max over HTTP.

**Acceptance Criteria**:

1. WHEN `PUT /api/daruma/profile` names only `sex` THEN the API SHALL store it and keep the birth date and the companion.
2. IF the birth date is after the game's today THEN the API SHALL refuse with 422 `validation-failed` ("Data de nascimento no futuro.") and store nothing.
3. IF `sex` is not `M` or `F` THEN the API SHALL refuse with 400 and store nothing.
4. WHEN `PUT /api/daruma/profile/targets` names `trainingPerWeek` THEN the API SHALL store a new row from this week's Monday that copies the reading target and the wake times in force and leaves the older rows unchanged.
5. IF `trainingPerWeek` or `readingDaysPerWeek` is below 1 or above 7 THEN the API SHALL refuse with 422 and store nothing.
6. WHEN a wake time is sent as `null` for a weekday THEN the API SHALL store the new row without a time for that weekday and keep the other days.
7. WHEN `POST /api/daruma/profile/weight` sends `kg` without a day THEN the API SHALL store it for the game's today with source `pwa` and answer the day and the kg.
8. IF `kg` is below 30 or above 300 THEN the API SHALL refuse with 422 "Peso inválido: use de 30 a 300 kg." and store nothing.
9. IF the weight's `day` is after the game's today THEN the API SHALL refuse with 422 "Esse dia ainda não chegou." and store nothing.
10. WHEN `POST /api/daruma/profile/vo2max` sends source `lab` and a value THEN the API SHALL store it with source `lab` and answer the stored value.
11. WHEN it sends source `cooper` and a distance THEN the API SHALL store `(distance - 504.9) / 44.73` rounded to one decimal with the distance, so 2800 m stores 51.3.
12. IF source is `cooper` without a distance, or a distance outside 500-5000 m, or a value outside 10-90, or a source other than `lab`, `watch` and `cooper` THEN the API SHALL refuse with 422 and store nothing.
13. IF a token has only the read scope THEN a write route SHALL answer 403.

**Independent Test**: call each route with and without valid values and read the rows.

### P1: The Perfil page

**User Story**: As Lucas, I want a Perfil screen where I see and change my data.

**Acceptance Criteria**:

1. WHEN the player opens `/perfil` THEN the page SHALL request the profile and fill Nascimento, Sexo, Treinos por semana, Dias de leitura por semana and the seven wake times with the stored values, and show the latest weight and the latest VO2max as "Último: 82,5 kg · 06/12" and "Último: 51,3 (teste de Cooper, 2800 m) · 01/12" ("Nenhum registro ainda" when null).
2. WHILE the profile loads the page SHALL show the loading text, and IF it cannot be loaded THEN it SHALL show the load-failed notice with "Tentar de novo", which requests it again.
3. WHEN the player changes Nascimento and Sexo and uses "Salvar dados" THEN the page SHALL send `PUT /api/daruma/profile` with only the filled fields and show "Dados salvos." under the button.
4. IF both Nascimento and Sexo are empty WHEN the player uses "Salvar dados" THEN the page SHALL show "Informe o nascimento ou o sexo." and send nothing.
5. WHEN the player types a weight and uses "Registrar peso" THEN the page SHALL send `POST /api/daruma/profile/weight` with the number (a comma accepted), show "Peso de 82,5 kg registrado." and show the new value on the "Último" line.
6. IF the weight is empty or outside 30-300 THEN the page SHALL show "Use de 30 a 300 kg." and send nothing.
7. WHEN the player changes the targets and uses "Salvar metas" THEN the page SHALL send `PUT /api/daruma/profile/targets` with both targets as numbers and the seven wake times (an empty one as `null`) and show "Metas salvas. Valem a partir de segunda, 07/12." with the Monday the API answered.
8. IF a target is empty or outside 1-7 THEN the page SHALL show "Use de 1 a 7." and send nothing.
9. WHEN the player picks a lab or watch source and types a value and uses "Registrar VO2max" THEN the page SHALL send `POST /api/daruma/profile/vo2max` with `source` and `value`, and show "VO2max de 48,2 registrado."
10. WHEN the player picks the Cooper source THEN the page SHALL ask for the distance in metres instead of the value, send `source` `cooper` and `cooperDistanceMeters`, and show the value the API converted ("VO2max de 51,3 registrado (teste de Cooper, 2800 m).").
11. IF the VO2max value is outside 10-90 or the distance outside 500-5000 THEN the page SHALL show "Use de 10 a 90." or "Use de 500 a 5000 m." and send nothing.
12. IF the API refuses a save with a rule's text THEN the section SHALL show that text in an alert, and IF the API cannot be reached THEN "Sem conexão — nada foi registrado."; the typed values SHALL stay.
13. WHEN one section is saved THEN the other sections' typed, unsaved values SHALL stay as typed.
14. The page SHALL lay out one column of panels at 390 px with every control at least 44 px tall and no horizontal scroll.

**Independent Test**: open Perfil with data, change one section, save, see the sentence and the new "Último".

### P2: Reaching Perfil

**User Story**: As Lucas, I want to find Perfil without knowing the address.

**Acceptance Criteria**:

1. WHEN the player uses "Perfil" on Conta THEN the app SHALL open `/perfil`.
2. WHEN the Ficha shows "Complete o perfil (peso, nascimento, sexo)" THEN it SHALL offer a "Completar o perfil" link to `/perfil`.
3. The `/perfil` route SHALL need a session like the other screens.

**Independent Test**: from Conta tap Perfil.

---

## Edge Cases

- Targets saved twice in one week: a newer row of the same Monday wins (service rule); the second GET shows it.
- A weight saved twice on a day: the later record replaces it (service rule); the "Último" line shows the later.
- The page opened by a player with no rows at all: defaults (U3) fill the targets, other fields empty.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| PERF-01 | P1: Read the profile | Tasks | Pending |
| PERF-02 | P1: Write the profile | Tasks | Pending |
| PERF-03 | P1: The Perfil page (load, Dados, Peso) | Tasks | Pending |
| PERF-04 | P1: The Perfil page (Metas, VO2max, errors, layout) | Tasks | Pending |
| PERF-05 | P2: Reaching Perfil | Tasks | Pending |

---

## Sources

- The user's request, 2026-12-07: edit the profile in the app too; routes, sections and constraints as listed in the task (no capture or design file binds this feature).
- `backend/src/main/java/com/lcs/daruma/mcp/tool/ProfileTools.java` - the ranges and the services the routes reuse.
- `.specs/features/daruma-habitos/spec.md` U3 - the earlier "profile through Claude only" decision this feature reverses for the profile.

---

## Success Criteria

- [ ] Every value `configurar_perfil`, `configurar_metas`, `registrar_peso` and `registrar_vo2max` can set (except the companion, already in Ficha) can be set from `/perfil`.
- [ ] The page works at 390 px with the keyboard of a phone.
