package com.productmanagement.ms.catalog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.productmanagement.ms.catalog.dto.CategoryRequest;
import com.productmanagement.ms.catalog.dto.CategoryResponse;
import com.productmanagement.ms.catalog.dto.CategorySummaryResponse;
import com.productmanagement.ms.catalog.entity.Category;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "deleted", ignore = true)
	@Mapping(target = "deletedAt", ignore = true)
	Category toEntity(CategoryRequest request);

	CategoryResponse toResponse(Category category);

	CategorySummaryResponse toSummary(Category category);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "deleted", ignore = true)
	@Mapping(target = "deletedAt", ignore = true)
	void updateEntity(CategoryRequest request, @MappingTarget Category category);

}
