package com.project.deliveryfood.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


@Entity
@Data
@NoArgsConstructor
public class OrderItemEntity {

    @Id
    private UUID uuid = UUID.randomUUID();

    private Instant purchaseAtTime;
    private BigDecimal priceAtPurchase;
    private int total;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private OrderSubEntity subOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    private MenuEntity menu;


    @Builder
    public OrderItemEntity(BigDecimal priceAtPurchase, MenuEntity menu, int total) {
        this.priceAtPurchase = priceAtPurchase;
        this.menu = menu;
        this.total = total;
    }

    public static OrderItemEntity fromCartItem(CartItemEntity itemEntity) {
        return OrderItemEntity.builder()
                .menu(itemEntity.getMenu())
                .priceAtPurchase(itemEntity.getPriceAtAdded())
                .total(itemEntity.getTotal())
                .build();
    }


}
