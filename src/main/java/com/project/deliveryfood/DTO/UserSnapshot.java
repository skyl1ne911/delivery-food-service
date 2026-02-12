package com.project.deliveryfood.DTO;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.user.UserEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.catalina.User;

import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
public class UserSnapshot {
    private long version;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false)
    private UUID uuid;

    @Column(name = "updated")
    private Instant updatedAt;

    private String email;
    private String username;
    private String avatar;
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private Boolean status;

    private int balance;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private UserEntity user;


    @Builder
    public UserSnapshot(long version, long userId, UUID uuid, Instant updatedAt, String email, String username, String avatar, String password, Role role, Boolean status, int balance, UserEntity user) {
        this.version = version;
        this.uuid = uuid;
        this.updatedAt = updatedAt;
        this.email = email;
        this.username = username;
        this.avatar = avatar;
        this.password = password;
        this.role = role;
        this.status = status;
        this.balance = balance;
        this.user = user;
    }
}
