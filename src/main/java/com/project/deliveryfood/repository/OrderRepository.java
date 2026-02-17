package com.project.deliveryfood.repository;


import com.project.deliveryfood.entities.OrderEntity;
import com.project.deliveryfood.entities.OrderItemEntity;
import com.project.deliveryfood.enums.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    Optional<OrderEntity> findByUuid(UUID id);

    @EntityGraph(attributePaths = {"subOrders"})
    Optional<OrderEntity> findWithSubOrdersByUuid(UUID id);


    @Modifying
    @Transactional
    @Query("DELETE FROM OrderEntity o WHERE o.uuid = :uuid AND o.status != 'CANCELLED'")
    int deleteByUuidAndStatusNotCancelled(@Param("uuid") UUID uuid);

    @Query("SELECT o FROM OrderEntity o WHERE o.status = :status")
    List<OrderEntity> filterByStatus(@Param("status") OrderStatus status);

    void deleteByUuid(UUID id);

}
