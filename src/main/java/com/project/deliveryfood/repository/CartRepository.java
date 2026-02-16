package com.project.deliveryfood.repository;

import com.project.deliveryfood.entities.CartEntity;
import com.project.deliveryfood.entities.CartItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface CartRepository extends JpaRepository<CartEntity, Long> {

    Optional<CartEntity> findByUuid(UUID id);
    void deleteByUuid(UUID id);

}
