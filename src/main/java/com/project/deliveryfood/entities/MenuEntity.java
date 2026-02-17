package com.project.deliveryfood.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.deliveryfood.dto.MenuDTO;
import com.project.deliveryfood.enums.MenuSize;
import jakarta.persistence.*;
import jdk.jfr.Description;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@FilterDef(
        name = "availableDishFilter",
        parameters = @ParamDef(name = "available", type = Boolean.class)
)
@Filter(name = "availableDishFilter", condition = "available = true")
public class MenuEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(unique = true, nullable = false)
    private UUID uuid;

    private String name;
    private Boolean available;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Description(value = "seconds")
    private int cookingTime;


    @Enumerated(EnumType.STRING)
    private MenuSize size;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private MenuEntity parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rest_id")
    @JsonIgnore
    private RestaurantEntity restaurant;


    @OneToMany(mappedBy = "menu", fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonIgnore
    List<CartItemEntity> positions = new ArrayList<>();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    List<MenuEntity> categories = new ArrayList<>();

    @OneToMany(mappedBy = "menu")
    List<OrderItemEntity> orderItems = new ArrayList<>();


    @PrePersist
    protected void onCreate() {
        this.available = true;
        this.uuid = UUID.randomUUID();
    }


    @Builder
    public MenuEntity(String name, BigDecimal price, int cookingTime, MenuSize size) {
        this.name = name;
        this.price = price;
        this.cookingTime = cookingTime;
        this.size = size;
    }

    public static MenuEntity fromRequest(MenuDTO dr) {
        return MenuEntity.builder()
                .name(dr.getName())
                .price(dr.getPrice())
                .cookingTime(dr.getCookingTime())
                .size(dr.getSize())
                .build();
    }

    public void addChild(MenuEntity child) {
        this.getCategories().add(child);
        child.setParent(this);
    }

}
