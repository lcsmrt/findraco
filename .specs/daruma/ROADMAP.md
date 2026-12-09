# Daruma Roadmap

Daruma's own roadmap, kept apart from findraco's (`.specs/project/ROADMAP.md`). Daruma is its own app in
the monorepo (`daruma/api`, `daruma/web`), with its own database, stack and deploy, signed in through the
central account (A1).

Started 2026-12-08 from the items deferred in the Daruma features. Basic on purpose: order and scope
get decided one item at a time.

## Shipped

- daruma-v0, daruma-habitos (v1 rules), daruma-visual, daruma-perfil-app, daruma-ui-review
- daruma-treino-registro - register screen, machines per gym, unilateral sets, machine equivalences (PR #75)
- daruma-forca-progressao - Força on real-adult standards, records as real sets, next-load suggestion (PR #76)
- central-account (A1) - Daruma as its own process, database and stack; one sign-in at `account` opens Daruma
  and findraco (OIDC, BFF sessions); the connectors authorised by the account. Cutover: DEPLOY.md.

## Next (candidates, not ordered)

### Architecture

- **A2 - Contract step of the central account (phase 2).** Days after the cutover, once every user signed in
  through the account and the connectors were reconnected: migrations drop findraco's `users.password`,
  `user_sessions` and OAuth tables, and schema `daruma` from findraco's database (with role `daruma`'s grants
  there). Rollback is the step-0 dump only, so it ships alone (design.md, cutover step 5).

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
