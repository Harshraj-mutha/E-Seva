package com.app.order.dto;

import java.time.LocalDate;

import com.app.order.entity.Order;

public record OrderResponseDto(int orderId, int productId, int quantity, LocalDate createDtm) {

	public static OrderResponseDto from(Order order) {
		return new OrderResponseDto(order.getOrderId(), order.getProductId(), order.getQuantity(),
				order.getCreateDtm());
	}
}
