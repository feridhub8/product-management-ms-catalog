package com.productmanagement.ms.catalog.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import com.productmanagement.ms.catalog.entity.BaseEntity;

/**
 * Base for every repository. Entities are never removed: {@link #softDelete} marks the row
 * as deleted, and each entity's {@code @SQLRestriction("is_deleted = false")} hides it from
 * all queries. Do not call the inherited {@code delete} methods; they remove the row.
 */
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity> extends JpaRepository<T, UUID> {

	default void softDelete(T entity) {
		entity.setDeleted(true);
		entity.setDeletedAt(Instant.now());
		save(entity);
	}

}
