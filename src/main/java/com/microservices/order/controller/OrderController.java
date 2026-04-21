package com.microservices.order.controller;

import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microservices.order.model.Order;
import com.microservices.order.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {
    
    private final OrderService orderService;
    private final RabbitTemplate rabbitTemplate;
    
    @Value("${broker.queue.processing.name}")
    private String routingKey;

    public OrderController(OrderService orderService, RabbitTemplate rabbitTemplate) {
        this.orderService = orderService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping
    public String createOrder(@RequestBody Order order) {
         Order orderCreated = orderService.createOrder(order);
         rabbitTemplate.convertAndSend("",routingKey, orderCreated.toString());
         return "Order saved and sent to processing" + orderCreated.getDescription();
    }

    @GetMapping
    public List<Order> listOrders() {
        return orderService.listOrders();
    }
}
