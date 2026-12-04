package com.productmanagement.ms.catalog.repository;

import java.util.UUID;

import com.productmanagement.ms.catalog.entity.Category;

/** Derived queries only see active categories, because of {@code @SQLRestriction} on {@link Category}. */
public interface CategoryRepository extends BaseRepository<Category> {

	boolean existsByNameIgnoreCase(String name);

	boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

}
