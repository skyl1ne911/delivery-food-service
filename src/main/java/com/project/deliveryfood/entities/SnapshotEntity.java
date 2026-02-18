package com.project.deliveryfood.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.deliveryfood.entities.contracts.BaseEntity;
import com.project.deliveryfood.entities.contracts.UserData;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@MappedSuperclass
@Setter
@Getter
@NoArgsConstructor
public class SnapshotEntity<P extends BaseEntity> extends UserData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    @ToString.Exclude
    protected P parent;

    protected Instant snapshotAt;

}
