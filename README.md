# findraco

Personal finance tracker: import real bank transactions, understand where the money went, and see upcoming bills by registering recurring/installment commitments.

Monorepo with two apps:

| App | Stack | Path |
| --- | ----- | ---- |
| **Backend** | Java 25 · Spring Boot 4.1 · PostgreSQL · JWT | [`findraco/api/`](./backend) |
| **Frontend** | React 19 · Vite 6 · TanStack Query · Tailwind v4 | [`findraco/web/`](./frontend) |

## Run it locally

The app needs a reachable **PostgreSQL** — it is not bundled here. Connect to your own instance (e.g. a managed DB over an SSH tunnel).

```bash
# 1. Make your PostgreSQL reachable (your own instance / tunnel).

# 2. Install dependencies (pnpm workspace: frontend + backend)
pnpm install

# 3. Backend — configure env once (Flyway applies the schema on boot)
cd findraco/api
cp .env.example .env        # fill SPRING_DATASOURCE_* + JWT_SECRET_KEY
cd ..

# 4. Run both apps together (backend → http://localhost:3000, Swagger: /swagger-ui.html)
pnpm dev
```

`pnpm dev` runs every workspace package's `dev` script in parallel: `./mvnw
spring-boot:run` in `findraco/api/` and `vite` in `findraco/web/` (reads `.env.development` →
talks to localhost:3000). Run them individually with `pnpm --filter findraco-backend dev`
or `pnpm --filter findraco-frontend dev`.

See each app's README for details:
- [Backend README](./findraco/api/README.md) — env vars, endpoints, tests
- [Frontend README](./findraco/web/README.md) — commands, trying the recurring feature

## Deploy

One Docker stack for both apps, run on the VPS through Portainer. See
[DEPLOY.md](./DEPLOY.md) for the full procedure.

| Service | Image | Networking |
| ------- | ----- | ---------- |
| `findraco-api` | [`findraco/api/Dockerfile`](./findraco/api/Dockerfile) — Maven build → JRE | host network, port 3000 (not published) |
| `findraco-web` | [`findraco/web/Dockerfile`](./findraco/web/Dockerfile) — Vite build → nginx | publishes `${WEB_PORT}` → 80 |

`findraco-web` is the only public entry point: nginx serves the built SPA and
proxies `/api/` to the API on the host, so the browser stays same-origin (no CORS,
no IP baked into the bundle). Variables are documented in
[`.env.production.example`](./.env.production.example); real values live in the
Portainer stack, never in the repo.

## Spec-Driven Development

This project is planned and built with the `tlc-lcs-sdd` workflow (our fork of tlc-spec-driven). All planning artifacts live in [`.specs/`](./.specs):

- `.specs/STATE.md` — project decisions (`AD-NNN`) and the latest pause **Handoff** — **read this first when resuming**
- `.specs/project/` — vision (`PROJECT.md`), roadmap and open todos (`ROADMAP.md`), raw ideas (`IDEAS.md`)
- `.specs/codebase/` — brownfield map of the code (stack, architecture, conventions, testing, concerns)
- `.specs/features/<name>/` — per-feature `spec.md` → `design.md` → `tasks.md`

Current feature: [`.specs/features/recurring-transactions/`](./.specs/features/recurring-transactions).

## Known gaps

The open concerns are listed in `.specs/codebase/CONCERNS.md`; the backend standards (structure, tests, errors) are in the `backend-*` skills under `.claude/skills/`.
