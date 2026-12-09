-- One-time setup of Daruma's own database, run once as a superuser on the cluster:
--   psql -v ON_ERROR_STOP=1 -v daruma_password='...' -d postgres -f daruma/api/scripts/daruma-database.sql
-- Role daruma already exists where Daruma ran inside findraco's database (its password is kept); elsewhere it is
-- created here. Schema daruma, its Flyway history and tables come later: restored by the cutover
-- (deploy/cutover/cutover.sh) on an existing installation, created by the application on a new one.

SELECT format('CREATE ROLE daruma LOGIN PASSWORD %L', :'daruma_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'daruma') \gexec
CREATE DATABASE daruma OWNER daruma;
-- One database per app: no other role may connect to Daruma's.
REVOKE CONNECT ON DATABASE daruma FROM PUBLIC;
GRANT CONNECT ON DATABASE daruma TO daruma;
\connect daruma
-- The default PUBLIC USAGE on schema public would otherwise let any role that connects create objects there.
REVOKE ALL ON SCHEMA public FROM PUBLIC;
