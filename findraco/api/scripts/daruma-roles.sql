-- One-time setup of Daruma's database role and schema, run once per database as a superuser:
--   psql -v ON_ERROR_STOP=1 -v daruma_password='...' -v findraco_role='<the findraco API role>' -d <database> \
--        -f findraco/api/scripts/daruma-roles.sql
-- Daruma's Flyway history and tables are created later, by the application, as role daruma.

CREATE ROLE daruma LOGIN PASSWORD :'daruma_password';
CREATE SCHEMA daruma AUTHORIZATION daruma;
-- A database that revokes CONNECT from PUBLIC (one database per app) would otherwise refuse role daruma.
SELECT format('GRANT CONNECT ON DATABASE %I TO daruma', current_database()) \gexec
-- The default PUBLIC USAGE on schema public would otherwise let role daruma read findraco's tables.
REVOKE ALL ON SCHEMA public FROM PUBLIC;
GRANT USAGE, CREATE ON SCHEMA public TO :"findraco_role";

-- Risk R7: a superuser findraco role can read schema daruma. The script cannot fix that; it reports it.
SELECT rolname, rolsuper AS findraco_role_is_superuser FROM pg_roles WHERE rolname = :'findraco_role';
