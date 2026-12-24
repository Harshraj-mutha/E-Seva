package com.app.order.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.order.clients.ProductClient;
import com.app.order.dto.OrderRequestDto;
import com.app.order.dto.OrderResponseDto;
import com.app.order.dto.ProductResponseDto;
import com.app.order.entity.Order;
import com.app.order.exception.InsufficientStockException;
import com.app.order.exception.OrderNotFoundException;
import com.app.order.repository.OrderRepository;
import com.app.order.security.AuthUser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class OrderService {

	private final OrderRepository orderRepo;

	private final ProductClient productClient;

	public String PlacedOrder(OrderRequestDto orderDto, AuthUser user) {
		ProductResponseDto product = productClient.getProductById(orderDto.getProductId());
		if(product.getQuantity() < orderDto.getQuantity()) {
			throw new InsufficientStockException("The available product quanity are" + product.getQuantity());
		}
		// Fields are set explicitly: ModelMapper used to copy productId into orderId, which made
		// a second order for the same product overwrite the first one.
		Order order = new Order();
		order.setProductId(orderDto.getProductId());
		order.setQuantity(orderDto.getQuantity());
		order.setUserId(user.id());
		order.setCreateUser(user.email());
		order.setCreateDtm(LocalDate.now());
		orderRepo.save(order);
		log.info("Order {} placed by user {} for product {}, quantity {}", order.getOrderId(), user.id(),
				order.getProductId(), order.getQuantity());
		return "Congratulation!! Your order is placed";
	}

	@Transactional(readOnly = true)
	public List<OrderResponseDto> getOrdersForUser(int userId) {
		return orderRepo.findByUserIdOrderByOrderIdDesc(userId).stream().map(OrderResponseDto::from).toList();
	}

	/** Returns the order only if it belongs to the user; another user's order is reported as not found. */
	@Transactional(readOnly = true)
	public OrderResponseDto getOrderForUser(int orderId, int userId) {
		return orderRepo.findByOrderIdAndUserId(orderId, userId)
				.map(OrderResponseDto::from)
				.orElseThrow(() -> new OrderNotFoundException(orderId));
	}

}
