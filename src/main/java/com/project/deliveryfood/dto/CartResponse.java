package com.project.deliveryfood.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {
    private String name;
    private int totalUnits;
    private BigDecimal totalPrice;
}
