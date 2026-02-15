package com.project.deliveryfood.dto;


import com.project.deliveryfood.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;


@Data
public class UserResponse {
    private Instant registered;
    private Instant updated;

    private String email;
    private String username;
    private String avatar;

    private Role role;
    private BigDecimal balance;

    @Builder
    public UserResponse(Instant registered, Instant updated, String email, String username, String avatar, Role role, BigDecimal balance) {
        this.registered = registered;
        this.updated = updated;
        this.email = email;
        this.username = username;
        this.avatar = avatar;
        this.role = role;
        this.balance = balance;
    }
}
