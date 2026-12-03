package com.productmanagement.ms.catalog;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

/**
 * Starts one PostgreSQL container per test JVM with the catalog databases and roles.
 * Only host, port and password are passed to Spring, so each profile's own datasource
 * settings still choose the database and the user.
 */
public abstract class PostgresTestSupport {

	static final String DB_PASSWORD = "test";

	static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18.7")
			.withCopyFileToContainer(MountableFile.forClasspathResource("db/init-test-databases.sql"),
					"/docker-entrypoint-initdb.d/init-test-databases.sql");

	static {
		POSTGRES.start();
	}

	@DynamicPropertySource
	static void databaseProperties(DynamicPropertyRegistry registry) {
		registry.add("DB_HOST", POSTGRES::getHost);
		registry.add("DB_PORT", () -> POSTGRES.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT));
		registry.add("DB_PASSWORD", () -> DB_PASSWORD);
	}

}
