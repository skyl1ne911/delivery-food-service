package com.project.deliveryfood.controller;


import com.project.deliveryfood.dto.OrderResponse;
import com.project.deliveryfood.enums.OrderStatus;
import com.project.deliveryfood.repository.OrderRepository;
import com.project.deliveryfood.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {


    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;


    @PostMapping
    public ResponseEntity<String> create(@RequestParam UUID userId) {
        return ResponseEntity.status(201).body(orderService.makeOrder(userId).toString());
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok().body(orderService.getOrder(orderId));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(@RequestParam UUID userId) {
        return ResponseEntity.ok().body(orderService.findAllOrders(userId));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID orderId) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.status(204).build();
    }

    @GetMapping("/filter")
    public ResponseEntity<List<OrderResponse>> filterByStatus(@RequestParam OrderStatus status) {
        return ResponseEntity.status(201).body(
                orderRepository.filterByStatus(status).stream().map(OrderResponse::fromEntity).toList()
        );
    }

}
