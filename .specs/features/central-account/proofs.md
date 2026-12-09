# central-account proofs

**HEAD**: a6c382be
**Tree**: clean
**Shell**: /bin/sh
**Result**: 44 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd e2e && pnpm exec playwright test -g "no session redirects to the account"` | pass |
| C2 | `cd e2e && pnpm exec playwright test -g "sign-in returns to the starting page"` | pass |
| C3 | `cd e2e && pnpm exec playwright test -g "second app signs in silently"` | pass |
| C4 | `cd account/api && ./mvnw -B -q verify -Dit.test='SignInIT#wrongPasswordAndUnknownEmailAnswerTheSameProblem' -D` | pass (report) |
| C5 | `cd account/api && ./mvnw -B -q verify -Dit.test='AuthorizationIT#unregisteredRedirectUriIsRefusedWithoutRedire` | pass (report) |
| C6 | `cd libs/bff-session && ./mvnw -B -q test -Dtest='ReturnPathTest#onlyRelativePathsAreAccepted'` | pass (report) |
| C7 | `cd findraco/api && ./mvnw -B -q verify -Dit.test='OpenApiSnapshotIT#contractHasNoCredentialRoutes' -Dsurefire.` | pass |
| C8 | `cd daruma/api && ./mvnw -B -q verify -Dit.test='DarumaOpenApiSnapshotIT#contractHasNoCredentialRoutes' -Dsuref` | pass (report) |
| C9 | `cd e2e && pnpm exec playwright test -g "three apps answer on their own hosts"` | pass |
| C10 | `cd e2e && pnpm exec playwright test -g "daruma serves with findraco stopped"` | pass |
| C11 | `cd e2e && pnpm exec playwright test -g "account signs in to daruma with findraco stopped"` | pass |
| C12 | `cd libs/bff-session && ./mvnw -B -q verify -Dit.test='BffStartupIT#startsWithTheProviderDown' -Dsurefire.skip=` | pass (report) |
| C13 | `bash .github/scripts/test-changes.sh` | pass |
| C14 | `cd daruma/api && ./mvnw -B -q test -Dtest='ArchitectureTest#importsNothingFromOtherApps'` | pass (report) |
| C15 | `cd account/api && ./mvnw -B -q verify -Dit.test='SignUpIT#registersWithTodaysRulesAndSignsIn' -Dsurefire.skip=` | pass (report) |
| C16 | `cd account/api && ./mvnw -B -q verify -Dit.test='PasswordResetIT#resetMailLinksToTheAccount' -Dsurefire.skip=t` | pass (report) |
| C17 | `cd account/api && ./mvnw -B -q verify -Dit.test='PasswordChangeIT#keepsThisSessionAndEndsEverythingElse' -Dsur` | pass (report) |
| C18 | `cd e2e && pnpm exec playwright test -g "password change signs the apps out"` | pass |
| C19 | `cd e2e && pnpm exec playwright test -g "account sign-out ends both apps"` | pass |
| C20 | `cd e2e && pnpm exec playwright test -g "app sign-out signs out of everything"` | pass |
| C21 | `cd libs/bff-session && ./mvnw -B -q verify -Dit.test='BackChannelLogoutIT#logoutTokenEndsTheSessionWithThatSid` | pass (report) |
| C22 | `run findraco-web / ✓ AccountMenu > change password links to the account` | pass |
| C23 | `run daruma-web / ✓ AccountPage > change password links to the account` | pass |
| C24 | `cd daruma/api && ./mvnw -B -q verify -Dit.test='DarumaMcpServerIT#resourceMetadataNamesTheAccount' -Dsurefire.` | pass (report) |
| C25 | `cd account/api && ./mvnw -B -q verify -Dit.test='CimdClientIT#onlyAllowlistedMetadataDocumentsRegister' -Dsure` | pass (report) |
| C26 | `cd daruma/api && ./mvnw -B -q verify -Dit.test='DarumaMcpServerIT#tokenForAnotherAudienceIsRejected' -Dsurefir` | pass (report) |
| C27 | `cd daruma/api && ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#accountTokenReachesToolsWithTodaysScopes' -D` | pass (report) |
| C28 | `cd deploy/cutover && ./test.sh users` | pass |
| C29 | `cd deploy/cutover && ./test.sh daruma` | pass |
| C30 | `cd findraco/api && ./mvnw -B -q verify -Dit.test='LocalUserProvisioningIT#existingUserKeepsTheirPlans' -Dsuref` | pass |
| C31 | `cd deploy/cutover && ./test.sh sessions` | pass |
| C32 | `run account-web / ✓ ChangePasswordPage > warns that claude disconnects before confirming` | pass |
| C33 | `run account-web / ✓ SignInPage > names the calling app` | pass |
| C34 | `run account-web / ✓ ResetPasswordPage > ends with return to the app` | pass |
| C35 | `cd e2e && pnpm exec playwright test -g "account down keeps sessions and explains sign-in"` | pass |
| C36 | `cd libs/bff-session && ./mvnw -B -q verify -Dit.test='TokenRefreshIT#concurrentRequestsRefreshOnce' -Dsurefire` | pass (report) |
| C37 | `cd account/api && ./mvnw -B -q verify -Dit.test='AuthorizationIT#refreshTokenOfAnotherClientIsRefused' -Dsuref` | pass (report) |
| C38 | `cd account/api && ./mvnw -B -q verify -Dit.test='SignInIT#overTheRateLimitAnswers429' -Dsurefire.skip=true` | pass (report) |
| C39 | `run daruma-web / ✓ pwaConfig > auth paths bypass the service worker` | pass |
| C40 | `cd e2e && pnpm exec playwright test -g "cancelled sign-in opens no session"` | pass |
| C41 | `cd findraco/api && ./mvnw -B -q test -Dtest='ArchitectureTest#importsNothingFromOtherApps'` | pass (report) |
| C42 | `cd findraco/api && ./mvnw -B -q verify -Dit.test='McpSecurityIT#protectedResourceMetadata' -Dsurefire.skip=tru` | pass (report) |
| C43 | `cd findraco/api && ./mvnw -B -q verify -Dit.test='McpSecurityIT#tokenForDarumasAudienceIsRejected' -Dsurefire.` | pass (report) |
| Build | `./scripts/build-gate.sh` | pass |

## Output

`Run findraco-web` - exit 0

```
       please check the style of container, or the props width(100%) and height(100%),
       or add a minWidth(0) or minHeight(undefined) or use aspect(undefined) to control the
       height and width.

stderr | src/features/overview/OverviewPage.test.tsx > OverviewPage > previous then next arrow returns to this month as a preset
The width(0) and height(0) of chart should be greater than 0,
       please check the style of container, or the props width(100%) and height(100%),
       or add a minWidth(0) or minHeight(undefined) or use aspect(undefined) to control the
       height and width.

stderr | src/features/overview/OverviewPage.test.tsx > OverviewPage > previous then next arrow returns to this month as a preset
The width(0) and height(0) of chart should be greater than 0,
       please check the style of container, or the props width(100%) and height(100%),
       or add a minWidth(0) or minHeight(undefined) or use aspect(undefined) to control the
       height and width.
```

`Run daruma-web` - exit 0

```
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows the detail of a Daruma clash, such as a taken machine name (TRR-02 AC 8) 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > keeps the generic line for a 409 without a Daruma detail 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > falls back to a generic line for any other answer 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows nothing when the session expired, because the sign-in screen took over 0ms
 ✓ |unit| src/features/week/utils/saudeLine.test.ts > saudeLine > writes no change, already at max and the signed change with the value 1ms
 ✓ |unit| src/features/week/utils/saudeLine.test.ts > saudeLine > writes nothing when the week has no Saúde change 0ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > picks the sprite of the animal and mood 1ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > points at a sprite file that ships with the app 0ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms
 ✓ |unit| src/components/chart/trimSeries.test.ts > trimSeries > drops the periods without a value 1ms

 Test Files  63 passed (63)
      Tests  256 passed (256)
   Start at  09:37:31
   Duration  13.38s (transform 1.07s, setup 7.54s, collect 5.68s, tests 14.83s, environment 27.66s, prepare 3.16s)
```

`Run account-web` - exit 0

```

 Test Files  18 passed (18)
      Tests  58 passed (58)
   Start at  09:37:45
   Duration  4.17s (transform 393ms, setup 3.38s, collect 2.43s, tests 3.13s, environment 7.77s, prepare 861ms)

No story files found for the specified pattern: src/**/*.mdx
stderr | src/features/signIn/SignInPage.test.tsx > SignInPage > names the calling app
Not implemented: navigation to another Document

stderr | src/features/signUp/SignUpPage.test.tsx > SignUpPage > names the calling app and returns to it once the account exists
Not implemented: navigation to another Document

stderr | src/hooks/useLeaveTo.test.ts > useLeaveTo > stays until told where to go, then names the destination
Not implemented: navigation to another Document
```

`cd findraco/api && ./mvnw -B -q verify '-Dit.test=OpenApiSnapshotIT#contractHasNoCredentialRoutes,LocalUserPro` - exit 0

```
2026-12-09T09:38:12.563-03:00  INFO 1858261 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-09T09:38:12.563-03:00  INFO 1858261 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-09T09:38:12.564-03:00  INFO 1858261 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-09T09:38:12.598-03:00  INFO 1858261 --- [           main] [] c.l.f.user.LocalUserProvisioningIT       : Started LocalUserProvisioningIT in 10.134 seconds (process running for 11.487)
2026-12-09T09:38:13.126-03:00  INFO 1858261 --- [           main] [2115ecb1-2584-4fba-b5f9-9fa67d708677] c.l.f.shared.web.RequestLogFilter        : GET - 302 103ms userId=- planId=-
2026-12-09T09:38:13.304-03:00  INFO 1858261 --- [           main] [95a42f06-6cee-4336-bb56-7beb1d425a55] c.l.f.shared.web.RequestLogFilter        : GET - 302 134ms userId=- planId=-
2026-12-09T09:38:13.440-03:00  INFO 1858261 --- [           main] [4ba286c5-a108-45c0-915d-7a8dcee47e73] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan 200 129ms userId=1 planId=-
2026-12-09T09:38:14.046-03:00  INFO 1858261 --- [           main] [af132c13-b19c-45d4-8fbe-fdaee8293133] o.springdoc.api.AbstractOpenApiResource  : Init duration for springdoc-openapi is: 527 ms
2026-12-09T09:38:14.091-03:00  INFO 1858261 --- [           main] [af132c13-b19c-45d4-8fbe-fdaee8293133] c.l.f.shared.web.RequestLogFilter        : GET /v3/api-docs 200 583ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd e2e && pnpm exec playwright test -g "no session redirects to the account"` - exit 0

```
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd e2e && pnpm exec playwright test -g "sign-in returns to the starting page"` - exit 0

```
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd e2e && pnpm exec playwright test -g "second app signs in silently"` - exit 0

```
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd e2e && pnpm exec playwright test -g "three apps answer on their own hosts"` - exit 0

```
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-findraco-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd e2e && pnpm exec playwright test -g "daruma serves with findraco stopped"` - exit 0

```
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd e2e && pnpm exec playwright test -g "account signs in to daruma with findraco stopped"` - exit 0

```
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`bash .github/scripts/test-changes.sh` - exit 0

```
ok   only daruma/ selects only daruma
ok   only findraco/ selects only findraco
ok   a daruma api file selects no web
ok   libs/ selects every Java app and no web
ok   the root pom selects every Java app and no web
ok   the lockfile selects every web and no API
ok   a deploy file selects its own app only
ok   docs select nothing
ok   an unknown root file selects everything
ok   only account/ selects only account
ok   account's deploy file selects only account
ok   a mixed diff selects the union
ok   --all selects everything
```

`cd e2e && pnpm exec playwright test -g "password change signs the apps out"` - exit 0

```
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd e2e && pnpm exec playwright test -g "account sign-out ends both apps"` - exit 0

```
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd e2e && pnpm exec playwright test -g "app sign-out signs out of everything"` - exit 0

```
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd deploy/cutover && ./test.sh users` - exit 0

```
ok   refuses while findraco-api runs
ok   nothing copied when refused
ok   same users
ok   names kept
ok   the next sign-up gets a fresh id
ok   a second run is refused
cutover users: passed
```

`cd deploy/cutover && ./test.sh daruma` - exit 0

```
ok   rows of reading_facts
ok   rows of record_removals
ok   rows of routine_items
ok   rows of routines
ok   rows of sleep_facts
ok   rows of vo2max_facts
ok   rows of workout_sessions
ok   rows of workout_sets
ok   players seeded
ok   nights seeded
ok   players name the account
ok   subjects kept
ok   Flyway history kept
ok   role daruma owns its tables
cutover daruma: passed
```

`cd deploy/cutover && ./test.sh sessions` - exit 0

```
ok   no account session
ok   no connector grant at the account
ok   no consent at the account
ok   no session reaches Daruma's database
ok   old sessions stay in findraco untouched
ok   old grant stays in findraco untouched
ok   findraco's users untouched
ok   findraco's daruma schema untouched
cutover sessions: passed
```

`cd e2e && pnpm exec playwright test -g "account down keeps sessions and explains sign-in"` - exit 0

```
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```

`cd e2e && pnpm exec playwright test -g "cancelled sign-in opens no session"` - exit 0

```
 Container e2e-account-api-1 Stopped 
 Container e2e-account-api-1 Removing 
 Container e2e-account-api-1 Removed 
 Container e2e-daruma-api-1 Stopped 
 Container e2e-daruma-api-1 Removing 
 Container e2e-daruma-api-1 Removed 
 Container e2e-findraco-api-1 Stopped 
 Container e2e-findraco-api-1 Removing 
 Container e2e-findraco-api-1 Removed 
 Container e2e-postgres-1 Stopping 
 Container e2e-postgres-1 Stopped 
 Container e2e-postgres-1 Removing 
 Container e2e-postgres-1 Removed 
 Network e2e_default Removing 
 Network e2e_default Removed
```
