package com.project.deliveryfood.services;


import com.project.deliveryfood.dto.CourierResponse;
import com.project.deliveryfood.dto.GPSLocation;
import com.project.deliveryfood.dto.OrderResponse;
import com.project.deliveryfood.entities.*;
import com.project.deliveryfood.enums.OrderStatus;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.enums.UserStatus;
import com.project.deliveryfood.repository.CourierRepository;
import com.project.deliveryfood.repository.OrderSubRepository;
import com.project.deliveryfood.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.random.RandomGenerator;

@Service
public class CourierService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private OrderSubRepository orderSubRepository;

    @Transactional
    public UUID courierRegistration(UUID userId) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found. To register a courier, you must first register a user"));

        if (user.getRole().equals(Role.COURIER)) throw new IllegalArgumentException("User is already a courier");

        user.addSnapshot(user.makeSnapshot());
        user.setRole(Role.COURIER);

        CourierEntity courier = new CourierEntity();
        courier.setMain(user);
        user.setCourier(courier);

        return courierRepository.save(courier).getUuid();
    }


    @Transactional
    public CourierResponse setOrderForCourier(UUID courierId, UUID orderId) {
        CourierEntity courier = courierRepository.findByUuid(courierId)
                .orElseThrow(() -> new EntityNotFoundException("Courier not found"));

        if (!courier.getIsAvailable())
            throw new IllegalArgumentException("Courier is not available right now. Try again later");


        long activeOrdersCount = courier.getOrders().stream().filter(item ->
            item.getStatus() == OrderStatus.READY || item.getStatus() == OrderStatus.NEW).count();

        if (activeOrdersCount >= CourierEntity.MAX_ORDERS) {
            courier.setIsAvailable(false);
            throw new IllegalStateException("Courier has reached the maximum limit of orders");
        }


        OrderSubEntity orderSub = orderSubRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        orderSub.setCourier(courier);
        courier.getOrders().add(orderSub);
        orderSub.setStatus(OrderStatus.CONFIRMED);

        if (activeOrdersCount + 1 >= CourierEntity.MAX_ORDERS) courier.setIsAvailable(false);

        return toResponse(courier, orderId);
    }


    public List<OrderResponse> getActiveOrders(UUID courierId) {
        CourierEntity courier = courierRepository.findByUuid(courierId)
                .orElseThrow();

        return courier.getOrders().stream()
                .filter(sub -> sub.getStatus() == OrderStatus.CONFIRMED)
                .map(OrderResponse::fromSubEntity).toList();

    }


    @Transactional
    public UserStatus changeStatus(UUID courierId) {
        CourierEntity courier = courierRepository.findByUuid(courierId)
                .orElseThrow();

        UserStatus newStatus = (courier.getStatus() == UserStatus.ONLINE)
                ? UserStatus.OFFLINE
                : UserStatus.ONLINE;

        courier.setStatus(newStatus);
        return newStatus;
    }

    public GPSLocation updateLocation() {
        Random random = new Random();

        double lat = random.nextDouble(10000);
        double lon = random.nextDouble(10000);

        return new GPSLocation(lat, lon);
    }


    public static CourierResponse toResponse(CourierEntity courier, UUID orderId) {
        return CourierResponse.builder()
                .name(courier.getUsername())
                .rating(courier.getRating())
                .orderId(orderId)
                .build();
    }

    public static CourierResponse toResponse(CourierEntity courier) {
        return CourierResponse.builder()
                .name(courier.getUsername())
                .rating(courier.getRating())
                .build();
    }

}
