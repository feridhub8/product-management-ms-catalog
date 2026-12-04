package com.productmanagement.ms.catalog.exception;

import java.util.UUID;

/** A product request refers to a category that does not exist (400): the body is wrong, not the URL. */
public class InvalidCategoryException extends RuntimeException {

	public InvalidCategoryException(UUID id) {
		super("Category " + id + " not found");
	}

}
