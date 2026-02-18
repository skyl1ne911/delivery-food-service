package com.project.deliveryfood.entities;


import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class UserSnapshotEntity extends SnapshotEntity<UserEntity> {
    @Setter(value = AccessLevel.NONE)
    private long version;


    @PreUpdate
    protected void onUpdate() {
        this.snapshotAt = Instant.now();
    }

    @Builder
    public UserSnapshotEntity(UserEntity parent, UserStatus status, Role role, BigDecimal balance, String password, String avatar, String username, String email, long version) {
        this.parent = parent;
        this.status = status;
        this.role = role;
        this.balance = balance;
        this.password = password;
        this.avatar = avatar;
        this.username = username;
        this.email = email;
        this.version = version;
    }

}
