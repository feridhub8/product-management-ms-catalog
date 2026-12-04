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
import java.util.Map;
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
 * One test per scenario of the catalog-products spec, against a real PostgreSQL.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductApiTests extends PostgresTestSupport {

	private final HttpClient client = HttpClient.newHttpClient();

	private final JsonMapper json = JsonMapper.builder().build();

	@LocalServerPort
	private int port;

	@Autowired
	private JdbcTemplate jdbc;

	/** Active category every product of a test belongs to, unless the test says otherwise. */
	private String categoryId;

	@BeforeEach
	void emptyTablesAndCreateCategory() throws Exception {
		jdbc.update("DELETE FROM product");
		jdbc.update("DELETE FROM category");
		categoryId = createCategory("Furniture");
	}

	// Requirement: Create a product

	@Test
	void validProductCreated() throws Exception {
		HttpResponse<String> response = send("POST", "/products", productJson("Desk", "Oak desk", "199.90"));

		assertThat(response.statusCode()).isEqualTo(201);
		JsonNode body = json.readTree(response.body());
		assertThat(UUID.fromString(body.get("id").asString())).isNotNull();
		assertThat(body.get("name").asString()).isEqualTo("Desk");
		assertThat(body.get("description").asString()).isEqualTo("Oak desk");
		assertThat(body.get("price").decimalValue()).isEqualByComparingTo("199.90");
		assertThat(body.get("category").get("id").asString()).isEqualTo(categoryId);
		assertThat(body.get("category").get("name").asString()).isEqualTo("Furniture");
		assertThat(body.get("createdAt").isNull()).isFalse();
		assertThat(body.get("updatedAt").isNull()).isTrue();
		assertThat(response.headers().firstValue("Location")).hasValue("/products/" + body.get("id").asString());
		Map<String, Object> row = jdbc.queryForMap(
				"SELECT is_deleted, deleted_at FROM product WHERE id = ?", UUID.fromString(body.get("id").asString()));
		assertThat(row.get("is_deleted")).isEqualTo(false);
		assertThat(row.get("deleted_at")).isNull();
	}

	@Test
	void blankNameRejected() throws Exception {
		HttpResponse<String> response = send("POST", "/products", productJson(" ", null, "10.00"));

		assertProblem(response, 400);
		assertThat(productCount()).isZero();
	}

	@Test
	void nonPositivePriceRejected() throws Exception {
		HttpResponse<String> response = send("POST", "/products", productJson("Desk", null, "0"));

		assertProblem(response, 400);
		assertThat(productCount()).isZero();
	}

	@Test
	void missingCategoryRejected() throws Exception {
		HttpResponse<String> response = send("POST", "/products", productJson("Desk", null, "10.00", null));

		assertProblem(response, 400);
		assertThat(productCount()).isZero();
	}

	@Test
	void unknownCategoryRejected() throws Exception {
		String deletedCategoryId = createCategory("Old");
		send("DELETE", "/categories/" + deletedCategoryId, null);

		assertProblem(send("POST", "/products", productJson("Desk", null, "10.00", UUID.randomUUID().toString())), 400);
		assertProblem(send("POST", "/products", productJson("Desk", null, "10.00", deletedCategoryId)), 400);
		assertThat(productCount()).isZero();
	}

	// Requirement: Read a product

	@Test
	void existingProductRead() throws Exception {
		String id = createProduct("Desk", "199.90");

		HttpResponse<String> response = send("GET", "/products/" + id, null);

		assertThat(response.statusCode()).isEqualTo(200);
		JsonNode body = json.readTree(response.body());
		assertThat(body.get("id").asString()).isEqualTo(id);
		assertThat(body.get("name").asString()).isEqualTo("Desk");
	}

	@Test
	void unknownProductRequested() throws Exception {
		HttpResponse<String> response = send("GET", "/products/" + UUID.randomUUID(), null);

		assertProblem(response, 404);
	}

	// Requirement: List products

	@Test
	void productsListedNewestFirst() throws Exception {
		createProduct("First", "1.00");
		createProduct("Second", "2.00");
		createProduct("Third", "3.00");

		JsonNode body = json.readTree(send("GET", "/products", null).body());

		assertThat(names(body)).containsExactly("Third", "Second", "First");
		assertThat(body.get("page").get("totalElements").asLong()).isEqualTo(3);
	}

	@Test
	void pageSizeApplied() throws Exception {
		createProduct("First", "1.00");
		createProduct("Second", "2.00");
		createProduct("Third", "3.00");

		JsonNode body = json.readTree(send("GET", "/products?page=1&size=2", null).body());

		assertThat(names(body)).containsExactly("First");
		JsonNode page = body.get("page");
		assertThat(page.get("number").asLong()).isEqualTo(1);
		assertThat(page.get("size").asLong()).isEqualTo(2);
		assertThat(page.get("totalPages").asLong()).isEqualTo(2);
	}

	@Test
	void pageSizeCapped() throws Exception {
		JsonNode body = json.readTree(send("GET", "/products?size=500", null).body());

		assertThat(body.get("page").get("size").asLong()).isEqualTo(100);
	}

	@Test
	void productsFilteredByCategory() throws Exception {
		String lightingId = createCategory("Lighting");
		createProduct("Desk", "199.90");
		createProduct("Chair", "49.90");
		send("POST", "/products", productJson("Lamp", null, "19.90", lightingId));

		JsonNode body = json.readTree(send("GET", "/products?categoryId=" + categoryId, null).body());

		assertThat(names(body)).containsExactlyInAnyOrder("Desk", "Chair");
		assertThat(body.get("page").get("totalElements").asLong()).isEqualTo(2);
	}

	// Requirement: Update a product

	@Test
	void productUpdated() throws Exception {
		JsonNode created = json.readTree(send("POST", "/products", productJson("Desk", "Oak desk", "199.90")).body());
		String id = created.get("id").asString();

		String officeId = createCategory("Office");

		HttpResponse<String> response = send("PUT", "/products/" + id,
				productJson("Standing desk", null, "249.00", officeId));

		assertThat(response.statusCode()).isEqualTo(200);
		JsonNode body = json.readTree(response.body());
		assertThat(body.get("id").asString()).isEqualTo(id);
		assertThat(body.get("name").asString()).isEqualTo("Standing desk");
		assertThat(body.get("description").isNull()).isTrue();
		assertThat(body.get("price").decimalValue()).isEqualByComparingTo("249.00");
		assertThat(body.get("category").get("id").asString()).isEqualTo(officeId);
		assertThat(body.get("category").get("name").asString()).isEqualTo("Office");
		assertThat(instant(body, "createdAt")).isEqualTo(instant(created, "createdAt"));
		assertThat(instant(body, "updatedAt")).isAfter(instant(created, "createdAt"));
	}

	@Test
	void unknownProductUpdated() throws Exception {
		HttpResponse<String> response = send("PUT", "/products/" + UUID.randomUUID(), productJson("Desk", null, "1.00"));

		assertProblem(response, 404);
	}

	@Test
	void invalidUpdateRejected() throws Exception {
		String id = createProduct("Desk", "199.90");

		HttpResponse<String> response = send("PUT", "/products/" + id, productJson("Desk", null, "-5.00"));

		assertProblem(response, 400);
		JsonNode stored = json.readTree(send("GET", "/products/" + id, null).body());
		assertThat(stored.get("price").decimalValue()).isEqualByComparingTo("199.90");
	}

	@Test
	void updateToUnknownCategoryRejected() throws Exception {
		String id = createProduct("Desk", "199.90");

		HttpResponse<String> response = send("PUT", "/products/" + id,
				productJson("Desk", null, "199.90", UUID.randomUUID().toString()));

		assertProblem(response, 400);
		JsonNode stored = json.readTree(send("GET", "/products/" + id, null).body());
		assertThat(stored.get("category").get("id").asString()).isEqualTo(categoryId);
	}

	// Requirement: Soft-delete a product

	@Test
	void productDeleted() throws Exception {
		String id = createProduct("Desk", "199.90");

		HttpResponse<String> response = send("DELETE", "/products/" + id, null);

		assertThat(response.statusCode()).isEqualTo(204);
		Map<String, Object> row = jdbc.queryForMap(
				"SELECT is_deleted, deleted_at FROM product WHERE id = ?", UUID.fromString(id));
		assertThat(row.get("is_deleted")).isEqualTo(true);
		assertThat(row.get("deleted_at")).isNotNull();
	}

	@Test
	void deletedProductHidden() throws Exception {
		String id = createProduct("Desk", "199.90");
		createProduct("Chair", "49.90");
		send("DELETE", "/products/" + id, null);

		assertProblem(send("GET", "/products/" + id, null), 404);
		assertProblem(send("PUT", "/products/" + id, productJson("Desk", null, "1.00")), 404);
		assertThat(names(json.readTree(send("GET", "/products", null).body()))).containsExactly("Chair");
	}

	@Test
	void deletedProductDeletedAgain() throws Exception {
		String id = createProduct("Desk", "199.90");
		send("DELETE", "/products/" + id, null);

		HttpResponse<String> response = send("DELETE", "/products/" + id, null);

		assertProblem(response, 404);
	}

	private String createProduct(String name, String price) throws IOException, InterruptedException {
		HttpResponse<String> response = send("POST", "/products", productJson(name, null, price));
		assertThat(response.statusCode()).isEqualTo(201);
		return json.readTree(response.body()).get("id").asString();
	}

	private String createCategory(String name) throws IOException, InterruptedException {
		var node = json.createObjectNode();
		node.put("name", name);
		HttpResponse<String> response = send("POST", "/categories", node.toString());
		assertThat(response.statusCode()).isEqualTo(201);
		return json.readTree(response.body()).get("id").asString();
	}

	private String productJson(String name, String description, String price) {
		return productJson(name, description, price, categoryId);
	}

	private String productJson(String name, String description, String price, String categoryId) {
		var node = json.createObjectNode();
		node.put("name", name);
		node.put("description", description);
		node.put("price", new BigDecimal(price));
		node.put("categoryId", categoryId);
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

	private Integer productCount() {
		return jdbc.queryForObject("SELECT count(*) FROM product", Integer.class);
	}

	private static List<String> names(JsonNode page) {
		List<String> names = new ArrayList<>();
		page.get("content").forEach(product -> names.add(product.get("name").asString()));
		return names;
	}

	private static Instant instant(JsonNode node, String field) {
		return Instant.parse(node.get(field).asString());
	}

}
