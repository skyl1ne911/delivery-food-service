package com.project.deliveryfood.services;


import com.project.deliveryfood.DTO.UserRegister;
import com.project.deliveryfood.DTO.UserResponse;
import com.project.deliveryfood.DTO.UserSnapshot;
import com.project.deliveryfood.DTO.UserUpdate;
import com.project.deliveryfood.mapper.UserMapper;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.repository.UserSnapshotRepository;
import com.project.deliveryfood.user.UserEntity;
import jakarta.persistence.EntityExistsException;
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
    private UserSnapshotRepository snapshotRepository;

    public String signup(UserRegister userReg) {
        if (userRepository.existsByEmail(userReg.getEmail())) throw new EntityExistsException("User Already registered");

        UserEntity user = UserEntity.builder()
                .email(userReg.getEmail())
                .username(userReg.getUsername())
                .password(userReg.getPassword())
                .build();
                
        return userRepository.save(user).getUuid().toString();
    }

    public Optional<UserResponse> findByUUID(UUID id) {
        return userRepository.findByUUID(id).map(user ->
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


    public Optional<UserResponse> delete(UUID uuid) {
        return userRepository.findByUUID(uuid).map(u -> {
            UserSnapshot userSnapshot = u.snapshot();
            u.getUserSnapshots().add(userSnapshot);

            u.setStatus(false);
            return UserMapper.toResponse(userRepository.save(u));
        });
    }

    @Transactional
    public UserEntity save(String id, UserUpdate userUpdate) {
        UUID uuid = UUID.fromString(id);
        UserEntity user = userRepository.findByUUID(uuid).get();
        UserSnapshot us = user.snapshot();

        user.setAvatar(userUpdate.getAvatar());
        user.setEmail(userUpdate.getEmail());
        user.setPassword(userUpdate.getPassword());
        user.setUsername(userUpdate.getUsername());
        user.setRole(userUpdate.getRole());

        user.getUserSnapshots().add(us);

        UserEntity savedUser = userRepository.save(user);
        log.info("A Snapshot is made");
        log.info("A User saved");
        return savedUser;
    }
}
