package com.productmanagement.ms.catalog.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

import com.productmanagement.ms.catalog.PostgresTestSupport;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * One test per scenario of the catalog-categories spec, against a real PostgreSQL.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CategoryApiTests extends PostgresTestSupport {

	private final HttpClient client = HttpClient.newHttpClient();

	private final JsonMapper json = JsonMapper.builder().build();

	@LocalServerPort
	private int port;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void emptyTables() {
		jdbc.update("DELETE FROM product");
		jdbc.update("DELETE FROM category");
	}

	// Requirement: Create a category

	@Test
	void validCategoryCreated() throws Exception {
		HttpResponse<String> response = send("POST", "/categories", categoryJson("Phones", "Mobile phones"));

		assertThat(response.statusCode()).isEqualTo(201);
		JsonNode body = json.readTree(response.body());
		String id = body.get("id").asString();
		assertThat(UUID.fromString(id)).isNotNull();
		assertThat(body.get("name").asString()).isEqualTo("Phones");
		assertThat(body.get("description").asString()).isEqualTo("Mobile phones");
		assertThat(body.get("createdAt").isNull()).isFalse();
		assertThat(body.get("updatedAt").isNull()).isTrue();
		assertThat(response.headers().firstValue("Location")).hasValue("/categories/" + id);
	}

	@Test
	void blankCategoryNameRejected() throws Exception {
		HttpResponse<String> response = send("POST", "/categories", categoryJson(" ", null));

		assertProblem(response, 400);
		assertThat(categoryCount()).isZero();
	}

	@Test
	void duplicateCategoryNameRejected() throws Exception {
		createCategory("Phones");

		HttpResponse<String> response = send("POST", "/categories", categoryJson("phones", null));

		assertProblem(response, 409);
		assertThat(categoryCount()).isEqualTo(1);
	}

	// Requirement: Read a category

	@Test
	void existingCategoryRead() throws Exception {
		String id = createCategory("Phones");

		HttpResponse<String> response = send("GET", "/categories/" + id, null);

		assertThat(response.statusCode()).isEqualTo(200);
		JsonNode body = json.readTree(response.body());
		assertThat(body.get("id").asString()).isEqualTo(id);
		assertThat(body.get("name").asString()).isEqualTo("Phones");
	}

	@Test
	void unknownCategoryRequested() throws Exception {
		assertProblem(send("GET", "/categories/" + UUID.randomUUID(), null), 404);
	}

	// Requirement: List categories

	@Test
	void categoriesListedByName() throws Exception {
		createCategory("Tables");
		createCategory("Chairs");
		createCategory("Lamps");

		JsonNode body = json.readTree(send("GET", "/categories", null).body());

		assertThat(names(body)).containsExactly("Chairs", "Lamps", "Tables");
		assertThat(body.get("page").get("totalElements").asLong()).isEqualTo(3);
	}

	@Test
	void categoryPageSizeCapped() throws Exception {
		JsonNode body = json.readTree(send("GET", "/categories?size=500", null).body());

		assertThat(body.get("page").get("size").asLong()).isEqualTo(100);
	}

	// Requirement: Update a category

	@Test
	void categoryUpdated() throws Exception {
		JsonNode created = json.readTree(send("POST", "/categories", categoryJson("Phones", "Mobile phones")).body());
		String id = created.get("id").asString();

		HttpResponse<String> response = send("PUT", "/categories/" + id, categoryJson("Smartphones", null));

		assertThat(response.statusCode()).isEqualTo(200);
		JsonNode body = json.readTree(response.body());
		assertThat(body.get("id").asString()).isEqualTo(id);
		assertThat(body.get("name").asString()).isEqualTo("Smartphones");
		assertThat(body.get("description").isNull()).isTrue();
		assertThat(instant(body, "createdAt")).isEqualTo(instant(created, "createdAt"));
		assertThat(instant(body, "updatedAt")).isAfter(instant(created, "createdAt"));
	}

	@Test
	void unknownCategoryUpdated() throws Exception {
		assertProblem(send("PUT", "/categories/" + UUID.randomUUID(), categoryJson("Phones", null)), 404);
	}

	@Test
	void updateToTakenNameRejected() throws Exception {
		createCategory("Phones");
		String tabletsId = createCategory("Tablets");

		HttpResponse<String> response = send("PUT", "/categories/" + tabletsId, categoryJson("PHONES", null));

		assertProblem(response, 409);
		JsonNode stored = json.readTree(send("GET", "/categories/" + tabletsId, null).body());
		assertThat(stored.get("name").asString()).isEqualTo("Tablets");
	}

	// Requirement: Soft-delete a category

	@Test
	void categoryDeleted() throws Exception {
		String id = createCategory("Phones");

		HttpResponse<String> response = send("DELETE", "/categories/" + id, null);

		assertThat(response.statusCode()).isEqualTo(204);
		Boolean deleted = jdbc.queryForObject(
				"SELECT is_deleted FROM category WHERE id = ?", Boolean.class, UUID.fromString(id));
		assertThat(deleted).isTrue();
	}

	@Test
	void deletedCategoryHidden() throws Exception {
		String id = createCategory("Phones");
		createCategory("Tablets");
		send("DELETE", "/categories/" + id, null);

		assertProblem(send("GET", "/categories/" + id, null), 404);
		assertProblem(send("PUT", "/categories/" + id, categoryJson("Phones", null)), 404);
		assertProblem(send("DELETE", "/categories/" + id, null), 404);
		assertThat(names(json.readTree(send("GET", "/categories", null).body()))).containsExactly("Tablets");
	}

	@Test
	void categoryWithProductsNotDeleted() throws Exception {
		String id = createCategory("Phones");
		var product = json.createObjectNode();
		product.put("name", "Phone X");
		product.put("price", new BigDecimal("599.00"));
		product.put("categoryId", id);
		assertThat(send("POST", "/products", product.toString()).statusCode()).isEqualTo(201);

		HttpResponse<String> response = send("DELETE", "/categories/" + id, null);

		assertProblem(response, 409);
		assertThat(send("GET", "/categories/" + id, null).statusCode()).isEqualTo(200);
	}

	@Test
	void nameOfDeletedCategoryReused() throws Exception {
		String id = createCategory("Phones");
		send("DELETE", "/categories/" + id, null);

		HttpResponse<String> response = send("POST", "/categories", categoryJson("Phones", null));

		assertThat(response.statusCode()).isEqualTo(201);
	}

	private String createCategory(String name) throws IOException, InterruptedException {
		HttpResponse<String> response = send("POST", "/categories", categoryJson(name, null));
		assertThat(response.statusCode()).isEqualTo(201);
		return json.readTree(response.body()).get("id").asString();
	}

	private String categoryJson(String name, String description) {
		var node = json.createObjectNode();
		node.put("name", name);
		node.put("description", description);
		return node.toString();
	}

	private HttpResponse<String> send(String method, String path, String body)
			throws IOException, InterruptedException {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
		if (body == null) {
			request.method(method, BodyPublishers.noBody());
		}
		else {
			request.header("Content-Type", "application/json").method(method, BodyPublishers.ofString(body));
		}
		return client.send(request.build(), BodyHandlers.ofString());
	}

	private void assertProblem(HttpResponse<String> response, int status) {
		assertThat(response.statusCode()).isEqualTo(status);
		assertThat(response.headers().firstValue("Content-Type")).hasValue("application/problem+json");
		assertThat(json.readTree(response.body()).get("status").asLong()).isEqualTo(status);
	}

	private Integer categoryCount() {
		return jdbc.queryForObject("SELECT count(*) FROM category", Integer.class);
	}

	private static Instant instant(JsonNode node, String field) {
		return Instant.parse(node.get(field).asString());
	}

	private static List<String> names(JsonNode page) {
		List<String> names = new ArrayList<>();
		page.get("content").forEach(category -> names.add(category.get("name").asString()));
		return names;
	}

}
