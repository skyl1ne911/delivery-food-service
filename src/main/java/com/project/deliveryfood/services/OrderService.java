package com.project.deliveryfood.services;


import com.project.deliveryfood.dto.OrderResponse;
import com.project.deliveryfood.entities.*;
import com.project.deliveryfood.enums.OrderStatus;
import com.project.deliveryfood.repository.OrderRepository;
import com.project.deliveryfood.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.TemporalAccessor;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Transactional
    public UUID makeOrder(UUID userId) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        CartEntity cart = user.getCart();

        if (cart.getTotalSum().compareTo(BigDecimal.valueOf(300)) < 0) {
            throw new IllegalArgumentException("Total of the positions in order must be more than 3");
        }

        OrderEntity order = new OrderEntity();
        order.setUser(user);
        user.getOrders().add(order);

        Map<RestaurantEntity, List<OrderItemEntity>> itemsByRestaurant = cart.getPositions().stream()
                .collect(Collectors.groupingBy(item -> item.getMenu().getRestaurant(),
                        Collectors.mapping(OrderItemEntity::fromCartItem, Collectors.toList())
                ));

        List<OrderSubEntity> subOrders = itemsByRestaurant.entrySet().stream()
                .map(entry -> {
                    Integer maxTime = entry.getValue().stream().
                            map(item -> item.getMenu().getCookingTime())
                            .max(Comparator.naturalOrder())
                            .orElseThrow(() -> new IllegalArgumentException("Something wrong with OrderItemEntity"));


                    OrderSubEntity orderSub = this.createOrderSub(order, entry.getKey(), entry.getValue());
                    orderSub.setTimeDelivery(Instant.ofEpochSecond(maxTime));
                    return orderSub;
                })
                .toList();

        order.setSubOrders(subOrders);

        BigDecimal totalSum = subOrders.stream()
                .map(OrderSubEntity::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalPrice(totalSum);
        return orderRepository.save(order).getUuid();
    }

    public OrderResponse getOrder(UUID orderId) {
        OrderEntity order = orderRepository.findWithSubOrdersByUuid(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));
        return OrderResponse.fromEntity(order);
    }

    public List<OrderResponse> findAllOrders(UUID userId) {
        UserEntity user = userRepository.findWithOrdersByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return user.getOrders().stream()
                .map(OrderResponse::fromEntity).toList();
    }



    public void deleteOrder(UUID orderId) {
        int resFromDB = orderRepository.deleteByUuidAndStatusNotCancelled(orderId);

        if (resFromDB == 0) {
            throw new IllegalArgumentException("Cannot delete an order that is already CANCELLED or order not found");
        }
    }

    private OrderSubEntity createOrderSub(OrderEntity order, RestaurantEntity restaurant, List<OrderItemEntity> values) {
        OrderSubEntity orderSub = new OrderSubEntity();
        orderSub.setOrder(order);
        orderSub.setRestaurant(restaurant);
        orderSub.setStatus(OrderStatus.READY);
        orderSub.setItems(values);

        values.forEach(item -> item.setSubOrder(orderSub));

        BigDecimal totalPrice = values.stream().map(item ->
                item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getTotal())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        orderSub.setPrice(totalPrice);

        return orderSub;
    }

}
