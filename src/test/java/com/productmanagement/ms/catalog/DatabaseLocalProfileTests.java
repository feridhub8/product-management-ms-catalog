package com.productmanagement.ms.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("local")
class DatabaseLocalProfileTests extends PostgresTestSupport {

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void connectsToItsEnvironmentDatabaseAsItsRole() {
		Map<String, Object> row = jdbc.queryForMap("SELECT current_database() AS db, current_user AS usr");

		assertThat(row).containsEntry("db", "catalogDev").containsEntry("usr", "catalogDev");
	}

	@Test
	void liquibaseTablesExist() {
		List<String> tables = jdbc.queryForList(
				"SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'", String.class);

		assertThat(tables).contains("databasechangelog", "databasechangeloglock");
	}

}
