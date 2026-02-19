package com.project.deliveryfood.services;


import com.project.deliveryfood.dto.UserRegister;
import com.project.deliveryfood.dto.UserResponse;
import com.project.deliveryfood.dto.UserRequest;
import com.project.deliveryfood.entities.*;
import com.project.deliveryfood.enums.UserStatus;
import com.project.deliveryfood.repository.CourierRepository;
import com.project.deliveryfood.repository.UserRepository;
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

    @Autowired
    private CourierRepository courierRepository;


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

    public Optional<UserResponse> findByUUID(UUID userId) {
        return userRepository.findByUuid(userId).map(user ->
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
    public void delete(UUID userId) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.addSnapshot(user.makeSnapshot());
        user.setStatus(UserStatus.INACTIVE);
    }

    @Transactional
    public void update(UUID userId, UserRequest userRequest) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        UserSnapshotEntity snapshot = user.makeSnapshot();
        user.update(userRequest);
        user.addSnapshot(snapshot);


        log.info("A Snapshot is made");
        log.info("A User saved");
    }

    public static UserResponse toResponse(UserEntity user) {
        return UserResponse.builder()
                .role(user.getRole())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .registered(user.getCreatedAt())
                .updated(user.getUpdatedAt())
                .balance(user.getBalance())
                .build();
    }
}
