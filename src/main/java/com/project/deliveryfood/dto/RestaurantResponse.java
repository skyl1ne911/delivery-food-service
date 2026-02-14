package com.project.deliveryfood.dto;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class RestaurantResponse {
    private UUID uuid;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String kitchen;
    private BigDecimal rating;

    @Builder
    public RestaurantResponse(UUID uuid, String name, String email, String phone, String kitchen, BigDecimal rating, String address) {
        this.name = name.toLowerCase();
        this.uuid = uuid;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.kitchen = kitchen.toLowerCase();
        this.rating = rating;
    }
}
