package com.agrowmart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrowmart.entity.order.Order;
import com.agrowmart.entity.order.OrderStatusHistory;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
	void deleteByOrder(Order order);
	List<OrderStatusHistory> findByOrderOrderByChangedAtDesc(Order order);
}