package com.project.deliveryfood.repository;

import com.project.deliveryfood.entities.MenuEntity;
import com.project.deliveryfood.entities.MenuItemEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;


@Repository
public interface MenuRepository extends JpaRepository<MenuEntity, Long> {

    void deleteByUuid(UUID id);

    Optional<MenuEntity> findByUuid(UUID uuid);

    @EntityGraph(attributePaths = {"variations"})
    Optional<MenuEntity> findWithVariationsItemsByUuid(UUID uuid);

    Optional<MenuEntity> findByUuidAndRestaurantUuid(UUID uuid, UUID restId);

}
