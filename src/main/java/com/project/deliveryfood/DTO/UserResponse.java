package com.project.deliveryfood.DTO;


import com.project.deliveryfood.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;


@Data
public class UserResponse {
    private Instant registered;
    private Instant updated;

    private String email;
    private String username;
    private String avatar;

    private Role role;
    private int balance;

    @Builder
    public UserResponse(Instant registered, Instant updated, String email, String username, String avatar, Role role, int balance) {
        this.registered = registered;
        this.updated = updated;
        this.email = email;
        this.username = username;
        this.avatar = avatar;
        this.role = role;
        this.balance = balance;
    }
}
