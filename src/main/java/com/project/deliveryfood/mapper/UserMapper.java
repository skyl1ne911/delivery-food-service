package com.project.deliveryfood.mapper;


import com.project.deliveryfood.dto.UserResponse;
import com.project.deliveryfood.entities.UserEntity;

public class UserMapper {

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
