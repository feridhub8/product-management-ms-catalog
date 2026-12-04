package com.productmanagement.ms.catalog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Returns every error as a ProblemDetail (RFC 9457). The base class covers validation,
 * malformed bodies and malformed path variables with 400.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler({ ProductNotFoundException.class, CategoryNotFoundException.class })
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ProblemDetail handleNotFound(RuntimeException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(InvalidCategoryException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ProblemDetail handleInvalidCategory(InvalidCategoryException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler({ CategoryNameTakenException.class, CategoryInUseException.class })
	@ResponseStatus(HttpStatus.CONFLICT)
	public ProblemDetail handleConflict(RuntimeException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
	}

}
