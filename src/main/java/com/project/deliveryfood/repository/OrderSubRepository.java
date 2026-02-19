package com.project.deliveryfood.repository;


import com.project.deliveryfood.entities.OrderSubEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderSubRepository extends JpaRepository<OrderSubEntity, UUID> {

}
