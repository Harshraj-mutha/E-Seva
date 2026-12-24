package com.app.order.exception;

/** Thrown when an order does not exist or belongs to another user (both give 404). */
public class OrderNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public OrderNotFoundException(int orderId) {
		super("Order " + orderId + " not found");
	}

}
