package com.project.deliveryfood.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class RestaurantRequest {
    @Schema(description = "name of restaurant", example = "claude monet")
    private String name;

    @Schema(description = "email of restaurant", example = "claudemonet@mail")
    private String email;

    @Schema(description = "phone of restaurant", example = "81234567890")
    private String phone;

    @Schema(description = "address of restaurant", example = "pr. kolotoshkina 91")
    private String address;

    @Schema(description = "kitchen of restaurant", example = "france")
    private String kitchen;

    @Schema(example = "4.3")
    @DecimalMin(value = "1.0", inclusive = false, message = "Rating must be greater than 1")
    @DecimalMax(value = "5.0", message = "Rating must be 5.0 or less")
    @NotNull
    private BigDecimal rating;

    @Builder
    public RestaurantRequest(String name, String email, String phone, String kitchen, BigDecimal rating, String address) {
        this.name = name.toLowerCase();
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.kitchen = kitchen.toLowerCase();
        this.rating = rating;
    }
}
