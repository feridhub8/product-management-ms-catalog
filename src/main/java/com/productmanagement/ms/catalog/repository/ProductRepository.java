package com.productmanagement.ms.catalog.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;

import com.productmanagement.ms.catalog.entity.Product;

/**
 * Lists load each product's category in the same query ({@code @EntityGraph}). Derived queries
 * only see active products, because of {@code @SQLRestriction} on {@link Product}.
 */
public interface ProductRepository extends BaseRepository<Product> {

	@Override
	@EntityGraph(attributePaths = "category")
	Page<Product> findAll(Pageable pageable);

	@EntityGraph(attributePaths = "category")
	Page<Product> findByCategoryId(UUID categoryId, Pageable pageable);

	boolean existsByCategoryId(UUID categoryId);

}
