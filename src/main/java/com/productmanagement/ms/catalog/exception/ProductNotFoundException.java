package com.productmanagement.ms.catalog.exception;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {

	public ProductNotFoundException(UUID id) {
		super("Product " + id + " not found");
	}

}
