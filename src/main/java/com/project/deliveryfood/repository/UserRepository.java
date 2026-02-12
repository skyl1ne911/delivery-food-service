package com.project.deliveryfood.repository;


import com.project.deliveryfood.DTO.UserSnapshot;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.user.UserEntity;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends CrudRepository<UserEntity, Long> {

    boolean existsByEmail(String email);

    @Query("SELECT u FROM UserEntity u WHERE u.uuid = :uuid AND u.status = true")
    Optional<UserEntity> findByUUID(@Param("uuid") UUID uuid);


    @Query("SELECT u FROM UserEntity u WHERE u.role = :role")
    List<UserEntity> filterByRole(@Param("role") Role role);

}
