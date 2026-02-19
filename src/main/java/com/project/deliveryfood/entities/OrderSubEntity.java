package com.project.deliveryfood.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.project.deliveryfood.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
public class OrderSubEntity {

    @Id
    private UUID id = UUID.randomUUID();

    @Column(name = "delivery_time")
    private Instant timeDelivery;

    private BigDecimal price;

    @Enumerated(EnumType.ORDINAL)
    private OrderStatus status;

    @ManyToOne
    private RestaurantEntity restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private OrderEntity order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "courier_id")
    private CourierEntity courier;

    @OneToMany(mappedBy = "subOrder", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    List<OrderItemEntity> items = new ArrayList<>();
}
