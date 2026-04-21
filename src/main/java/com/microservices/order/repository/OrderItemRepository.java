package com.microservices.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microservices.order.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
}
