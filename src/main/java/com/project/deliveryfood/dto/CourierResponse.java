package com.project.deliveryfood.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class CourierResponse {
    private UUID orderId;
    private String name;
    private BigDecimal rating;
    private Boolean isAvailable;
    private List<OrderResponse> orders;
}
