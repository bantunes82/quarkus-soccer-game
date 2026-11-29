CREATE ROLE super WITH LOGIN PASSWORD 'super';

CREATE ROLE team WITH LOGIN PASSWORD 'team' NOSUPERUSER INHERIT NOCREATEDB NOCREATEROLE NOREPLICATION;
-- team owns the database so it can create objects in the public schema (PostgreSQL 15+ no longer grants that to everyone)
CREATE DATABASE teams_database OWNER team;
GRANT ALL PRIVILEGES ON DATABASE teams_database TO team ;
GRANT ALL PRIVILEGES ON DATABASE teams_database TO super;
