package com.project.deliveryfood.repository;

import com.project.deliveryfood.entities.MenuEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;


@Repository
public interface MenuRepository extends CrudRepository<MenuEntity, Long> {

    void deleteByUuid(UUID id);

    Optional<MenuEntity> findByUuid(UUID uuid);

    @EntityGraph(attributePaths = {"parent", "categories"})
    Optional<MenuEntity> findWithParentByUuid(UUID uuid);




    Optional<MenuEntity> findByUuidAndRestaurantUuid(UUID uuid, UUID restId);

}
