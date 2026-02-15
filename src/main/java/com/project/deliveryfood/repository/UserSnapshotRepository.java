package com.project.deliveryfood.repository;


import com.project.deliveryfood.entities.UserSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserSnapshotRepository extends JpaRepository<UserSnapshotEntity, Long> {

}
