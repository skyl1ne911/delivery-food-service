package com.project.deliveryfood.entities;


import com.project.deliveryfood.dto.RestaurantRequest;
import com.project.deliveryfood.enums.RestaurantStatus;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;


@Entity
@Data
@NoArgsConstructor
@FilterDef(
        name = "activeStatusFilter",
        parameters = @ParamDef(name = "status", type = RestaurantStatus.class)
)
@Filter(name = "activeStatusFilter", condition = "status = 'OPEN'")
public class RestaurantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private UUID uuid;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String address;

    @Column(unique = true, nullable = false)
    private String phone;

    @Column(precision = 2, scale = 1)
    private BigDecimal rating;

    private Instant createdAt;
    private Instant updatedAt;

    private String kitchen;

    @Enumerated(EnumType.STRING)
    private RestaurantStatus status;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    List<MenuEntity> positions = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    List<OrderSubEntity> orders = new ArrayList<>();


    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.uuid = UUID.randomUUID();
        this.status = RestaurantStatus.OPEN;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    @Builder
    public RestaurantEntity(RestaurantStatus status, String kitchen, BigDecimal rating, String phone, String name, String email, String address) {
        this.status = status;
        this.kitchen = kitchen;
        this.rating = rating;
        this.phone = phone;
        this.name = name;
        this.email = email;
        this.address = address;
    }

    public RestaurantEntity fromRequest(RestaurantRequest rq) {
        this.kitchen = rq.getKitchen();
        this.rating = rq.getRating();
        this.phone = rq.getPhone();
        this.name = rq.getName();
        this.email = rq.getEmail();
        this.address = rq.getAddress();
        return this;
    }

    public RestaurantEntity update(RestaurantRequest rq) {
        this.kitchen = rq.getKitchen();
        this.rating = rq.getRating();
        this.phone = rq.getPhone();
        this.name = rq.getName();
        this.email = rq.getEmail();
        this.address = rq.getAddress();
        return this;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RestaurantEntity rest)) return false;
        return Objects.equals(this.uuid, rest.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }

}
