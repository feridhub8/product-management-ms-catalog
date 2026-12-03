-- Mirrors the production layout from product-management-infrastructure (postgres-init):
-- each database is owned by a login role of the same name.
CREATE ROLE catalog LOGIN PASSWORD 'test';
CREATE DATABASE catalog OWNER catalog;
REVOKE CONNECT ON DATABASE catalog FROM PUBLIC;

CREATE ROLE "catalogDev" LOGIN PASSWORD 'test';
CREATE DATABASE "catalogDev" OWNER "catalogDev";
REVOKE CONNECT ON DATABASE "catalogDev" FROM PUBLIC;
