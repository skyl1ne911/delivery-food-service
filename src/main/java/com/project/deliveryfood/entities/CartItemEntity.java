package com.project.deliveryfood.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;



@Entity
@Data
@NoArgsConstructor
public class CartItemEntity {
    public static final int EXPIRED_TIMER_PRICE = 2;

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "before_time")
    private LocalDateTime timeBeforeAdded;

    @Column(name = "price")
    private BigDecimal priceAtAdded;

    public int total;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private CartEntity cart;

    @ManyToOne(fetch = FetchType.LAZY)
    private MenuEntity menu;


    public CartItemEntity(BigDecimal priceAtAdded) {
        this.priceAtAdded = priceAtAdded;
    }

    @PrePersist
    protected void onCreate() {
        this.timeBeforeAdded = LocalDateTime.now().plusMinutes(2);
        this.total = 1;
    }

    public void addRelations(CartEntity cart, MenuEntity menu) {
        this.cart = cart;
        this.menu = menu;
    }

    public void updateTimer() {
        this.timeBeforeAdded = LocalDateTime.now().plusMinutes(EXPIRED_TIMER_PRICE);
    }

    public boolean isExpiredPrice() {
        return LocalDateTime.now().isBefore(timeBeforeAdded);
    }

}
