package com.productmanagement.ms.catalog.exception;

/** Another active category already has this name, ignoring letter case (409). */
public class CategoryNameTakenException extends RuntimeException {

	public CategoryNameTakenException(String name) {
		super("Category name " + name + " is already taken");
	}

}
