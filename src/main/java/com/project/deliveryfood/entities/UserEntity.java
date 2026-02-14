package com.project.deliveryfood.entities;


import com.project.deliveryfood.dto.UserRequest;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@FilterDef(
        name = "activeUserFilter",
        parameters = @ParamDef(name = "status", type = UserStatus.class)
)
@Filter(name = "activeUserFilter", condition = "status = 'ACTIVE'")
public class UserEntity {

    @Setter(value = AccessLevel.NONE)
    private long version;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(unique = true, nullable = false, updatable = false)
    private UUID uuid;

    @Column(name = "registered", updatable = false)
    private Instant createdAt;

    @Column(name = "updated")
    private Instant updatedAt;

    @Column(unique = true)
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



    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    List<UserEntity> snapshots = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private UserEntity parent;


    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.role = Role.GUEST;
        this.uuid = UUID.randomUUID();
        this.status = UserStatus.ACTIVE;
        this.version = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
        this.version++;
    }


    @Builder
    public UserEntity(long version, UUID uuid, Instant createdAt, Instant updatedAt, String email, String username, String avatar, String password, Role role, UserStatus status, BigDecimal balance, UserEntity parent) {
        this.version = version;
        this.uuid = uuid;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.email = email;
        this.username = username;
        this.avatar = avatar;
        this.password = password;
        this.role = role;
        this.status = status;
        this.balance = balance;
        this.parent = parent;
    }

    public UserEntity snapshot() {
        return UserEntity.builder()
                .version(this.version)
                .uuid(this.uuid)
                .updatedAt(updatedAt)
                .email(email)
                .username(username)
                .avatar(avatar)
                .password(password)
                .role(role)
                .status(status)
                .balance(balance)
                .parent(this)
                .build();
    }

    public void addSnapshot(UserEntity snapshot) {
        this.getSnapshots().add(snapshot);
        snapshot.setParent(this);
    }

    public void update(UserRequest newUser) {
        this.setAvatar(newUser.getAvatar());
        this.setEmail(newUser.getEmail());
        this.setPassword(newUser.getPassword());
        this.setUsername(newUser.getUsername());
        this.setRole(newUser.getRole());
    }

}
