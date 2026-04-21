package com.microservices.order.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.microservices.order.model.Order;
import com.microservices.order.model.OrderItem;
import com.microservices.order.repository.OrderRepository;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order createOrder(Order order) {
    if (order.getItems() != null) {
        for (OrderItem item : order.getItems()) {
            item.setOrder(order);
        }
    }
    return orderRepository.save(order);
}

    public List<Order> listOrders(){
        return orderRepository.findAll();
    }
}
