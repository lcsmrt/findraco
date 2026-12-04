# Daruma v0 Design

**Spec**: `.specs/features/daruma-v0/spec.md`
**Status**: Final (2026-12-03)

---

## Architecture Overview

Daruma is a second product inside the findraco Spring Boot process (D1): its own root package `com.lcs.daruma`, its own Postgres role, schema and Flyway history, its own resource server chains, its own MCP server and its own PWA served by its own nginx container on `daruma.lcsmrt.com`. The only things the two products share are the process, the database instance and the identity backend in `com.lcs.findraco.auth`, which becomes a multi-resource issuer. Daruma has no compile-time dependency on findraco classes: it talks to identity only through standard tokens (RS256 JWT, `iss`, `aud`, `sub`, `scope`), which is what makes the later split (own service, own or external issuer) a configuration change instead of a rewrite.

```mermaid
graph TD
    subgraph Browser / Claude
      FW[findraco SPA<br/>findraco.lcsmrt.com]
      DW[Daruma PWA<br/>daruma.lcsmrt.com]
      CL[Claude connectors]
    end
    subgraph "findraco-web nginx"
      N1[/api/findraco, /oauth2, /.well-known, /mcp/]
    end
    subgraph "daruma-web nginx (new)"
      N2[/api/daruma, /api/account, /mcp -> /daruma/mcp,<br/>/.well-known/oauth-protected-resource -> /daruma/...]
    end
    subgraph "findraco-api (one JVM)"
      AS[auth: authorization server<br/>multi-resource + Daruma sessions]
      FA[findraco features + /mcp]
      DA[com.lcs.daruma: API, MCP, score engine]
    end
    subgraph Postgres
      P1[(schema public<br/>role findraco)]
      P2[(schema daruma<br/>role daruma)]
    end
    FW --> N1 --> FA
    N1 --> AS
    DW --> N2 --> DA
    N2 --> AS
    CL --> N1
    CL --> N2
    FA --> P1
    AS --> P1
    DA --> P2
    DA -. "JWKSource (Nimbus type, in-process)" .-> AS
```

### Approaches considered

All three deliver the same scope; the recommendation is A.

| | A. Root package `com.lcs.daruma`, JDBC, token-only link to auth (**recommended**) | B. Feature `com.lcs.findraco.daruma` | C. Separate Spring Boot app now |
|---|---|---|---|
| Boundary | ArchUnit both ways, zero shared classes | Fights `ArchitectureTest` (a "feature" may call other features' services) and the feature list | Process boundary |
| Ops cost | One deploy, one JVM (D1) | Same | Second container, second deploy, second config, auth over the network |
| Split later | Move a package tree + Flyway folder; tokens already standard | Rename every package first | Already split |
| Verdict | Fits D1: separate to the user, cheap to run | Looks like part of findraco, against D2 | Contradicts D1 |

---

## Code Reuse Analysis

### Existing Components to Leverage

| Component | Location | How to Use |
| --- | --- | --- |
| Authorization server chain, CIMD repository, replay-revoking grant store | `auth/config/AuthorizationServerConfig`, `auth/service/CimdRegisteredClientRepository`, `ReplayRevokingAuthorizationService` | Extend: resource registry instead of the single `mcpResource` (see "Multi-resource authorization server"). Grant store unchanged. |
| RS256 signing key (`JWKSource<SecurityContext>`) | `auth/config/OAuthSigningKeyConfig` | Signs Daruma session tokens; Daruma's decoders verify with it. Injected by Nimbus type, so no findraco class crosses the boundary. |
| Session pattern (AD-009): 15-min access token + rotating hashed cookie session with reuse grace | `auth/service/SessionService`, `auth/controller/SessionCookies` | Same service and table gain an `audience`; Daruma gets its own cookie and endpoints. |
| Password check, login rate limits | `AuthenticationService`, `shared/ratelimit` | Reused unchanged by the Daruma login endpoint (it lives in `auth`). |
| MCP chain pattern (resource server, `WWW-Authenticate` challenge, audience and scope validators) | `mcp/config/McpSecurityConfig` | Copied into `daruma.mcp.config` (copy, not import: the boundary forbids it). |
| Tool runner pattern (caller from JWT, rate limit, one log line, error results) | `mcp/service/McpToolRunner` | Copied as `DarumaToolRunner`, with Daruma's copy and no argument logging. |
| Request id and request log filters | `shared/web/RequestIdFilter`, `RequestLogFilter` | Global servlet filters: they already wrap Daruma requests. `RequestLogFilter` gains a fallback that reads the user from a `JwtAuthenticationToken` subject, so Daruma sets nothing findraco-specific. |
| Integration test base | `support/AbstractIntegrationTest`, `TestcontainersConfig`, `OAuthClientFlow`, `McpClient` | Daruma ITs extend the same base (one cached context, one container); the container gets an init script for the `daruma` role and schema. Tests are outside ArchUnit's scope (`DoNotIncludeTests`). |
| Frontend session client (renew on 401, Web Lock, start-up hint) | `frontend/src/api/clients/findracoApi.ts`, `AuthProvider` | Copied and trimmed into `daruma-web` (~150 lines). Not shared: a shared package for two consumers is premature, and D2 wants nothing visual shared. |
| nginx and Dockerfile | `frontend/nginx.conf`, `frontend/Dockerfile` | Template for `daruma-web/nginx.conf` and `daruma-web/Dockerfile`. |

### Integration Points

| System | Integration Method |
| --- | --- |
| Authorization server | Config only: Daruma's resources (`<origin>/mcp`, `<origin>/api`) and scopes are entries of `app.oauth.resources`. |
| Database | Second `DataSource` (role `daruma`, `currentSchema=daruma`) declared with `defaultCandidate = false`; findraco's auto-configured DataSource, JPA and Flyway stay untouched. |
| Spring context | `FindracoApplication` adds `scanBasePackages = {"com.lcs.findraco", "com.lcs.daruma"}` and the same two roots to `@ConfigurationPropertiesScan`. JPA entity and repository scanning stay on `com.lcs.findraco` (auto-configuration packages), so Daruma classes never enter findraco's persistence unit. |
| OAuth consent page | `frontend/src/features/oauth/OAuthConsentView` lists what a grant allows; it chooses the bullets from the requested scopes (findraco vs Daruma). The only findraco UI change. |

---

## Components

### Package layout (backend)

```
backend/src/main/java/com/lcs/daruma/
  night/      controller, service, repository, model, request, response, exception   facts, record rules
  pause/      controller, service, repository, model, request, response, exception
  score/      model (pure engine, rules), service (loads facts, calls engine)
  account/    controller, service (export, delete)
  mcp/        config (server, chain, scope filter), tool, service (runner)
  shared/     config (DataSource, Flyway, tx manager, properties), security (API chain), error (problem+json, urn:daruma)
backend/src/main/resources/db/daruma/V1__create_daruma_schema.sql ...
```

Same layer names and rules as findraco (`backend-structure`), applied to the `com.lcs.daruma` root. `ArchitectureTest` gains the root and these rules: no class in `com.lcs.daruma..` depends on `com.lcs.findraco..` and vice versa (the declared contract package list is empty in v0; the spec allows one when needed); every `@Transactional` under `com.lcs.daruma` is `@DarumaTransactional`; the existing feature-layout rules run on both roots.

### Daruma persistence (`daruma.shared.config`)

- **Purpose**: A DataSource, a transaction manager and a migration history that only Daruma uses.
- **Interfaces**:
  - `@Qualifier("daruma") @Bean(defaultCandidate = false) HikariDataSource darumaDataSource()` bound to `app.daruma.datasource.*` (same JDBC URL, user `DARUMA_DATASOURCE_USERNAME`, `currentSchema=daruma`, pool max 3).
  - `@Qualifier("daruma") @Bean(defaultCandidate = false) DataSourceTransactionManager darumaTransactionManager(...)`; `@DarumaTransactional` = `@Transactional(transactionManager = "darumaTransactionManager")`.
  - `@Qualifier("daruma") JdbcClient darumaJdbc` for repositories.
  - `DarumaMigrations` (an `InitializingBean`, deliberately not a `Flyway` bean): `Flyway.configure().dataSource(darumaDataSource).schemas("daruma").defaultSchema("daruma").createSchemas(false).locations("classpath:db/daruma").load().migrate()`. Repositories depend on it, so no query runs before the schema exists.
- **Why JDBC, not JPA**: facts are append-only rows read as a whole; a second `EntityManagerFactory` would need its own JPA properties, naming strategy, Hibernate validation and `@EnableJpaRepositories` pair, all to map four tables. `JdbcClient` maps records directly. Reversible: switching to JPA later is local to Daruma.
- **Boot 4 behaviour** (docs, 4.2.0): an additional DataSource declared with `defaultCandidate=false` "prevents the auto-configured DataSource from backing off"; the same mechanism keeps auto-configured beans of the same type for `EntityManagerFactory`. That it also keeps the auto-configured JPA `TransactionManager` alive is inferred from the same mechanism, **not verified**: spike T0 proves it.

### Multi-resource authorization server (`auth`)

- **Purpose**: Issue tokens per resource (DARUMA-04 AC1) without changing what the findraco connector sees.
- **Configuration**: `app.oauth.resources` map: `findraco` {uri `${MCP_RESOURCE}`, scopes `findraco.mcp`}, `daruma-mcp` {uri `${DARUMA_ORIGIN}/mcp`, scopes `daruma.read daruma.write daruma.sensitive`}; `app.oauth.default-resource=findraco` for requests without `resource` (today's behaviour). `MCP_RESOURCE` keeps its name.
- **Changes**:
  1. `CimdRegisteredClientRepository` registers every client with the union of all scopes, so Spring's default scope validator passes; the partition by resource is enforced in step 2.
  2. The authorization request validator: `resource` absent → default resource; unknown → `invalid_target`; requested scopes not all in the resource's set → `invalid_scope`.
  3. The access-token customizer reads the resource from the grant's stored authorization request (`OAuth2Authorization` attribute holding `OAuth2AuthorizationRequest`, whose additional parameters carry `resource`), not from the token request. A token request naming another resource is `invalid_target`. This makes refresh tokens keep their audience; today the audience is a constant, so the change is invisible to findraco.
  4. Metadata `scopes_supported` lists all scopes.
- **Daruma sessions** (DARUMA-04 AC4): `AccountSessionController` in `auth`, routes `/api/account/session/daruma/{login,refresh,logout}`, declared as `PublicEndpoints`. Login reuses `AuthenticationService` and its rate limits. `SessionService` rows gain `audience` (`findraco` default, `daruma`); refresh of one audience never accepts the other's row. The access token is an RS256 JWT minted with the authorization server key: `iss` = issuer, `sub` = user id, `aud` = `${DARUMA_ORIGIN}/api`, `scope` = `daruma.read daruma.write`, 15 minutes. Cookie `daruma_session`: `HttpOnly`, `Secure`, `SameSite=Strict`, no `Domain` (host-only on `daruma.lcsmrt.com`), `Path=/api/account/session/daruma`.
- **Why cross-product sessions cannot open each other**: findraco's `JwtAuthenticationFilter` verifies HMAC with its own secret, so an RS256 Daruma token fails and the request stays anonymous (401). Daruma's decoders verify RS256 with the issuer and the exact audience, so findraco's HMAC tokens and findraco MCP tokens (`aud` = findraco `/mcp`) fail (401). Cookies are host-only, differently named and differently pathed. Password reset (`revokeAll`) ends both products' sessions, as an account action should.

```mermaid
sequenceDiagram
    participant P as Daruma PWA (daruma host)
    participant A as auth (/api/account/session/daruma)
    participant D as Daruma API (/api/daruma)
    P->>A: POST login {email, password}
    A-->>P: 200 {accessToken aud=<origin>/api} + Set-Cookie daruma_session (host-only)
    P->>D: GET /api/daruma/character (Bearer)
    D-->>P: 200 CharacterResponse
    Note over P,D: 401 after 15 min
    P->>A: POST refresh (cookie)
    A-->>P: new token + rotated cookie
```

### Daruma API chain (`daruma.shared.security`)

- **Purpose**: Resource server for `/api/daruma/**`, stateless, `@Order(3)`, before findraco's catch-all chain.
- **Rules**: decoder = `NimbusJwtDecoder.withJwkSource(jwkSource)` + issuer + audience `<origin>/api`; `GET` needs `SCOPE_daruma.read`, writes need `SCOPE_daruma.write` (Spring's bearer access-denied handler answers 403 with `insufficient_scope`). Every 401 is a `urn:daruma:problem:unauthenticated` body.
- **Identity**: `@CurrentPlayer PlayerRef(issuer, subject)` resolved from the JWT. No user id from findraco crosses: `sub` is an opaque string to Daruma.

### Daruma MCP server (`daruma.mcp`)

- **Purpose**: The Daruma connector (DARUMA-01, DARUMA-05), separate from findraco's `/mcp`.
- **Location**: backend path `/daruma/mcp`; public URL `https://daruma.lcsmrt.com/mcp` (nginx maps it). Canonical resource = `${DARUMA_ORIGIN}/mcp`.
- **Server**: a programmatic `McpSyncServer` on its own `WebMvcStreamableServerTransportProvider` (`mcpEndpoint("/daruma/mcp")`), exposed only through a uniquely named `RouterFunction` bean. Daruma tools are `SyncToolSpecification`s, **never** `@McpTool`: Spring AI's annotation scanner registers every annotated bean on the auto-configured (findraco) server. No bean of the transport-provider or server type is exposed, so findraco's auto-configuration does not back off. Spring AI documents one server per app; a second programmatic one is **unverified** and is spike T0's main question (fallback: the MCP Java SDK used directly with the same router function).
- **Chain**: its own ordered chain, ahead of findraco's catch-all, for `/daruma/mcp` and `/daruma/.well-known/oauth-protected-resource`; decoder audience `<origin>/mcp`; 401 with `WWW-Authenticate: Bearer resource_metadata="https://daruma.lcsmrt.com/.well-known/oauth-protected-resource/mcp", scope="daruma.read daruma.write"`.
- **Protected-resource metadata** (DARUMA-04 AC3): a plain controller at `/daruma/.well-known/oauth-protected-resource` returns `{resource, authorization_servers: [issuer], scopes_supported: ["daruma.read","daruma.write"], bearer_methods_supported: ["header"]}`. nginx serves it at both well-known URLs the MCP spec makes clients try (path-inserted `/.well-known/oauth-protected-resource/mcp`, then root). `daruma.sensitive` is not in `scopes_supported` (clients request all listed scopes; no v0 tool needs it) but exists at the issuer.
- **Tool scopes** (DARUMA-01 AC10): `DarumaToolScopeFilter` runs after authentication on `POST /daruma/mcp`, reads the JSON-RPC body (bounded to 64 KB, wrapped for re-reading), and for `tools/call` checks the tool's required scope from the same table that declares the tools. Missing scope → HTTP 403 with `WWW-Authenticate: Bearer error="insufficient_scope", scope="daruma.read daruma.write", resource_metadata="..."`, exactly the MCP step-up shape; nothing reaches the tool, so nothing is stored.
- **Tools** (snake_case Portuguese names, as the spec names them; outputs follow `DARUMA-01 AC9`: structured JSON plus a fixed-template `narracao`):

| Tool | Scope | Arguments |
| --- | --- | --- |
| `registrar_noite` | write | `resultado` (fiz/falhei/folga), `noite` (date, optional), `chave` (idempotency key, optional, ≤64) |
| `ver_personagem` | read | none |
| `planejar_pausa` | write | `inicio`, `fim` |
| `cancelar_pausa` | write | `pausa_id` |
| `listar_pausas` | read | none |

The tool description of `registrar_noite` tells the client to send a fresh UUID as `chave` per user intent and reuse it on retry.

### Night recording (`daruma.night`)

- **Interfaces**: `NightService.record(PlayerRef, RecordNightCommand(night?, result, idempotencyKey?, zone), Instant now): RecordNightResponse`.
- **Rules** (in the service, they need the clock and other facts): night resolution and windows (below); paused night refused ("Essa noite está em pausa."); folga deadline; one folga per week counted on effective facts excluding the night being recorded (so re-marking the same night is a correction). Writes take `SELECT ... FOR UPDATE` on the player row, so two concurrent writes cannot both pass the folga check. An idempotency key already stored returns that fact and the current score without inserting.
- **XP gained** = score after − score before, both computed by the engine in the same transaction. After the write, `players.max_level = greatest(max_level, computed level)` (the only stored derivative; see Score).

### Time: nights, rollover, zone (`daruma.night.model.NightClock`, pure)

All functions take `(Instant now, ZoneId zone)`; the zone comes from the PWA's `Time-Zone` header, else the player's stored zone, else `America/Sao_Paulo`. Each fact stores the zone it was judged in (edge case "timezone differs").

| Function | Rule | Spec |
| --- | --- | --- |
| `currentNight` | local time ≥ 20:00 → today's date, else yesterday's. 02:00 on the 3rd → night of the 2nd. | DARUMA-01 AC2 |
| `gameToday` | local date of `now − 4h` (04:00 rollover). Picks "this week" and the HP window end. | Assumption "Day rollover" |
| `hasStarted(night)` | `now ≥ night 20:00` local; future nights and today before 20:00 → "Essa noite ainda não começou." | AC3 |
| `folgaOpen(night)` | `now ≤ night 23:30` local, in the zone stored on the fact | AC5 |
| `weekOf(night)` | ISO week, Monday–Sunday, by night date | Assumption "Week" |
| `recordDeadline(night)` | 23:59 local of the Monday after the Sunday of `weekOf(night)` (the week closes); `recordOpen(night)` = `hasStarted` and `now ≤ recordDeadline` | DARUMA-01 AC8, AC11 (D13) |

DST: Brazil has none today; `ZonedDateTime` handles a gap or overlap without code of ours. Every function is unit-tested with a fixed `Clock`.

Windows added after the draft (D13, D14): `fiz`/`falhei` for night N are accepted from 20:00 of N until its week closes (23:59 of the Monday after that week's Sunday), corrections too; a `folga` is accepted for night N any time before 23:30 of N (future nights included) and can be removed until then.

### Score engine (`daruma.score.model`, pure)

- **Purpose**: DARUMA-03: everything derived from facts, recomputed on every read.
- **Interfaces**:
  - `Score ScoreEngine.score(ScoreInput input, Rules rules)`; `ScoreInput(List<NightFact> facts, List<PauseRange> pauses, LocalDate currentNight, LocalDate gameToday, ZonedDateTime now, int levelFloor)` (`now` decides which weeks are closed, D13).
  - `Rules` record: `version`, `xpPerFiz=10`, `returnBonus=10`, `returnWindowNights=2`, `weeklyBonus=30`, `weeklyGoal=5`, `closeDaysAfterWeek=1` (the week closes at 23:59 of the following Monday), `hpPerFailure=15`, `hpWindowNights=7`, `levelCostStep=50`. `Rules.CURRENT` is the one in force (D4: global, not player-editable).
- **Algorithm** (one pass over nights in date order, so late recording scores identically, AC8):
  1. Effective fact per night = newest `recorded_at`, tiebreak id (AC4). Paused nights are `pausa` regardless of facts.
  2. XP: +10 per effective `fiz`; return bonus on the first `fiz` within 2 nights after a `falhei`, at most one per week (by the `fiz` night); weekly bonus: +30 once when `fiz` reaches the scaled goal (D12: the only weekly bonus, no minimum); none when the scaled goal is 0 (fully paused week) or when the week closed with any unpaused night `sem registro` (D13). While the week is open the bonus counts provisionally and disappears if the week closes with a night unrecorded. A correction that drops a week under its goal simply stops producing the bonus (AC5, AC6).
  3. Scaled goal: `round(5 × unpaused nights / 7)`, half up (`Math.round`) (D6: one goal, no minimum).
  4. HP = 100 − 15 × `falhei` among the 7 nights ending at `currentNight`, floor 0. HP decides nothing else in v0 (no modo fôlego, D12).
  5. Level from XP: reaching level L costs `25·L·(L−1)` total (50 × n per step). Displayed level = `max(computed, levelFloor)` (AC3); when the floor wins, progress toward the next level shows 0.
  6. Open nights: every unpaused night `sem registro` that has started and whose week is still open, with its `recordDeadline` (D13, DARUMA-01 AC12, DARUMA-02 AC5b).
- **Versioning**: `ScoreEngineGoldenTest` holds fixed fact sets with expected scores keyed by `Rules.CURRENT.version`; a rule change without a version bump fails it, a bump forces new expectations. Every score response carries `rulesVersion` (AC7). Facts store the version in force when recorded, for export and audit; scoring always uses the current one (AC2).
- **Cost**: 3,650 facts load in one indexed query and score in one linear pass, far under the 200 ms budget (AC8); `ScorePerformanceIT` seeds 3,650 facts and asserts the endpoint's p95 over 50 calls on the CI runner as a regression guard (the production number is a UAT check).

### Pause (`daruma.pause`)

`PauseService.plan(player, first, last, now)`: first night ≥ tomorrow by `gameToday` ("Pausa precisa começar a partir de amanhã."), `last ≥ first`, no overlap with another pause (422, "Já existe uma pausa nesses dias."). `cancel`: not started → delete row; started → `last_night = currentNight` (AC5).

### Account (`daruma.account`)

`GET /api/daruma/export` → JSON of every fact (with `rulesVersion`, `timeZone`, `schemaVersion`) and pause. `DELETE /api/daruma/data` with body `{confirmation: "APAGAR"}` → `DELETE FROM daruma.players WHERE ...` cascades all rows; the account and findraco data are untouched by construction (other schema, other role). Both live on the PWA "Conta" screen, not as MCP tools.

### Daruma PWA (`daruma-web/`)

- **Location**: new workspace package `daruma-web/` at the repository root, beside `frontend/` (`pnpm-workspace.yaml` adds it). Not inside `frontend/`: different product, different build, different deploy container.
- **Shares**: the pnpm lockfile, Node and pnpm versions, the same majors of React, Vite, Tailwind, TanStack Query, react-hook-form/zod, vite-plugin-pwa. **Does not share**: components, tokens, copy, icons (D2), or the eslint config file (it starts as a trimmed copy with the code-style rules of `component-creation`).
- **Structure** (feature-structure ladder): `src/app/` (providers, router: `/entrar`, `/`), `src/api/` (`darumaApi.ts` client with the renew-on-401 logic, service hooks, MSW handlers), `src/features/auth/LoginPage`, `src/features/character/` (`CharacterPage` container, `CharacterView`, `WeekNights`, `RecordButtons`), `src/copy/pt-BR.ts` (every user-facing string, keyed; pt-BR only and no Storybook in v0, D15).
- **Rules stay on the server**: the screen renders `CharacterResponse` fields only (week states, `N/5`, default night and its fact, open unrecorded nights and their deadline); no counting in the browser (rule 6 of the skill).
- **Offline**: the worker caches the shell only; a failed record shows "Sem conexão — nada foi registrado." and keeps the buttons enabled; the retry reuses the same idempotency key.

---

## Data Models

```sql
-- db/daruma/V1__create_daruma_schema.sql (runs as role daruma, schema daruma)
CREATE TABLE players (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_players PRIMARY KEY,
  issuer varchar(200) NOT NULL,
  subject varchar(200) NOT NULL,
  time_zone varchar(64) NOT NULL DEFAULT 'America/Sao_Paulo',
  max_level integer NOT NULL DEFAULT 1 CONSTRAINT ck_players_max_level CHECK (max_level >= 1),
  created_at timestamptz NOT NULL,
  CONSTRAINT uk_players_issuer_subject UNIQUE (issuer, subject)
);
CREATE TABLE night_facts (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_night_facts PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_night_facts_player_id REFERENCES players (id) ON DELETE CASCADE,
  habit varchar(32) NOT NULL CONSTRAINT ck_night_facts_habit CHECK (habit = 'sleep'),
  night date NOT NULL,
  result varchar(16) NOT NULL CONSTRAINT ck_night_facts_result CHECK (result IN ('fiz','falhei','folga','removida')),
  recorded_at timestamptz NOT NULL,
  time_zone varchar(64) NOT NULL,
  schema_version smallint NOT NULL,
  rules_version integer NOT NULL,
  source varchar(8) NOT NULL CONSTRAINT ck_night_facts_source CHECK (source IN ('mcp','pwa')),
  idempotency_key varchar(64)
);
CREATE INDEX idx_night_facts_player_id_night ON night_facts (player_id, night, recorded_at);
CREATE UNIQUE INDEX uk_night_facts_player_id_idempotency_key ON night_facts (player_id, idempotency_key)
  WHERE idempotency_key IS NOT NULL;
CREATE TABLE pauses (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_pauses PRIMARY KEY,
  player_id bigint NOT NULL CONSTRAINT fk_pauses_player_id REFERENCES players (id) ON DELETE CASCADE,
  first_night date NOT NULL,
  last_night date NOT NULL,
  created_at timestamptz NOT NULL,
  CONSTRAINT ck_pauses_range CHECK (last_night >= first_night)
);
CREATE INDEX idx_pauses_player_id ON pauses (player_id);
```

- Facts are never updated: `NightFactRepository` has insert and select only (review; `NightRecordIT` asserts a correction adds a row).
- Identity is `(issuer, subject)` with no foreign key to `public.users` (AC5). Swapping issuers later is `UPDATE players SET issuer = ...`.
- A player row is created on the first write; reads of a player with no row return the empty character (level 1, 0 XP, 100 HP, seven `sem registro`), so reads never write (AD-022).
- Sensitivity: the habit catalog is code (`Habit.SLEEP(area CORPO, sensitivity NORMAL)`), not a table, in v0.
- `public.user_sessions` (findraco migration `V36__add_session_audience.sql`): `audience varchar(16) NOT NULL DEFAULT 'findraco'` with `ck_user_sessions_audience`.

Response shapes (records): `CharacterResponse(rulesVersion, level, xp, xpIntoLevel, xpForNextLevel, hp, focus{habit, area}, areas[{area, label, scored}], week{nights[7]{night, state}, done, goal}, openNights[{night, deadline}], defaultNight, defaultNightResult?)`, `RecordNightResponse(night, result, xpGained, character)`. Every MCP tool reply that carries the character also lists `openNights` and says them in its narration ("2 noites sem registro (sex 11, sáb 12) · prazo seg 14/12 23h59").

### Database roles (one-time ops script `backend/scripts/daruma-roles.sql`, run as a superuser)

```sql
CREATE ROLE daruma LOGIN PASSWORD :'daruma_password';
CREATE SCHEMA daruma AUTHORIZATION daruma;
REVOKE ALL ON SCHEMA public FROM PUBLIC;            -- the default PUBLIC USAGE would otherwise reach daruma
GRANT USAGE, CREATE ON SCHEMA public TO <findraco role>;
```

The test container runs the same statements from an init script, so `DarumaIsolationIT` checks the real grants: `SELECT` on `public.users` as `daruma` fails with `42501`, and `has_schema_privilege('daruma','public','USAGE')` is false.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| --- | --- | --- |
| Rule refusals (night not started, folga late, second folga, paused night, pause starts today, overlapping pause) | `DarumaExceptions.*` → 422 `urn:daruma:problem:<slug>` via `DarumaProblemAdvice` (`@RestControllerAdvice(basePackages = "com.lcs.daruma")`, highest precedence, so findraco's global advice never formats a Daruma error); in MCP the runner returns the spec's Portuguese message as an error result | PWA maps slug → copy; Claude reads the fixed message |
| No/invalid/foreign token on `/api/daruma` or `/daruma/mcp` | 401 (MCP: with `resource_metadata`) | PWA renews or goes to `/entrar`; Claude starts the OAuth flow |
| Token lacks scope | 403 `insufficient_scope` | Claude may step up; nothing stored |
| Idempotent retry | 200 with the stored fact | Same answer, no duplicate |
| API unreachable from PWA | No response → "Sem conexão — nada foi registrado." | Buttons stay enabled |
| Daruma DB down at startup | `DarumaMigrations` fails → the app does not start (findraco too) | See risk R1 |

---

## Testing Strategy (mapped to the spec)

| Criterion | Test (row of the closed table) |
| --- | --- |
| DARUMA-01 AC1–AC8, AC11 | `NightClockTest` (unit: AC2, AC3, AC5 windows, week-close deadline, 04:00 edge), `NightRecordIT` (IT over MCP `registrar_noite` and REST: stored columns, AC4 supersede keeps both, AC6 folga per week, AC7 `sem registro`, AC8 late = on time, idempotency edge case) |
| DARUMA-01 AC9, AC12 | `DarumaMcpToolsIT`: structured fields + template narration, open unrecorded nights and their deadline |
| DARUMA-01 AC10 | `DarumaToolScopeIT`: token without `daruma.write` → 403 + `insufficient_scope`, row count unchanged |
| DARUMA-02 AC1–AC5b | `CharacterIT` (response fields, weekly bonus, Finanças `scored=false`, `openNights`, empty player); PWA: `CharacterPage` flow test with MSW (record, already-registered, change, open nights with deadline) |
| DARUMA-02 AC6, AC7 | PWA flow tests: network error copy and enabled buttons; anonymous → `/entrar`, no data request |
| DARUMA-02 AC8 | UAT on the phone (visual identity) |
| DARUMA-03 AC1–AC7 | `ScoreEngineTest` (unit, one per rule and edge), `ScoreEngineGoldenTest` (version bump, AC2/AC3) |
| DARUMA-03 AC8 | `ScorePerformanceIT` (regression guard) + UAT measurement on production |
| DARUMA-04 AC1, AC2 | `ResourceAudienceIT`: Daruma and findraco tokens obtained through `OAuthClientFlow`; each refused (401) on the other's MCP and REST routes, both ways; findraco HMAC token on Daruma → 401; Daruma session token on findraco `/api` → 401 |
| DARUMA-04 AC3 | `DarumaProtectedResourceMetadataIT` |
| DARUMA-04 AC4 | `DarumaSessionIT` (login, refresh, logout, audience isolation of rows and cookies, cookie attributes) |
| DARUMA-04 AC5, AC6 | `DarumaIsolationIT` (no FK to `public`, role grants, own `flyway_schema_history` in `daruma`), `DarumaMigrationsIT` (naming conventions on schema `daruma`) |
| DARUMA-04 AC7 | `ArchitectureTest` new rules, each planted once |
| DARUMA-04 AC8 | `LogHygieneIT` gains a Daruma record: no result or narration in logs |
| DARUMA-04 AC9 | Existing `AuthenticationIT`, `SessionIT`, MCP ITs, `OAuthClientFlow` tests stay green unchanged (regression gate) |
| DARUMA-05 | `PauseIT` (AC1, AC2, AC5) + `ScoreEngineTest` (AC3, AC4 scaling) |
| DARUMA-06 | `DarumaAccountIT` (export shape; delete leaves `public` row counts unchanged) |

Tooling knock-ons, fixed in the same slices: `PlanAuthorizationMatrixIT` lists Daruma and account-session endpoints in `NOT_ROLE_SCOPED`; `OpenApiSnapshotIT` excludes `/api/daruma/**` and `/api/account/**` from findraco's document (Daruma gets its own grouped document and snapshot `backend/daruma-openapi.json`); `BoundedInputsIT` gets Daruma request cases.

---

## Infrastructure: nginx, compose, CI, deploy

- **`daruma-web/nginx.conf`**: serves the PWA; proxies `/api/daruma/` and `/api/account/` unchanged; `/mcp` → `/daruma/mcp` (streaming settings copied from findraco); `= /.well-known/oauth-protected-resource` and `= /.well-known/oauth-protected-resource/mcp` → `/daruma/.well-known/oauth-protected-resource`. It proxies nothing else (no `/oauth2`: the issuer stays on findraco's host).
- **`frontend/nginx.conf`**: `location /api/daruma/ { return 404; }` and the same for `/api/account/`, so findraco's host never fronts Daruma.
- **`docker-compose.yml`**: new `daruma-web` service, port `${DARUMA_WEB_PORT:-5001}:80`, same `host.docker.internal` pattern. API gets `DARUMA_ORIGIN`, `DARUMA_DATASOURCE_USERNAME`, `DARUMA_DATASOURCE_PASSWORD` with `:?` guards like the OAuth variables.
- **CI (`ci.yml`)**: `changes` gains `daruma` (`daruma-web/*`; the catch-all marks all three); new `daruma-web` job (install, lint, build, test); `deploy` needs it with the same `success|skipped` rule. Backend job unchanged (Daruma's backend is in `backend/`).
- **VPS (manual, DEPLOY.md section)**: run `daruma-roles.sql`; set the three variables; route `daruma.lcsmrt.com` in the TLS terminator to port 5001; DNS record. Depends on the VPS migration (2026-12-05/06) and its backup.
- **Release**: `daruma-web/package.json` versions independently (`0.1.0-beta.N`), shown in the app, bumped per release like findraco.

---

## Risks & Concerns

| Concern | Location | Impact | Mitigation |
| --- | --- | --- | --- |
| R1. One deploy, shared fate: a Daruma startup failure (migration, DB role) stops findraco | `DarumaMigrations` | findraco down | Accepted by D1; the Daruma migration runs in `MigrationsIT`-style CI; the split trigger in D1 covers repeated breakage |
| R2. A second MCP server in one Spring AI app is undocumented | `daruma.mcp.config` | Daruma tools land on findraco's server, or auto-config backs off and breaks `/mcp` | Spike T0 before anything else; findraco MCP ITs are the guard; no `@McpTool` in Daruma (ArchUnit rule) |
| R3. A non-default `TransactionManager` might still make JPA's auto-configured one back off | `daruma.shared.config` | findraco writes lose their transaction manager | Spike T0 asserts the context has the JPA `transactionManager` bean and findraco ITs pass |
| R4. A plain `@Transactional` in Daruma would bind to findraco's JPA manager, so a Daruma write runs without a transaction on its own connection | any Daruma service | Partial writes | `@DarumaTransactional` only, ArchUnit rule |
| R5. Global findraco advice and springdoc customizers also see Daruma controllers | `shared.error`, `shared.openapi` | `urn:findraco` errors from Daruma, snapshot drift | Scoped Daruma advice with precedence; findraco snapshot excludes Daruma paths; verify group behaviour in T0 |
| R6. Clients that omit `scope` get a token with no scopes from Spring | AS | Daruma 403, then step-up | Daruma 401 challenge carries `scope`; MCP spec makes clients use it |
| R7. The production findraco DB user may be a superuser | VPS | findraco could read `daruma` (spec requires only the Daruma side) | Check `rolsuper` during the role script; if true, note it; the pending DB password rotation is the moment to fix |
| R8. Body-reading scope filter on MCP | `DarumaToolScopeFilter` | A wrapper bug breaks every Daruma tool call | Size bound, single wrapper class, covered by `DarumaToolScopeIT` and every Daruma MCP IT |
| R9. Consent page bullets are hardcoded to findraco | `OAuthConsentView.tsx` | Daruma consent describes finance access | Choose bullets by scope; story + flow test case |

---

## Tech Decisions (only non-obvious ones)

| Decision | Choice | Rationale |
| --- | --- | --- |
| Second product's package | `com.lcs.daruma` root, same layer conventions | Separate product, clean ArchUnit rule, package move on split |
| Daruma persistence | `JdbcClient` on a non-default DataSource | No second persistence unit; findraco auto-config untouched |
| PWA login | Session in `auth` with an audience; RS256 token for Daruma | Login screen on Daruma's host (spec AC4) with no redirect to findraco; tokens already standard for a later issuer swap |
| Resource of a token | From the grant's original request, not the token request | Refresh keeps the audience; findraco unaffected |
| MCP scope enforcement | HTTP-level filter per tool | Spec wants 403; MCP spec's step-up shape |
| Recompute on read, one stored derivative | `players.max_level` updated on writes | Level never falls (AC3) without breaking "reads never write" |

Project-level decisions to append to `STATE.md` when the design is approved: **AD-031** second product as `com.lcs.daruma` with zero cross-imports and its own schema, role and migrations; **AD-032** the authorization server issues per-resource tokens (resource registry, audience from the grant) and first-party sessions carry an audience.

---

## Sources

- Spring Boot 4.2.0, "Data Access" how-to, *Configure Two DataSources* and *Using Multiple EntityManagerFactories* (`defaultCandidate=false`): https://docs.spring.io/spring-boot/how-to/data-access.html
- MCP specification 2025-11-25, Authorization (PRM discovery order, scope selection, RFC 8707 `resource` in authorization and token requests, 403 `insufficient_scope`, audience validation): https://modelcontextprotocol.io/specification/2025-11-25/basic/authorization
- Spring AI 2.1.0, MCP Server Boot Starter (annotation scanner, one auto-configured server, `McpServerCustomizer`): https://docs.spring.io/spring-ai/reference/api/mcp/mcp-server-boot-starter-docs.html
- Spring AI issue on a custom `RouterFunction` clashing with `webMvcStreamableServerRouterFunction`: https://github.com/spring-projects/spring-ai/issues/4643 ; MCP Java SDK discussion of several servers on distinct paths: https://github.com/modelcontextprotocol/java-sdk/issues/621
- Unverified, settled by spike T0: second programmatic MCP server; `defaultCandidate=false` for `TransactionManager`; `OAuth2AuthorizationRequest` attribute readable in the token customizer on refresh; springdoc default document with grouped APIs.

---

## Decisions taken after the first draft (2026-12-03)

All six open questions are closed; the spec and `context.md` carry them.

- Q1 (fôlego on a closed week): moot. Modo fôlego, the wager and the 3-night bonus are removed (D12); relief = the folga; the only weekly bonus is +30 at 5 nights.
- D6 (2026-12-03): one goal, 5 nights a week; the minimum of 3 is gone from rules, responses and screen. A paused week's goal is `round(5 × unpaused / 7)`.
- Q2 (fully paused week): no weekly bonus when the scaled goal is 0.
- Q3 (record on a paused night): rejected with "Essa noite está em pausa."
- Q4 (folga ahead): a folga can be planned for a future night and removed until 23:30 of that night (D14).
- Q5 (export/delete): "Conta" screen in the PWA; delete requires typing APAGAR; no MCP tools.
- Q6 (front standards): pt-BR only, no Storybook in v0 (D15).
- D13 (revised 2026-12-03): a night can be recorded or corrected until its week closes, 23:59 of the Monday after that week's Sunday. While nights are open and unrecorded, the screen and every Claude reply list them with the deadline (`openNights`). A week that closes with a night `sem registro` earns no weekly bonus.
- Folga removal (D14, DARUMA-01 AC5b): MCP tool `remover_folga` records a superseding fact `removida` while the folga's 23:30 has not passed; the engine reads `removida` as no fact. Facts stay insert-only. The `night_facts` result check allows `removida`.
- Folga removal on a night without a folga (2026-12-04): the PWA offers no way to try it (there is no remove button at all; removal is MCP only). The backend refuses with its own message, "Essa noite não tem folga marcada." (`no-folga-to-remove`), distinct from the 23:30 deadline message.
- Pause length (2026-12-04): no maximum in v0; revisit later.

---

## Spike T0 results (2026-12-03)

Throwaway ITs on the scratch branch `spike/daruma-t0` (`SpikeT0IT`, five tests; never merged), with the four wirings in place and findraco's whole suite green (`./mvnw -B verify`, including `McpSecurityIT`, `McpCaptureToolsIT`, `OpenApiSnapshotIT`, `OpenApiConventionsIT` and `ArchitectureTest`). Boot 4.2, Spring AI 2.1 (MCP Java SDK), springdoc 3.2.1.

**1. Second programmatic MCP server: works, no fallback.** Built with `McpServer.sync(transport).serverInfo(..).capabilities(ServerCapabilities.builder().tools(false).build()).jsonMapper(json).tools(SyncToolSpecification..).build()` over `WebMvcStreamableServerTransportProvider.builder().jsonMapper(new JacksonMcpJsonMapper(JsonMapper.builder().build())).mcpEndpoint("/daruma/mcp").build()`. The only bean it adds is the router function (`transport.getRouterFunction()`, bean name `darumaMcpRouterFunction`). Neither the transport nor the `McpSyncServer` is a bean: a holder class of ours (`AutoCloseable`, calls `server.closeGracefully()`) keeps them, so no Spring AI auto-configuration condition sees one and findraco's `/mcp` server stays. Evidence: `secondMcpServerKeepsItsToolsApartFromFindracos` (findraco's `tools/list` has no Daruma tool, Daruma's lists only its own, a findraco tool called on Daruma is "unknown tool", the Daruma call returns its text). Caveat for T10: the spike chain was `@Order(3)` with `permitAll`; findraco's catch-all is `LOWEST_PRECEDENCE`, so the Daruma chain only needs an order below 3's neighbours (any order before the catch-all), and the real chain carries the decoder and scope rules.

**2. Non-default `DataSourceTransactionManager`: works.** `@Bean(defaultCandidate = false) @Qualifier("daruma")` on the `HikariDataSource`, the `DataSourceTransactionManager` and the `JdbcClient` leaves everything auto-configured in place: `getBean("transactionManager")` is a `JpaTransactionManager`, `getBean(PlatformTransactionManager.class)` resolves to it, the bean names of that type are exactly `transactionManager` and `darumaTransactionManager`, and the default `DataSource` and `JdbcClient` are not the Daruma ones. A plain `@Transactional` runs in a JPA transaction (the `EntityManagerFactory` resource is bound); `@Transactional(transactionManager = "darumaTransactionManager")` rolls an insert back on failure and commits otherwise, through a pool whose own user (`current_user` is the Daruma role) Boot left alone. Evidence: `jpaTransactionManagerSurvivesBesideTheDarumaOne`, `plainTransactionalBindsToJpaAndDarumaTransactionalRollsBack`. Note for T1: build the pool with `HikariDataSource` setters (it connects on first use, after the role exists); the JDBC URL may come from Boot's `JdbcConnectionDetails`.

**3. Access-token customizer reads the stored authorization request: works.** `context.getAuthorization().getAttribute(OAuth2AuthorizationRequest.class.getName())` is non-null on the `authorization_code` grant and on the `refresh_token` grant (the refresh goes through `PublicClientRefreshAuthenticationProvider`, no client secret), and `getAdditionalParameters().get("resource")` is the resource of the first request. It holds on a second refresh and on a refresh whose request names no `resource`. Evidence: `customizerReadsTheStoredRequestOnCodeAndRefresh`. No change to the design.

**4. springdoc: works with caveats, and the mechanism differs from the task text.** A `GroupedOpenApi` `daruma` (`pathsToMatch("/api/daruma/**", "/api/account/**")`) yields a document with only those paths and their schemas at `/v3/api-docs/daruma`. Two findings change how findraco's document excludes them:
- `springdoc.paths-to-exclude` is global: `AbstractOpenApiResource.isPathToMatch` reads the global lists first and a group's own lists only when the global ones are empty, so the property also empties the Daruma group. Do not use it. (A `GroupedOpenApi` for findraco does not work either: findraco's `@Component OpenApiCustomizer` beans apply to the default document only, not to groups, so a findraco group loses `required`, nullable types and problem responses and no longer equals `openapi.json`.)
- What works: two default-document-only beans, a plain `OperationCustomizer` that returns `null` for a handler whose mapping path starts with `/api/daruma/` or `/api/account/` (the operation and the schemas only it uses are dropped), and a plain `OpenApiCustomizer` that removes the empty path items it leaves. Plain `OperationCustomizer` and `OpenApiCustomizer` beans do not run for groups, so the Daruma group is untouched. `/v3/api-docs` is then byte-for-byte what `OpenApiSnapshotIT` reads today (no Daruma path, no Daruma schema) and `/v3/api-docs/daruma` has only Daruma's paths. Evidence: `defaultDocumentIsUnchangedAndDarumaGroupHoldsOnlyItsPaths`.
- Consequences for T10: the Daruma document gets none of findraco's customizers (no findraco `ProblemDetail` responses, no `required`-unless-nullable), and its `info` is the shared `OpenAPI` bean's (title "findraco API"), so the group sets its own title and `bearerAuth`, adds Daruma's own problem and required-field customizers, and `backend/daruma-openapi.json` gets its own snapshot IT. Keep the exclusion beans in `shared.openapi`, matching on the handler's mapping path so `AccountSessionController` (in `auth`) is covered.

**Effect on tasks:** T1 and T5 unchanged, T6 unchanged, T10 unchanged except for point 4's mechanism (the exclusion beans above in place of "findraco's document excludes ..." by property). No fallback is needed, so B2 starts as planned.

