-- The statements of findraco/api/scripts/daruma-roles.sql with a fixed test password, for the Testcontainers
-- database (its superuser is `test`).
CREATE ROLE daruma LOGIN PASSWORD 'daruma-test-password';
CREATE SCHEMA daruma AUTHORIZATION daruma;
REVOKE ALL ON SCHEMA public FROM PUBLIC;
GRANT USAGE, CREATE ON SCHEMA public TO test;
