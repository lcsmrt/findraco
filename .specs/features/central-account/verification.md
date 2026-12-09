# Central Account verification

**Verdict**: PASS
**Proofs**: `proofs.md` at a6c382be; round 1 judged at eace402d, C41-C43 at 1dcf85d2
**Verifier**: independent sub-agent (author != verifier)

No security defect found. Both low findings are closed (63d70122, 1f821e07).

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `e2e/tests/sign-in.spec.ts` `no session redirects to the account` | yes - 401 on `/session` for both apps, 302 to the account's `/oauth2/authorize` with S256 challenge, state, nonce and exact redirect URI |
| C2 | `e2e/tests/sign-in.spec.ts` `sign-in returns to the starting page` | yes - lands on `/semana`, session 200 |
| C3 | `e2e/tests/sign-in.spec.ts` `second app signs in silently` | yes - records every main-frame navigation and asserts none hit `/sign-in` |
| C4 | `SignInIT#wrongPasswordAndUnknownEmailAnswerTheSameProblem` | yes - same type and same `detail` for both, no session opened |
| C5 | `AuthorizationIT#unregisteredRedirectUriIsRefusedWithoutRedirect` | yes - foreign host, `..` traversal, suffix and the other app's URI each get 400 with no redirect |
| C6 | `ReturnPathTest#onlyRelativePathsAreAccepted` | yes - `//`, `/\`, schemes, tab/newline, over-length; my extra values stay same-origin paths |
| C7 | `OpenApiSnapshotIT#contractHasNoCredentialRoutes` (findraco) | yes |
| C8 | `DarumaOpenApiSnapshotIT#contractHasNoCredentialRoutes` | yes |
| C9 | `e2e/tests/processes.spec.ts` `three apps answer on their own hosts` | yes - six containers, each host serves only its API (404 for the other) |
| C10 | `e2e/tests/processes.spec.ts` `daruma serves with findraco stopped` | yes - web, session and `ver_semana` over MCP with `findraco-api` stopped |
| C11 | `e2e/tests/processes.spec.ts` `account signs in to daruma with findraco stopped` | yes |
| C12 | `BffStartupIT#startsWithTheProviderDown` | yes - context starts with nothing on the issuer port; sign-in answers 503 "Account unavailable" |
| C13 | `.github/scripts/test-changes.sh` | yes - also probed `deploy/cutover/`, `e2e/`, `mvnw`, `libs/**/pom.xml`: each selects the right set |
| C14 | `daruma ArchitectureTest#importsNothingFromOtherApps` | partly - proves Daruma's half only; findraco's half is a test outside the proof (finding 2) |
| C15 | `SignUpIT#registersWithTodaysRulesAndSignsIn` | yes - normalized e-mail, Argon2 hash, taken e-mail 409, short password 422, session opened |
| C16 | `PasswordResetIT#resetMailLinksToTheAccount` | yes - link on the account host, `client_id` kept only for a first-party app, unknown e-mail sends nothing |
| C17 | `PasswordChangeIT#keepsThisSessionAndEndsEverythingElse` | yes - this session kept, other session gone, every grant (this browser's app, other app, connector) `invalid_grant`, other user untouched |
| C18 | `e2e/tests/sign-out.spec.ts` `password change signs the apps out` | yes - both app sessions reach 401 within 20 s, well inside the 15-minute access token, so the back channel did it |
| C19 | `e2e/tests/sign-out.spec.ts` `account sign-out ends both apps` | yes - with `SignOutIT` holding the account session's end |
| C20 | `e2e/tests/sign-out.spec.ts` `app sign-out signs out of everything` | yes - lands on `/signed-out`, both apps 401, account asks to sign in |
| C21 | `BackChannelLogoutIT#logoutTokenEndsTheSessionWithThatSid` | yes - ends only sid-a of user 42; sid-b and user 43 with sid-a survive; the sibling test refuses a forged key and a token for another audience |
| C22 | `Navbar.test.tsx` `change password links to the account` | yes - exact href with `client_id=findraco` |
| C23 | `AccountPage.test.tsx` `change password links to the account` | yes - exact href with `client_id=daruma` |
| C24 | `DarumaMcpServerIT#resourceMetadataNamesTheAccount` | partly - Daruma only; findraco's metadata is held by `McpSecurityIT#protectedResourceMetadata`, outside the proof (finding 2) |
| C25 | `CimdClientIT#onlyAllowlistedMetadataDocumentsRegister` | yes - both DCR paths 404, no `registration_endpoint`, unlisted client 400 `invalid_client` without redirect |
| C26 | `DarumaMcpServerIT#tokenForAnotherAudienceIsRejected` | partly - Daruma rejects findraco's audience; findraco rejecting Daruma's is not in the proof (finding 2) |
| C27 | `DarumaToolScopeIT#accountTokenReachesToolsWithTodaysScopes` | yes - with its sibling tests refusing read/write without the scope |
| C28 | `deploy/cutover/test.sh users` | yes - id, e-mail and hash identical, names kept, next insert gets 10 (max 9 + 1), refused while `findraco-api` runs, second run refused |
| C29 | `deploy/cutover/test.sh daruma` | yes - same table set and per-table counts, issuer rewritten, subjects and Flyway history kept, owner `daruma` |
| C30 | `LocalUserProvisioningIT#existingUserKeepsTheirPlans` | yes |
| C31 | `deploy/cutover/test.sh sessions` | yes - at the store level; no code in the new findraco or Daruma reads `user_sessions` or the old grants (grep), so nothing old can authenticate |
| C32 | `ChangePasswordPage.test.tsx` `warns that claude disconnects before confirming` | yes - no request before the confirm |
| C33 | `SignInPage.test.tsx` `names the calling app` | yes |
| C34 | `ResetPasswordPage.test.tsx` `ends with return to the app` | yes |
| C35 | `e2e/tests/processes.spec.ts` `account down keeps sessions and explains sign-in` | yes - waits out the 10 s health cache; live session 200, a new visitor gets the app's own page |
| C36 | `TokenRefreshIT#concurrentRequestsRefreshOnce` | yes - 8 concurrent requests past expiry, all 200, exactly 1 refresh |
| C37 | `AuthorizationIT#refreshTokenOfAnotherClientIsRefused` | yes - `invalid_grant`, and the token still works for its own client |
| C38 | `SignInIT#overTheRateLimitAnswers429` | yes - 429 with `Retry-After`, from a second address too (per-e-mail bucket) |
| C39 | `pwaConfig.test.ts` `auth paths bypass the service worker` | yes - and the worker has no runtime caching that could answer the API |
| C40 | `e2e/tests/sign-in.spec.ts` `cancelled sign-in opens no session` | yes |
| C41 | findraco `ArchitectureTest#importsNothingFromOtherApps` | yes - no class of `com.lcs.findraco..`, tests included, may depend on `com.lcs.daruma..` or `com.lcs.account..` |
| C42 | `McpSecurityIT#protectedResourceMetadata` | yes - both metadata paths: `resource` is findraco's `/mcp`, `authorization_servers` is exactly the account's issuer (hamcrest `contains`), scopes exactly `findraco.mcp` |
| C43 | `McpSecurityIT#tokenForDarumasAudienceIsRejected` | yes - an account-signed token with Daruma's MCP audience and the valid `findraco.mcp` scope gets 401, so only the audience check can refuse it |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| Low - if the cutover fails a check, the copy it already committed blocks every retry. The runbook says the system is then "as before", but it does not say how to clean up | `deploy/cutover/cutover.sh:66-78` commits the user copy, then compares digests. Lines 57-60 then refuse any later run. Probe: the seed with `' Bruno@Example.com'` makes the first run fail on the digest, leaves 3 users in `account.users`, and the second run fails with "already has users". The same happens after step 4 (the `daruma` schema stays). `DEPLOY.md:250` says only "start the two APIs again" | Run the copy and the digest check in one transaction so a mismatch rolls the copy back. Or, at least, list in `DEPLOY.md` the cleanup to run before a retry (`TRUNCATE account.users`, `DROP SCHEMA daruma CASCADE` in the `daruma` database) | 63d70122 |
| Low - C14, C24 and C26 each prove only Daruma's half of a rule that also binds findraco. findraco's half is covered by tests that no proof runs | ACCT-24 (findraco imports nothing from Daruma), ACCT-17 ("both apps"), ACCT-19 (each MCP endpoint rejects the other app's audience). Covering tests exist but sit outside the proofs: findraco `ArchitectureTest#importsNothingFromOtherApps`, `McpSecurityIT#protectedResourceMetadata` and `McpSecurityIT#wrongAudienceOrScopeRefused`. The last one uses `http://localhost/other` as the foreign audience, not Daruma's `/daruma/mcp` audience | Add findraco's three tests to the proofs of C14, C24 and C26. Make findraco's wrong-audience case use Daruma's MCP audience | 1f821e07 |

Probed without a finding:
- Open redirects: these return values all stay same-origin paths: `/%2F%2F…`, `/%5C…`, full-width slashes, U+3000, U+2028, NBSP, `/.//…`, `/@…`. On the account, the only `next` is `/oauth2/authorize` rebuilt on the issuer's origin. `homeUri` exists only for first-party clients. Post-logout redirects are exact registered URIs.
- CSRF and cookies:
  - Every state change in the account and in both BFFs is CSRF-protected. The token lives in the session, not in a cookie.
  - Both cookies are `__Host-`, Secure, HttpOnly and SameSite=Lax, and both are asserted by tests.
- Token refresh: only `invalid_grant` ends a session. A 5xx or a network failure keeps it.
- Back-channel logout tokens are checked for:
  - an RS256 signature from the account's JWKS, the issuer, `exp` and `typ` `logout+jwt`;
  - this app's client id as audience, the `events` claim, `sub`/`sid`, and the absence of `nonce`.
  - There is no `jti` replay check. The token lives 2 minutes, and replaying it can only end a session.
- MCP: each endpoint checks the exact audience, the issuer and the signature.
- Secrets: none committed. Configuration takes them from the environment. The only key is the test signing key, under `src/test`.
- Cutover: it refuses to run while either API is up, deletes nothing, and compares counts and an id/e-mail/hash digest. It advances the users sequence.
