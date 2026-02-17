package com.project.deliveryfood.services;


import com.project.deliveryfood.dto.UserRegister;
import com.project.deliveryfood.dto.UserResponse;
import com.project.deliveryfood.dto.UserRequest;
import com.project.deliveryfood.entities.CartEntity;
import com.project.deliveryfood.entities.UserSnapshotEntity;
import com.project.deliveryfood.enums.UserStatus;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.entities.UserEntity;
import com.project.deliveryfood.repository.UserSnapshotRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSnapshotRepository userSnapshotRepository;

    public String create(UserRegister userReg) {
        UserEntity user = UserEntity.builder()
                .email(userReg.getEmail())
                .username(userReg.getUsername())
                .password(userReg.getPassword())
                .build();

        CartEntity cart = new CartEntity();

        user.setCart(cart);
        cart.setUser(user);

        return userRepository.save(user).getUuid().toString();
    }

    public Optional<UserResponse> findByUUID(UUID id) {
        return userRepository.findByUuid(id).map(user ->
                UserResponse.builder()
                        .role(user.getRole())
                        .avatar(user.getAvatar())
                        .email(user.getEmail())
                        .registered(user.getCreatedAt())
                        .updated(user.getUpdatedAt())
                        .balance(user.getBalance())
                        .build()
        );
    }



    @Transactional
    public void delete(UUID uuid) {
        UserEntity user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.addSnapshot(user.makeSnapshot());
        user.setStatus(UserStatus.INACTIVE);
    }

    @Transactional
    public void update(UUID id, UserRequest userRequest) {
        UserEntity user = userRepository.findByUuid(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        UserSnapshotEntity snapshot = user.makeSnapshot();
        user.update(userRequest);
        user.addSnapshot(snapshot);

//        userSnapshotRepository.save(snapshot);

        log.info("A Snapshot is made");
        log.info("A User saved");
    }
}
