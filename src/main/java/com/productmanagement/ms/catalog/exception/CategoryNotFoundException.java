package com.productmanagement.ms.catalog.exception;

import java.util.UUID;

/** A category addressed by the URL does not exist (404). */
public class CategoryNotFoundException extends RuntimeException {

	public CategoryNotFoundException(UUID id) {
		super("Category " + id + " not found");
	}

}
