package com.productmanagement.ms.catalog.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.productmanagement.ms.catalog.dto.ProductRequest;
import com.productmanagement.ms.catalog.dto.ProductResponse;
import com.productmanagement.ms.catalog.entity.Product;

class ProductMapperTests {

	private final ProductMapper mapper = Mappers.getMapper(ProductMapper.class);

	@Test
	void mapsRequestToNewEntity() {
		Product product = mapper.toEntity(request("Desk", "Oak desk", "199.90"));

		assertThat(product.getId()).isNull();
		assertThat(product.getName()).isEqualTo("Desk");
		assertThat(product.getDescription()).isEqualTo("Oak desk");
		assertThat(product.getPrice()).isEqualByComparingTo("199.90");
		assertThat(product.getCreatedAt()).isNull();
		assertThat(product.getUpdatedAt()).isNull();
	}

	@Test
	void mapsEntityToResponse() {
		Product product = existingProduct();

		ProductResponse response = mapper.toResponse(product);

		assertThat(response.getId()).isEqualTo(product.getId());
		assertThat(response.getName()).isEqualTo("Desk");
		assertThat(response.getDescription()).isEqualTo("Oak desk");
		assertThat(response.getPrice()).isEqualByComparingTo("199.90");
		assertThat(response.getCreatedAt()).isEqualTo(product.getCreatedAt());
		assertThat(response.getUpdatedAt()).isEqualTo(product.getUpdatedAt());
	}

	@Test
	void updateReplacesEditableFieldsAndKeepsIdentity() {
		Product product = existingProduct();
		UUID id = product.getId();
		Instant createdAt = product.getCreatedAt();

		mapper.updateEntity(request("Standing desk", null, "249.00"), product);

		assertThat(product.getId()).isEqualTo(id);
		assertThat(product.getCreatedAt()).isEqualTo(createdAt);
		assertThat(product.getName()).isEqualTo("Standing desk");
		assertThat(product.getDescription()).isNull();
		assertThat(product.getPrice()).isEqualByComparingTo("249.00");
	}

	private static ProductRequest request(String name, String description, String price) {
		ProductRequest request = new ProductRequest();
		request.setName(name);
		request.setDescription(description);
		request.setPrice(new BigDecimal(price));
		return request;
	}

	private static Product existingProduct() {
		Product product = new Product();
		product.setId(UUID.randomUUID());
		product.setName("Desk");
		product.setDescription("Oak desk");
		product.setPrice(new BigDecimal("199.90"));
		product.setCreatedAt(Instant.parse("2026-01-01T10:00:00Z"));
		product.setUpdatedAt(Instant.parse("2026-01-02T10:00:00Z"));
		return product;
	}

}
