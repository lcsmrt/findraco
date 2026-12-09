-- One database and role per app, as on the VPS (account/api/scripts/account-role.sql,
-- daruma/api/scripts/daruma-database.sql); throwaway passwords.
CREATE ROLE account LOGIN PASSWORD 'account';
CREATE DATABASE account OWNER account;
CREATE ROLE findraco LOGIN PASSWORD 'findraco';
CREATE DATABASE findraco OWNER findraco;
CREATE ROLE daruma LOGIN PASSWORD 'daruma';
CREATE DATABASE daruma OWNER daruma;
