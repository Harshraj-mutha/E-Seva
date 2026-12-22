package com.app.order.service;

import java.time.LocalDate;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.order.clients.ProductClient;
import com.app.order.dto.OrderRequestDto;
import com.app.order.dto.ProductResponseDto;
import com.app.order.entity.Order;
import com.app.order.exception.InsufficientStockException;
import com.app.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class OrderService {
	
	private final OrderRepository orderRepo;
	
	private final ModelMapper modelMapper;
	
	private final ProductClient productClient;
	
	public String PlacedOrder(OrderRequestDto orderDto) {
		Order order = modelMapper.map(orderDto, Order.class);
		ProductResponseDto product = productClient.getProductById(order.getProductId());
		if(product.getQuantity() < orderDto.getQuantity()) {
			throw new InsufficientStockException("The available product quanity are" + product.getQuantity());
		}
		order.setCreateDtm(LocalDate.now());
		order.setCreateUser("Harsh");
		orderRepo.save(order);	
		log.info("Order {} placed for product {}, quantity {}", order.getOrderId(), order.getProductId(), order.getQuantity());
		return "Congratulation!! Your order is placed";
	}

}
