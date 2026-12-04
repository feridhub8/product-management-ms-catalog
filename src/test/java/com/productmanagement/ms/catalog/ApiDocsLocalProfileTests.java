package com.productmanagement.ms.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class ApiDocsLocalProfileTests extends PostgresTestSupport {

	private final HttpClient client = HttpClient.newBuilder()
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();

	private final JsonMapper json = JsonMapper.builder().build();

	@LocalServerPort
	private int port;

	@Test
	void openApiDocumentIsServed() throws IOException, InterruptedException {
		HttpResponse<String> response = get("/v3/api-docs");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(
				contentType -> assertThat(contentType).startsWith("application/json"));
		assertThat(response.body()).contains("\"openapi\"");
	}

	@Test
	void bearerSchemeDeclared() throws IOException, InterruptedException {
		JsonNode scheme = apiDocs().path("components").path("securitySchemes").path("bearerAuth");

		assertThat(scheme.path("type").asString()).isEqualTo("http");
		assertThat(scheme.path("scheme").asString()).isEqualTo("bearer");
		assertThat(scheme.path("bearerFormat").asString()).isEqualTo("JWT");
	}

	@Test
	void bearerSchemeAppliedToEveryOperation() throws IOException, InterruptedException {
		List<String> names = new ArrayList<>();
		for (JsonNode requirement : apiDocs().path("security")) {
			names.addAll(requirement.propertyNames());
		}

		assertThat(names).contains("bearerAuth");
	}

	@Test
	void tokenKeptAcrossReloads() throws IOException, InterruptedException {
		JsonNode config = json.readTree(get("/v3/api-docs/swagger-config").body());

		assertThat(config.path("persistAuthorization").asBoolean()).isTrue();
	}

	@Test
	void pagingParametersDocumented() throws IOException, InterruptedException {
		JsonNode parameters = apiDocs().path("paths").path("/products").path("get").path("parameters");
		List<String> queryParameters = new ArrayList<>();
		for (JsonNode parameter : parameters) {
			assertThat(parameter.path("required").asBoolean(false)).isFalse();
			if ("query".equals(parameter.path("in").asString())) {
				queryParameters.add(parameter.path("name").asString());
			}
		}

		assertThat(queryParameters).contains("page", "size", "sort").doesNotContain("pageable");
	}

	private JsonNode apiDocs() throws IOException, InterruptedException {
		return json.readTree(get("/v3/api-docs").body());
	}

	private HttpResponse<String> get(String path) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
		return client.send(request, HttpResponse.BodyHandlers.ofString());
	}

}
