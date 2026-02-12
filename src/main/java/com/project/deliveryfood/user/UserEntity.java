package com.project.deliveryfood.user;


import com.project.deliveryfood.DTO.UserSnapshot;
import com.project.deliveryfood.enums.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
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

    @Enumerated(EnumType.STRING)
    private Role role;

    private Boolean status;

    private int balance;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    List<UserSnapshot> userSnapshots = new LinkedList<>();

    public UserEntity(String email, String password) {
        this.password = password;
        this.email = email;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.role = Role.GUEST;
        this.uuid = UUID.randomUUID();
        this.status = true;
        this.version = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
        this.version++;
    }

    @Builder
    public UserEntity(Long id, String email, String username, String avatar, String password, Role role) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.avatar = avatar;
        this.password = password;
        this.role = role;
    }

    public UserSnapshot snapshot() {
        return UserSnapshot.builder()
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
                .user(this)
                .build();
    }

}
