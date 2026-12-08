# Daruma Roadmap

Daruma's own roadmap, kept apart from findraco's (`.specs/project/ROADMAP.md`). Daruma shares the
findraco monorepo and the VPS today; whether it becomes its own repo or a separate module is item A1.

Started 2026-12-08 from the items deferred in the Daruma features. Basic on purpose: order and scope
get decided one item at a time.

## Shipped

- daruma-v0, daruma-habitos (v1 rules), daruma-visual, daruma-perfil-app, daruma-ui-review
- daruma-treino-registro - register screen, machines per gym, unilateral sets, machine equivalences (PR #75)
- daruma-forca-progressao - Força on real-adult standards, records as real sets, next-load suggestion (PR #76)

## Next (candidates, not ordered)

### Architecture

- **A1 - Separate Daruma from findraco.** Own repo, or a modular boundary inside the monorepo
  (backend module, daruma-web, its own CI and deploy). Both already run on the new VPS. Decide before
  the next large Daruma feature.
  **Decided 2026-12-08:** single sign-on like a Google account - one central account service
  extracted from findraco's auth (Spring Authorization Server, our own code), findraco and Daruma
  become its OIDC clients, each app in its own process/container. Layout: one monorepo with three
  apps (account, daruma, findraco), not separate repos.

### Treino

- **T1 - Weekly volume per muscle.** Sets per muscle group per week (Baz-Valle 2022; Pelland 2024).
- **T2 - Next-load suggestion through Claude.** Today only on the register screen.
- **T3 - Insights from history.** Deferred by Lucas when the register screen was specced.
- **T4 - Pain / technique questions on the register.** Left out on 2026-12-08 ("por enquanto").

### Força

- **F1 - Confirm the pull-up standards.** Strength Level lists added weight only; converted at a
  reference bodyweight (design of daruma-forca-progressao).
- **F2 - Grip strength as a health ruler.** Needs a dynamometer.
- **F3 - More back rulers** as Lucas tries them ("vamos vendo o restante aos poucos").

### Energia

- **E1 - Backfill before the first night lowers Energia.** Deferred 2026-12-07; options: count from
  sign-up, or stop imputing.

### Data

- **D1 - Structured records move from raifu to Daruma.** raifu queries Daruma instead of keeping
  its own tables (ADR in raifu still to write).
