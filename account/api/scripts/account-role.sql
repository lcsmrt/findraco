-- One-time setup of the account's own database and role, run once as a superuser on the cluster:
--   psql -v ON_ERROR_STOP=1 -v account_password='...' -d postgres -f account/api/scripts/account-role.sql
-- The account's Flyway history and tables are created later, by the application, as role account.

CREATE ROLE account LOGIN PASSWORD :'account_password';
CREATE DATABASE account OWNER account;
-- One database per app: no other role may connect to the account's.
REVOKE CONNECT ON DATABASE account FROM PUBLIC;
GRANT CONNECT ON DATABASE account TO account;
\connect account
-- The default PUBLIC USAGE on schema public would otherwise let any role that connects read the tables.
REVOKE ALL ON SCHEMA public FROM PUBLIC;
GRANT USAGE, CREATE ON SCHEMA public TO account;
