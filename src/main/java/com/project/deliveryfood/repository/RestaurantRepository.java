package com.project.deliveryfood.repository;


import com.project.deliveryfood.entities.RestaurantEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RestaurantRepository extends JpaRepository<RestaurantEntity, Long> {

    boolean existsByName(String name);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

    Optional<RestaurantEntity> findByUuid(UUID uuid);

//    @Query("SELECT re FROM RestaurantEntity re WHERE re.kitchen = :kit AND re.rating = :rat")
    @Query("SELECT re FROM RestaurantEntity re WHERE re.kitchen = :kit AND re.rating >= :rate")
    List<RestaurantEntity> filterByKitchenAndRating(@Param("kit") String kitchen, @Param("rate") BigDecimal rating, Sort sort);

}
