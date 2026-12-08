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

## Daruma

Daruma is a second product in the same API process: its own host (`daruma.lcsmrt.com`), its own PWA container
(`daruma-web`, routed by Traefik labels, no published port), its own database role and schema, and its own Claude
connector. findraco's host and login are unchanged. Do these steps in order, after the VPS migration and its
backup.

### Before the first deploy that carries Daruma

- [ ] **Database role.** As a superuser on the production Postgres, run
  `psql -v ON_ERROR_STOP=1 -v daruma_password='<new password>' -v findraco_role='<the findraco API role>' -d <database> -f findraco/api/scripts/daruma-roles.sql`.
  It creates role `daruma` and schema `daruma`, and keeps the default `PUBLIC` privileges on `public` from
  letting the Daruma role read findraco's tables. Read the line it prints: if `findraco_role_is_superuser` is
  `t`, that role can read schema `daruma` (risk R7) and Daruma's isolation is only as strong as that role.
- [ ] **Stack variables** in Portainer (the compose file refuses to deploy without them):
  `DARUMA_ORIGIN=https://daruma.lcsmrt.com` (no path, no trailing slash; the audience of Daruma's tokens),
  `DARUMA_DATASOURCE_USERNAME=daruma`, `DARUMA_DATASOURCE_PASSWORD=<the password above>`.
- [ ] **DNS and TLS.** `daruma.lcsmrt.com` must resolve to the VPS (the `*.lcsmrt.com` wildcard does). Traefik
  issues the certificate on the first request and routes by the `daruma-web` labels; nothing else to configure.

### After the deploy

- [ ] `curl -s https://daruma.lcsmrt.com/.well-known/oauth-protected-resource` returns JSON that names
  `https://daruma.lcsmrt.com/mcp` and the issuer.
- [ ] `https://findraco.lcsmrt.com` still signs in and loads data, and `curl -si https://findraco.lcsmrt.com/api/daruma/character`
  answers `404` (findraco's nginx never fronts Daruma).
- [ ] `https://daruma.lcsmrt.com` opens the Daruma sign-in with its own name and icon, and nothing of findraco's.
- [ ] Claude connector: in claude.ai add a custom connector with the URL `https://daruma.lcsmrt.com/mcp`; the
  consent page on findraco's issuer lists Daruma's access, not findraco's.
- [ ] nginx (`daruma/web/nginx.conf`) proxies only `/api/daruma/`, `/api/account/`, `/mcp` and the two
  protected-resource documents; `/oauth2/`, any other `/api/` path and any other `/.well-known/` path answer
  `404`. The issuer stays on findraco's host.
