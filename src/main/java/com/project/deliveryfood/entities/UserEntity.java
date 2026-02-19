package com.project.deliveryfood.entities;


import com.project.deliveryfood.dto.UserRequest;
import com.project.deliveryfood.entities.contracts.BaseEntity;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@FilterDef(
        name = "activeUserFilter",
        parameters = @ParamDef(name = "status", type = UserStatus.class)
)
@Filter(name = "activeUserFilter", condition = "status = 'ACTIVE'")
public class UserEntity extends BaseEntity {


    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private CartEntity cart;


    @OneToOne(mappedBy = "main", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private CourierEntity courier;


    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    List<OrderEntity> orders = new ArrayList<>();

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    List<UserSnapshotEntity> snapshots = new ArrayList<>();


    @Override
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        this.role = Role.USER;
        this.status = UserStatus.ACTIVE;
    }


    @Override
    public UserSnapshotEntity makeSnapshot() {
        return UserSnapshotEntity.builder()
                .version(this.version)
                .email(email)
                .username(username)
                .avatar(avatar)
                .password(password)
                .role(role)
                .status(status)
                .balance(balance)
                .build();
    }

    public void addSnapshot(UserSnapshotEntity snapshot) {
        this.snapshots.add(snapshot);
        snapshot.setParent(this);
    }

    public void update(UserRequest newUser) {
        this.setAvatar(newUser.getAvatar());
        this.setEmail(newUser.getEmail());
        this.setPassword(newUser.getPassword());
        this.setUsername(newUser.getUsername());
    }
}
