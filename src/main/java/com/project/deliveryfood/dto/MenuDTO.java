package com.project.deliveryfood.dto;


import com.project.deliveryfood.enums.MenuSize;
import jakarta.validation.constraints.DecimalMin;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
public class MenuDTO {
    private UUID restId;
    private UUID uuid;
    private MenuSize size;
    private String name;

    @DecimalMin(value = "0", inclusive = false, message = "Price can't be less than 0")
    private BigDecimal price;

    // In seconds
    private int cookingTime;

    @Builder
    public MenuDTO(UUID restId, MenuSize size, String name, BigDecimal price, int cookingTime, UUID uuid) {
        this.restId = restId;
        this.uuid = uuid;
        this.size = size;
        this.name = name;
        this.price = price;
        this.cookingTime = cookingTime;
    }

}
