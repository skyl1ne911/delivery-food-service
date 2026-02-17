package com.project.deliveryfood.repository;


import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.entities.UserEntity;
import jdk.jfr.Enabled;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    boolean existsByEmail(String email);

    @Query("SELECT u FROM UserEntity u WHERE u.uuid = :uuid AND u.status = UserStatus.ACTIVE")
    Optional<UserEntity> findByUuid(@Param("uuid") UUID uuid);


    @EntityGraph(attributePaths = {"orders"})
    Optional<UserEntity> findWithOrdersByUuid(@Param("uuid") UUID uuid);


    @Query("SELECT u FROm UserEntity u LEFT JOIN FETCH u.snapshots WHERE u.uuid = :uuid")
    Optional<UserEntity> findByUuidAllSnapshots(@Param("uuid") UUID id);

    @Query("SELECT u FROM UserEntity u WHERE u.role = :role")
    List<UserEntity> findAllByRole(@Param("role") Role role);

}
