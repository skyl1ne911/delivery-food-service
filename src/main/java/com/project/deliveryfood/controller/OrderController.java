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
    public ResponseEntity<String> create(@RequestParam UUID userID) {
        return ResponseEntity.status(201).body(orderService.makeOrder(userID).toString());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable UUID id) {
        return ResponseEntity.ok().body(orderService.getOrder(id));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(@RequestParam UUID userID) {
        return ResponseEntity.ok().body(orderService.findAllOrders(userID));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {
        orderService.deleteOrder(id);
        return ResponseEntity.status(204).build();
    }

    @GetMapping("/filter")
    public ResponseEntity<List<OrderResponse>> filterByStatus(@RequestParam OrderStatus status) {
        return ResponseEntity.status(201).body(
                orderRepository.filterByStatus(status).stream().map(OrderResponse::fromEntity).toList()
        );
    }

}
