package com.project.deliveryfood.entities;

import com.project.deliveryfood.dto.GPSLocation;
import com.project.deliveryfood.entities.contracts.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Entity
@SuperBuilder
@Setter
@Getter
@NoArgsConstructor
public class CourierEntity extends BaseEntity {
    @Transient
    public final static int MAX_ORDERS = 6;

    @Transient
    private GPSLocation location;

    @Column(precision = 2, scale = 1)
    private BigDecimal rating;

    private Boolean isAvailable;

    @OneToMany(mappedBy = "courier", fetch = FetchType.EAGER)
    List<OrderSubEntity> orders = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private UserEntity main;


    @Override
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        this.isAvailable = true;
    }

    @Override
    public SnapshotEntity<? extends BaseEntity> makeSnapshot() {
        return null;
    }


}
