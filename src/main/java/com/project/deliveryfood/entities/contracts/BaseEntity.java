package com.project.deliveryfood.entities.contracts;


import com.project.deliveryfood.entities.SnapshotEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public abstract class BaseEntity extends UserData {
    @Setter(value = AccessLevel.NONE)
    protected long version;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, updatable = false)
    protected UUID uuid;

    @Column(name = "registered", updatable = false)
    protected Instant createdAt;


    protected Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        this.version = 0;
        this.createdAt = Instant.now();
        this.uuid = UUID.randomUUID();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
        this.version++;
    }

    public abstract SnapshotEntity<? extends BaseEntity> makeSnapshot();

}