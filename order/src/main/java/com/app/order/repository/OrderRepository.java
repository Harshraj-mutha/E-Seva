package com.app.order.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.order.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

	List<Order> findByUserIdOrderByOrderIdDesc(int userId);

	/** Finds an order only if it belongs to the given user. */
	Optional<Order> findByOrderIdAndUserId(int orderId, int userId);

}
