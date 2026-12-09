# Deploy checklist — findraco rebrand

> **Hosting since 2026-12-04:** the new VPS (Debian 13, `ssh vps-nova`), documented in the private repo
> `lcsmrt/base` under `infra/`. Traefik (the `platform` stack) terminates TLS for `findraco.lcsmrt.com`
> and routes to `findraco-web` by its labels; no container here publishes a port. The API joins the
> platform's internal `db` network and reaches the shared Postgres 17 as `postgres:5432`, database and
> role `findraco` (not a superuser). Items below that mention the docker0 gateway, `SERVER_ADDRESS` or
> `WEB_PORT` describe the old VPS and no longer apply.

The app has been renamed to **findraco**. Deploying the rebrand requires a few manual
Portainer/VPS steps in addition to the normal `git push` → GitHub Actions redeploy flow.

## Pre-deploy

- [ ] Confirm the Portainer stack env var has been renamed to `VITE_FINDRACO_API_URL`. The
  production nginx-served build falls back to same-origin `/api/findraco`, but any explicit value
  must use the new name.
- [ ] Confirm the API is no longer expected to serve the previous `/api` prefix. Old cached
  frontend bundles that call the old prefix will be forwarded by nginx and 404 at the API — this
  is expected and acceptable only during a full stack redeploy.

## Manual VPS steps

- [ ] Before deploying the time slice (V14, instants to `timestamptz`): confirm the API container
  runs in UTC with `docker exec findraco-api date`. The migration reads the old `timestamp` values
  as UTC; a container in another zone would shift every stored session, reset token and invitation
  expiry by that offset. If the zone is not UTC, stop and change the migration's `AT TIME ZONE`.
- [ ] Rename the Portainer stack to `findraco`. The GitHub Actions workflow only triggers a
  redeploy of the existing stack ID; the stack name itself is managed in Portainer.
- [ ] Update the Portainer stack comment/URL reference (the workflow error message mentions
  `/stacks/findraco?id=<STACK_ID>`).

- [x] (Old VPS only; superseded by the Traefik setup above.) Before deploying the network slice (API reachable only through the proxy): set `SERVER_ADDRESS`
  in the Portainer stack env to the **docker0 gateway**, usually `172.17.0.1` (check with
  `ip -4 addr show docker0`). The compose file refuses to start without it, on purpose: an unset value
  must never bind the API on the public IP. The nginx container reaches the API through
  `host.docker.internal`, which is that same address.
- [ ] After that deploy, from outside the VPS: `curl http://<public-ip>:3000/api/findraco/v3/api-docs`
  must be refused (connection refused or timeout), and the site (`http://<public-ip>:<WEB_PORT>`) must
  still log in and load data. Swagger is no longer on the public IP; for a look at it, use an SSH tunnel
  (`ssh -L 3000:172.17.0.1:3000 <vps>`).
- [ ] Before deploying the authentication slice (decoded JWT key): the API now Base64-**decodes**
  `JWT_SECRET_KEY` and refuses to start when the result is under 32 bytes. Check the production value:
  `printf '%s' "$JWT_SECRET_KEY" | base64 -d | wc -c` must print 32 or more and not fail. If not,
  generate one with `openssl rand -base64 48` and set it in the Portainer stack env. Either way the
  access tokens issued before the deploy stop working once (they last 15 minutes) and the browser
  renews them from its session cookie without asking the user to sign in again.
- [ ] Before deploying the case-insensitive e-mail slice (V20, e-mails stored trimmed and lower-cased):
  run `findraco/api/scripts/precheck-v20.sql` against production (see its header for the command). Both
  queries must return zero rows; a row is two accounts, or two pending invitations to the same plan,
  that would merge. Resolve them first, or V20 aborts and the deploy fails at start-up.

- [ ] Before deploying the Claude connector (MCP): the API refuses to start without these Portainer
  stack variables (the compose file also refuses to deploy without them).
  - `OAUTH_ISSUER`: the bare public origin, e.g. `https://<domain>`, no path and no trailing slash
    (`app.oauth.issuer`). Every OAuth endpoint is this origin plus `/oauth2/...`.
  - `MCP_RESOURCE`: the public MCP URL, `https://<domain>/mcp` (`app.oauth.resources.findraco.uri`); it is the
    audience of every access token.
  - `OAUTH_SIGNING_KEY`: the path of the signing key **inside the container**, e.g.
    `/run/secrets/mcp-signing-key.pem` (`app.oauth.signing-key`). `OAUTH_SIGNING_KEY_FILE` is where the
    file lives on the VPS; compose mounts it read-only at that path.
  - Generate the RSA key once, on the VPS, and keep it out of the repository and the image:
    `openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out mcp-signing-key.pem`
    then `chmod 600 mcp-signing-key.pem`. Never regenerate it casually: a new key invalidates every
    connected Claude, which then has to sign in again.
  - The TLS terminator in front of findraco-web must send `X-Forwarded-Proto: https` (Cloudflare, Nginx
    Proxy Manager, Caddy and Traefik do by default); nginx passes it on. The authorization server's
    redirects are built from `OAUTH_ISSUER`, not from the request, so a missing header does not break the
    connect flow, but the API would see every request as plain http.
  - Pre-release check, from the VPS: `curl -s -o /dev/null -w '%{http_code}' https://claude.ai/oauth/mcp-oauth-client-metadata`
    must print `200`. Otherwise the app falls back to a pinned copy of that document.
  - After the deploy: `curl -s https://<domain>/.well-known/oauth-authorization-server` returns JSON
    whose `issuer` is `OAUTH_ISSUER`, and `curl -si -X POST https://<domain>/mcp` answers `401`.

## Post-deploy

- [ ] Verify the browser tab shows the new favicon and the page title reads **findraco**.
- [ ] Verify the navbar, login, and register pages display the dragon-wing-and-coin logo.
- [ ] Toggle light/dark themes and confirm every page (login, dashboard, transactions,
  categories) renders legibly in both modes.
- [ ] Spot-check the 404 page (any unknown route) shows the themed centered logo + "Page not
  found" + home link.

## PWA

findraco installs as an app and works offline for its shell (the data still needs the network). The
worker, manifest, icons and `version.json` are generated by `pnpm build`; nginx serves them with the
cache headers below.

### How a release reaches installed apps

- [ ] A deploy replaces `sw.js` and `version.json` on the server. Installed apps look for a new worker
  at start-up, when they return to the foreground and every 60 minutes.
- [ ] The new worker installs in the background and waits. The app then shows the **New version
  available** toast with an **Update** button; closing the toast hides it for that version only.
- [ ] Until the member acts, the **Update to X** item in the account menu (and a dot on the avatar)
  stays. Tapping either activates the worker and reloads.
- [ ] A member who never taps gets the new version on the next cold start, once every window of the app
  is closed and opened again.

### Forcing an update (`minSupportedVersion`)

- [ ] `findraco/web/package.json` has `findraco.minSupportedVersion` next to `version`. Raise it in the
  release that must not run on older clients (for example a breaking API change). Apps older than it
  show a blocking **Update required** dialog whose only action is **Update**.
- [ ] Never set it above `version`: the build refuses (it would block the new version itself too). Equal
  to `version` forces everyone onto the release being built.
- [ ] The first PWA release commit must raise **both** `version` and `minSupportedVersion` to the
  release version. Until then `minSupportedVersion` holds the version before the PWA.
- [ ] The copy is neutral ("A new version of findraco is needed to continue.") and does not explain why.

### Emergency: a broken worker

If a worker misbehaves in production (stuck on an old shell, failing requests), replace `sw.js` on the
server with a worker that removes itself. Browsers fetch `sw.js` with `no-cache`, so every client picks
it up on its next check:

```js
self.addEventListener("install", () => self.skipWaiting());
self.addEventListener("activate", (event) => {
  event.waitUntil(
    (async () => {
      const keys = await caches.keys();
      await Promise.all(keys.map((key) => caches.delete(key)));
      await self.registration.unregister();
      const clients = await self.clients.matchAll({ type: "window" });
      clients.forEach((client) => client.navigate(client.url));
    })(),
  );
});
```

- [ ] To roll back, redeploy a build from a fixed commit: `pnpm build` writes a fresh `sw.js`, and the app
  registers it again on the next load. Do not leave the self-destroying file in place, or the app stays
  without a worker (it still works online, but loses offline start and the update flow).

### Good to know

- [ ] An app installed on iOS has its own cookie storage, separate from Safari: each member signs in
  once more inside the installed app.
- [ ] nginx headers (`findraco/web/nginx.conf`): `no-cache` for `index.html` (and the SPA fallback), `sw.js`,
  `version.json` and `manifest.webmanifest`; `public, max-age=31536000, immutable` for `/assets/`.
  `/api/` is never cached by the worker.

### UAT after the first PWA deploy

- [ ] Android (Chrome): install from the account menu or the browser; the app opens without browser bars.
- [ ] iPhone (Safari): **Install app** shows the two steps; after **Add to Home Screen** the app opens in
  standalone mode and the menu no longer offers **Install app**.
- [ ] Open the installed app offline after at least one online visit: the shell loads (the sign-in or the
  "can't reach the server" screen, not a browser error page).
- [ ] After the next deploy: the update toast appears; close it, then use **Update to X** in the account
  menu; the app reloads on the new version.
- [ ] On iPhone, the bottom bar sits above the home indicator and toasts clear it.
- [ ] The status bar matches the theme in light and in dark, including after toggling the theme.
- [ ] iPhone: the top of the navbar is sharp (iOS 26 blurs the top edge when the status bar is `black-translucent`, which is why that meta tag is gone). iOS reads the status-bar style only when the app is added to the home screen: after a change to it, remove the app and add it again.

## Central account cutover

The `central-account` feature (`.specs/features/central-account/`) splits the system into three apps, each its own
Portainer stack and database: **account** (`account.lcsmrt.com`, the sign-in for everything and the authorization
server of the Claude connectors), **findraco** and **Daruma**. It ships expand-then-contract: steps 0-4 below, each
deployed and checked on its own, each rolled back by redeploying the previous images; nothing is dropped until the
contract step (Roadmap A2), days later. Run each step only with Lucas's go-ahead, one at a time.

Portainer deploys the stacks from `main`, so each step is a merge of the feature branch up to that step's commit:

| Step | Merge up to | What changes on the VPS |
| ---- | ----------- | ----------------------- |
| 1-2 | `e0cf2fa1` (ci: one stack and one deploy per app) | apps move to `<app>/api` and `<app>/web`; Daruma becomes its own process and stack, still on findraco's sign-in and schema `daruma` |
| 3 | `b22bc1ba` (ci(account): container, stack and deploy) | the account is deployed, unused |
| 4 | the feature's last commit | findraco and Daruma sign in through the account; Daruma on its own database |

Throughout: `PG` below means a superuser `psql` on the shared Postgres, e.g. `docker exec -it postgres psql -U postgres`.

### Step 0 - Backup

- [ ] `docker exec postgres pg_dumpall -U postgres | gzip > ~/backups/pre-account-$(date +%F).sql.gz`, then restore it
  into a scratch container (`docker run --rm -d --name restore-check postgres:17`, `gunzip -c … | docker exec -i
  restore-check psql -U postgres`) and count the users and Daruma players in it. Keep the file until A2 has shipped.
- Rollback: nothing to undo.

### Step 1-2 - Layout and Daruma's own process

Before the merge:

- [ ] **findraco stack** (id 1): in Portainer, change its compose path from `docker-compose.yml` to
  `deploy/findraco/compose.yml`. Its variables stay as they are.
- [ ] **daruma stack** (new): Portainer → Stacks → Add stack → Repository, this repository, reference
  `refs/heads/main`, compose path `deploy/daruma/compose.yml`. Variables (the same values findraco's stack holds
  today): `SPRING_DATASOURCE_URL` (findraco's database), `DARUMA_DATASOURCE_USERNAME=daruma`,
  `DARUMA_DATASOURCE_PASSWORD`, `OAUTH_ISSUER=https://findraco.lcsmrt.com`, `DARUMA_ORIGIN=https://daruma.lcsmrt.com`.
  Copy its id from the stack's URL into `stack-id` of `deploy-daruma` in `.github/workflows/ci.yml` (a commit on the
  branch before the merge).
- [ ] **Old daruma-web container**: it belonged to findraco's stack, and the daruma stack creates one with the same
  name. Right after the findraco stack redeploys on the new path, `docker rm -f daruma-web` if it is still there, then
  deploy the daruma stack.

After: findraco and Daruma sign in as before; `docker stop daruma-api` leaves findraco working.

- Rollback: point the findraco stack back to `docker-compose.yml`, revert the merge on `main` and redeploy it; remove
  the daruma stack (its old daruma-web comes back with findraco's stack).

### Step 3 - The account, unused

Before the merge:

- [ ] **Database and role**: `PG -v ON_ERROR_STOP=1 -v account_password='<new password>' -d postgres -f
  account/api/scripts/account-role.sql` (from a checkout on the VPS, or paste the file).
- [ ] **Signing key** of the account (it signs every token; a new key signs everyone out): on the VPS,
  `openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out ~/secrets/account-signing-key.pem`,
  `chmod 600` it. Never the findraco connector's key.
- [ ] **Client secrets**: `openssl rand -base64 48` twice, one for findraco and one for Daruma. Each goes in the
  account's stack and in its app's stack.
- [ ] **account stack** (new): Add stack → Repository, compose path `deploy/account/compose.yml`. Variables:
  `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/account`, `SPRING_DATASOURCE_USERNAME=account`,
  `SPRING_DATASOURCE_PASSWORD`, `ACCOUNT_URL=https://account.lcsmrt.com` (no trailing slash: the issuer),
  `OAUTH_SIGNING_KEY=/run/secrets/account-signing-key.pem`, `OAUTH_SIGNING_KEY_FILE=<path of the key on the VPS>`,
  `FINDRACO_ORIGIN=https://findraco.lcsmrt.com`, `DARUMA_ORIGIN=https://daruma.lcsmrt.com`,
  `FINDRACO_CLIENT_SECRET`, `DARUMA_CLIENT_SECRET`, and the reset mail's `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`,
  `SMTP_PASS`, `SMTP_FROM` (the values findraco's stack has). Copy its id into `stack-id` of `deploy-account` in
  `ci.yml`.

After: `curl -s https://account.lcsmrt.com/.well-known/openid-configuration` names the issuer
`https://account.lcsmrt.com`; the account page opens. Nobody signs in there yet.

- Rollback: remove the account stack (its database can stay; nothing reads it).

### Step 4 - Switch

Rehearse first: run `deploy/cutover/cutover.sh` against a database restored from step 0's dump on a scratch
container (`PSQL`/`PG_DUMP` pointing at it), with `DOCKER=true` so the stopped-app check passes there.

- [ ] **Daruma's database**: `PG -v ON_ERROR_STOP=1 -v daruma_password='<the daruma role password>' -d postgres -f
  daruma/api/scripts/daruma-database.sql` (role `daruma` exists and keeps its password; the script creates the
  database).
- [ ] **Stack variables, before the merge** (Portainer keeps them across the redeploy):
  - findraco: add `ACCOUNT_URL=https://account.lcsmrt.com`, `FINDRACO_ORIGIN=https://findraco.lcsmrt.com`,
    `FINDRACO_CLIENT_SECRET` (the account's), keep `MCP_RESOURCE=https://findraco.lcsmrt.com/mcp`. Leave
    `JWT_SECRET_KEY`, `OAUTH_ISSUER`, `OAUTH_SIGNING_KEY`, `OAUTH_SIGNING_KEY_FILE` and `DARUMA_ORIGIN` in place
    until the step is checked: the step-3 images need them for a rollback.
  - daruma: add `DARUMA_DATASOURCE_URL=jdbc:postgresql://postgres:5432/daruma`, `ACCOUNT_URL=https://account.lcsmrt.com`,
    `DARUMA_CLIENT_SECRET` (the account's); keep `DARUMA_DATASOURCE_USERNAME`, `DARUMA_DATASOURCE_PASSWORD`,
    `DARUMA_ORIGIN`. Leave `SPRING_DATASOURCE_URL` and `OAUTH_ISSUER` for the rollback.
- [ ] **Freeze**: `docker stop findraco-api daruma-api`.
- [ ] **Cutover script**, from a checkout on the VPS:
  `FINDRACO_DB=<findraco's database> ACCOUNT_ISSUER=https://account.lcsmrt.com ./deploy/cutover/cutover.sh`.
  It refuses while either API runs, copies the users (one transaction with the digest check and the id sequence),
  restores schema `daruma` into the `daruma` database (row counts per table printed and compared) and rewrites
  `players.issuer`. It deletes nothing of findraco's. A failed check leaves nothing behind: a user mismatch rolls the
  copy back and lists the rows that differ; a Daruma count mismatch drops the restored schema from the new
  database and empties the account's users, and says so. Fix the cause and simply run the step again. Any
  `cutover:` error stops here: start the two APIs again (`docker start findraco-api daruma-api`) and the system is as
  before. After a successful run a second one is refused.
- [ ] **Merge** the rest of the feature; CI deploys findraco, Daruma and the account (the e2e job gates them).
- [ ] **Check**: sign in at `https://findraco.lcsmrt.com` with the old password (it goes through the account and
  comes back), the plans are there; open `https://daruma.lcsmrt.com` - it opens signed in with no form, with the
  same character and week; `docker stop findraco-api` and Daruma still answers, then `docker start findraco-api`.
  On the iPhone, open the installed Daruma PWA and sign in once.
- [ ] **Reconnect the connectors** (every pre-cutover grant ended): in claude.ai, Settings → Connectors, remove and
  add again `https://findraco.lcsmrt.com/mcp` and `https://daruma.lcsmrt.com/mcp`; the consent page is now on
  `account.lcsmrt.com`. Run `ver_semana` and `get_month_summary` once.
- [ ] **Clean the variables** once the step is checked: findraco's `JWT_SECRET_KEY`, `OAUTH_ISSUER`,
  `OAUTH_SIGNING_KEY`, `OAUTH_SIGNING_KEY_FILE`, `DARUMA_ORIGIN`; Daruma's `SPRING_DATASOURCE_URL`, `OAUTH_ISSUER`,
  `OAUTH_JWKS_URI`.
- Rollback: revert the merge on `main` and redeploy the findraco and daruma stacks (the step-3 images): findraco's
  users, sessions and OAuth tables and the `daruma` schema in its database were never touched, so both apps work as
  before with the variables left in place. Users signed in through the account sign in again.

### Step 5 - Contract (Roadmap A2, days later)

Not part of this feature: migrations drop findraco's `users.password`, `user_sessions` and OAuth tables, and schema
`daruma` from findraco's database. Rollback is step 0's dump.
