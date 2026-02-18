package com.project.deliveryfood.repository;


import com.project.deliveryfood.entities.MenuItemEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItemEntity, Long> {


    @EntityGraph(attributePaths = {"menu"})
    @Query("SELECT item FROM MenuItemEntity item WHERE item.uuid = :id")
    Optional<MenuItemEntity> findVariationByItemUuid(@Param("id") UUID id);

}
