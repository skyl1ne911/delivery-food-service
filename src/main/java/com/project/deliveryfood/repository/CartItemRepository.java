package com.project.deliveryfood.repository;


import com.project.deliveryfood.entities.CartEntity;
import com.project.deliveryfood.entities.CartItemEntity;
import com.project.deliveryfood.entities.MenuEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartItemRepository extends JpaRepository<CartItemEntity, UUID> {

    Optional<CartItemEntity> findByCartAndMenu(CartEntity cart, MenuEntity menu);

    List<CartItemEntity> findAllById(UUID id);

}
