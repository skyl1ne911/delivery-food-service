package com.project.deliveryfood.dto;


import com.project.deliveryfood.entities.OrderEntity;
import com.project.deliveryfood.entities.OrderSubEntity;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Data
@NoArgsConstructor
public class OrderResponse {
    private UUID orderID;
    private BigDecimal totalPrice;
    private Instant timeDelivery;
    private int totalPositions;

    private List<OrderResponse> subOrders = new ArrayList<>();

    @Builder
    public OrderResponse(UUID orderID, BigDecimal totalPrice, Instant timeDelivery, int totalPositions, List<OrderResponse> subOrders) {
        this.orderID = orderID;
        this.totalPrice = totalPrice;
        this.timeDelivery = timeDelivery;
        this.totalPositions = totalPositions;
        this.subOrders = subOrders;
    }

    public static OrderResponse fromEntity(OrderEntity order) {
        List<OrderResponse> subOrdersResponse = Optional.ofNullable(order.getSubOrders())
                .orElseGet(Collections::emptyList)
                .stream().map(OrderResponse::fromSubEntity)
                .toList();

        return OrderResponse.builder()
                .totalPositions(order.getSubOrders().size())
                .totalPrice(order.getTotalPrice())
                .subOrders(subOrdersResponse)
                .timeDelivery(order.getTimeDelivery())
                .orderID(order.getUuid())
                .build();
    }
    public static OrderResponse fromSubEntity(OrderSubEntity order) {
        return OrderResponse.builder()
                .totalPrice(order.getPrice())
                .timeDelivery(order.getTimeDelivery())
                .orderID(order.getId())
                .build();
    }

}
