package com.project.deliveryfood.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Data
public class UserSnapshotEntity {
    @Setter(value = AccessLevel.NONE)
    private long version;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(unique = true, nullable = false, updatable = false)
    private UUID uuid;

    @Column(name = "updated")
    private Instant updatedAt;

    private String email;
    private String username;
    private String avatar;
    private String password;

    @DecimalMin(value = "0", inclusive = false, message = "balance must be greater than 0")
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    @ToString.Exclude
    private UserEntity parent;


    @PrePersist
    protected void onCreated() {
        this.uuid = UUID.randomUUID();
    }

    @Builder
    public UserSnapshotEntity(UserEntity parent, UserStatus status, Role role, BigDecimal balance, String password, String avatar, String username, String email, long version, Instant updatedAt) {
        this.parent = parent;
        this.status = status;
        this.role = role;
        this.balance = balance;
        this.password = password;
        this.avatar = avatar;
        this.username = username;
        this.email = email;
        this.version = version;
        this.updatedAt = updatedAt;
    }



}
