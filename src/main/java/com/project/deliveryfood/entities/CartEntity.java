package com.project.deliveryfood.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Data
public class CartEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private UUID uuid = UUID.randomUUID();

    @Column(name = "total_sum", precision = 6, scale = 2)
    private BigDecimal totalSum;

    @OneToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    @ToString.Exclude
    private UserEntity user;


    @OneToMany(mappedBy = "cart", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    List<CartItemEntity> positions = new ArrayList<>();

    
    public void updateTotalSum(CartItemEntity item) {
        this.totalSum = item.getPriceAtAdded()
                .multiply(BigDecimal.valueOf(item.getTotal()))
                .add(totalSum);
    }
    
}
