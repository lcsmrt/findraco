-- What the cluster holds before the cutover, on top of the migrations test.sh applies: findraco's users (ids with
-- gaps), their sessions and a connector grant, and Daruma's players, nights and Flyway history in schema daruma.
INSERT INTO public.users (id, email, name, password, language) VALUES
  (1, 'ana@example.com', 'Ana', '$argon2id$v=19$m=16384,t=2,p=1$YW5h$aGFzaC1hbmE', 'pt-BR'),
  (5, 'bruno@example.com', 'Bruno', '{bcrypt}$2a$10$abcdefghijklmnopqrstuuJmQqC4lP8yH6tq0b5n0Z7XqgS8vY2', NULL),
  (9, 'carla@example.com', 'Carla', '$argon2id$v=19$m=16384,t=2,p=1$Y2FybGE$aGFzaC1jYXJsYQ', 'en');

INSERT INTO public.user_sessions (user_id, family_id, token_hash, expires_at, created_at, audience) VALUES
  (1, gen_random_uuid(), repeat('a', 64), now() + interval '30 days', now(), 'findraco'),
  (1, gen_random_uuid(), repeat('b', 64), now() + interval '30 days', now(), 'daruma');

INSERT INTO public.oauth2_authorization (id, registered_client_id, principal_name, authorization_grant_type,
                                         access_token_value, access_token_issued_at, access_token_expires_at)
VALUES ('grant-1', 'https://claude.ai/oauth/mcp-oauth-client-metadata', 'ana@example.com', 'authorization_code',
        'old-access-token', now(), now() + interval '15 minutes');

SET ROLE daruma;
INSERT INTO daruma.players (issuer, subject, created_at) VALUES
  ('https://findraco.lcsmrt.com', '1', now()),
  ('https://findraco.lcsmrt.com', '9', now());
INSERT INTO daruma.night_facts (player_id, habit, night, result, recorded_at, time_zone, schema_version, rules_version,
                                source)
SELECT id, 'sleep', DATE '2026-12-01' + n, 'fiz', now(), 'America/Sao_Paulo', 1, 1, 'pwa'
FROM daruma.players, generate_series(0, 2) AS n;
-- Flyway's history table as the application left it after V5.
CREATE TABLE daruma.flyway_schema_history (
  installed_rank integer NOT NULL PRIMARY KEY,
  version varchar(50),
  description varchar(200) NOT NULL,
  type varchar(20) NOT NULL,
  script varchar(1000) NOT NULL,
  checksum integer,
  installed_by varchar(100) NOT NULL,
  installed_on timestamp NOT NULL DEFAULT now(),
  execution_time integer NOT NULL,
  success boolean NOT NULL
);
INSERT INTO daruma.flyway_schema_history (installed_rank, version, description, type, script, installed_by,
                                          execution_time, success)
SELECT v, v::text, 'migration ' || v, 'SQL', 'V' || v || '.sql', 'daruma', 1, true FROM generate_series(1, 5) AS v;
RESET ROLE;
