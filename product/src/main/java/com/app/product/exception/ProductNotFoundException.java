package com.app.product.exception;

/** Thrown when a requested product does not exist (gives 404). */
public class ProductNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ProductNotFoundException(String message) {
		super(message);
	}

}
