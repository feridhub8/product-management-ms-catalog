package com.productmanagement.ms.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiDocsDefaultProfileTests extends PostgresTestSupport {

	private final HttpClient client = HttpClient.newBuilder()
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();

	@LocalServerPort
	private int port;

	@Test
	void openApiDocumentIsNotServed() throws IOException, InterruptedException {
		assertThat(get("/v3/api-docs").statusCode()).isEqualTo(404);
	}

	@Test
	void swaggerUiIsNotServed() throws IOException, InterruptedException {
		assertThat(get("/swagger-ui.html").statusCode()).isEqualTo(404);
	}

	private HttpResponse<String> get(String path) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
		return client.send(request, HttpResponse.BodyHandlers.ofString());
	}

}
