package com.project.deliveryfood.controller;


import com.project.deliveryfood.dto.CourierResponse;
import com.project.deliveryfood.dto.OrderResponse;
import com.project.deliveryfood.enums.UserStatus;
import com.project.deliveryfood.repository.CourierRepository;
import com.project.deliveryfood.services.CourierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/couriers")
public class CourierController {


    @Autowired
    private CourierService courierService;

    @Autowired
    private CourierRepository courierRepository;

    @PostMapping
    public ResponseEntity<UUID> register(@RequestParam UUID userId) {
        return ResponseEntity.status(201).body(courierService.courierRegistration(userId));
    }

    @GetMapping
    public ResponseEntity<List<CourierResponse>> getCouriers() {
        List<CourierResponse> couriers = courierRepository.findAll().stream().map(CourierService::toResponse).toList();
        return ResponseEntity.status(201).body(couriers);
   }

    @PatchMapping("/{courierId}/assign")
    public ResponseEntity<CourierResponse> setOrder(@PathVariable UUID courierId, @RequestParam UUID orderId) {
        return ResponseEntity.status(201).body(courierService.setOrderForCourier(courierId, orderId));
    }

    @GetMapping("/{courierId}/orders")
    public ResponseEntity<List<OrderResponse>> activeOrders(@PathVariable UUID courierId) {
        return ResponseEntity.status(201).body(courierService.getActiveOrders(courierId));
    }


    @PatchMapping("/{courierId}/status")
    public ResponseEntity<UserStatus> changeStatus(@PathVariable UUID courierId) {
        return ResponseEntity.status(201).body(courierService.changeStatus(courierId));
    }

}
