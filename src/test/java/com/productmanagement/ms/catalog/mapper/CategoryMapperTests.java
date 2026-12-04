package com.productmanagement.ms.catalog.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.productmanagement.ms.catalog.dto.CategoryRequest;
import com.productmanagement.ms.catalog.dto.CategoryResponse;
import com.productmanagement.ms.catalog.dto.CategorySummaryResponse;
import com.productmanagement.ms.catalog.entity.Category;

class CategoryMapperTests {

	private final CategoryMapper mapper = Mappers.getMapper(CategoryMapper.class);

	@Test
	void mapsRequestToNewEntity() {
		Category category = mapper.toEntity(request("Phones", "Mobile phones"));

		assertThat(category.getId()).isNull();
		assertThat(category.getName()).isEqualTo("Phones");
		assertThat(category.getDescription()).isEqualTo("Mobile phones");
		assertThat(category.getCreatedAt()).isNull();
		assertThat(category.isDeleted()).isFalse();
	}

	@Test
	void mapsEntityToResponse() {
		Category category = existingCategory();

		CategoryResponse response = mapper.toResponse(category);

		assertThat(response.getId()).isEqualTo(category.getId());
		assertThat(response.getName()).isEqualTo("Phones");
		assertThat(response.getDescription()).isEqualTo("Mobile phones");
		assertThat(response.getCreatedAt()).isEqualTo(category.getCreatedAt());
		assertThat(response.getUpdatedAt()).isEqualTo(category.getUpdatedAt());
	}

	@Test
	void mapsEntityToSummary() {
		Category category = existingCategory();

		CategorySummaryResponse summary = mapper.toSummary(category);

		assertThat(summary.getId()).isEqualTo(category.getId());
		assertThat(summary.getName()).isEqualTo("Phones");
	}

	@Test
	void updateReplacesEditableFieldsAndKeepsIdentity() {
		Category category = existingCategory();
		UUID id = category.getId();
		Instant createdAt = category.getCreatedAt();

		mapper.updateEntity(request("Smartphones", null), category);

		assertThat(category.getId()).isEqualTo(id);
		assertThat(category.getCreatedAt()).isEqualTo(createdAt);
		assertThat(category.getName()).isEqualTo("Smartphones");
		assertThat(category.getDescription()).isNull();
	}

	private static CategoryRequest request(String name, String description) {
		CategoryRequest request = new CategoryRequest();
		request.setName(name);
		request.setDescription(description);
		return request;
	}

	private static Category existingCategory() {
		Category category = new Category();
		category.setId(UUID.randomUUID());
		category.setName("Phones");
		category.setDescription("Mobile phones");
		category.setCreatedAt(Instant.parse("2026-01-01T10:00:00Z"));
		category.setUpdatedAt(Instant.parse("2026-01-02T10:00:00Z"));
		return category;
	}

}
