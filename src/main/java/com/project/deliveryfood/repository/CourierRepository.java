package com.project.deliveryfood.repository;


import com.project.deliveryfood.entities.CourierEntity;
import jakarta.persistence.Entity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourierRepository extends JpaRepository<CourierEntity, Long> {

    Optional<CourierEntity> findByUuid(UUID id);

    @EntityGraph(attributePaths = {"main"})
    Optional<CourierEntity> findWithUserByUuid(UUID id);

}
