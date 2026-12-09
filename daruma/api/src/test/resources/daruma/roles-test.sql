-- What daruma/api/scripts/daruma-database.sql leaves, with a fixed test password, for the Testcontainers database
-- (its superuser is `test`): role daruma, which the application connects as and which owns the database's objects.
CREATE ROLE daruma LOGIN PASSWORD 'daruma-test-password';
ALTER DATABASE daruma_test OWNER TO daruma;
REVOKE ALL ON SCHEMA public FROM PUBLIC;
