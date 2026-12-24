package com.app.order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.order.dto.OrderRequestDto;
import com.app.order.dto.OrderResponseDto;
import com.app.order.security.AuthUser;
import com.app.order.service.OrderService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/order")
@AllArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	public ResponseEntity<String> placeOrder(@AuthenticationPrincipal AuthUser user,
			@Valid @RequestBody OrderRequestDto orderDto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(orderService.PlacedOrder(orderDto, user));
	}

	/** The logged-in user's orders, newest first. */
	@GetMapping
	public List<OrderResponseDto> myOrders(@AuthenticationPrincipal AuthUser user) {
		return orderService.getOrdersForUser(user.id());
	}

	/** One of the logged-in user's orders; 404 if it does not exist or belongs to someone else. */
	@GetMapping("/{orderId}")
	public OrderResponseDto myOrder(@AuthenticationPrincipal AuthUser user, @PathVariable int orderId) {
		return orderService.getOrderForUser(orderId, user.id());
	}
}
