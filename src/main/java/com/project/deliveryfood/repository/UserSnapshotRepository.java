package com.project.deliveryfood.repository;


import com.project.deliveryfood.DTO.UserSnapshot;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserSnapshotRepository extends CrudRepository<UserSnapshot, Long> {

}
