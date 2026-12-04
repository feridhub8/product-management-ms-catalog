package com.productmanagement.ms.catalog.exception;

import java.util.UUID;

/** The category still has active products and cannot be deleted (409). */
public class CategoryInUseException extends RuntimeException {

	public CategoryInUseException(UUID id) {
		super("Category " + id + " still has products");
	}

}
