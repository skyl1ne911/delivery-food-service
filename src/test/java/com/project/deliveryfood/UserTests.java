package com.project.deliveryfood;


import com.project.deliveryfood.dto.UserRegister;
import com.project.deliveryfood.dto.UserRequest;
import com.project.deliveryfood.entities.UserEntity;
import com.project.deliveryfood.entities.UserSnapshotEntity;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.enums.UserStatus;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.repository.UserSnapshotRepository;
import com.project.deliveryfood.services.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class UserTests {


    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserSnapshotRepository userSnapshotRepository;

    private UserEntity user;
    private UUID userId;

    @BeforeEach
    public void init() {
        userId = UUID.randomUUID();
        user = UserEntity.builder()
                .uuid(userId)
                .password("password")
                .username("username")
                .email("email")
                .status(UserStatus.ACTIVE)
                .build();
        user.setSnapshots(new ArrayList<>());
    }


    @Test
    void should_createUser_when_UserRegisterValid() {
        UserRegister userReg = new UserRegister("username", "email", "password");
        UUID uuid = UUID.randomUUID();

        UserEntity user = UserEntity.builder()
                .uuid(uuid)
                .email(userReg.getEmail())
                .username(userReg.getUsername())
                .password(userReg.getPassword())
                .build();

        when(userRepository.save(any(UserEntity.class))).thenReturn(user);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);

        String result = userService.create(userReg);

        assertThat(result).isEqualTo(uuid.toString());

        verify(userRepository).save(userCaptor.capture());
        UserEntity capturedUser = userCaptor.getValue();

        assertThat(capturedUser.getEmail()).isEqualTo("email");
        assertThat(capturedUser.getUsername()).isEqualTo("username");
        assertThat(capturedUser.getPassword()).isEqualTo("password");

        verify(userRepository, times(1)).save(any());
    }


    @Test
    void should_deactivateUser_when_exists() {
        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));

        userService.delete(userId);

        assertThat(user.getStatus()).isEqualTo(UserStatus.INACTIVE);
        assertThat(user.getSnapshots()).hasSize(1);

        verify(userRepository).findByUuid(userId);
        verify(userRepository, never()).save(any());

    }

    @Test
    void should_throwException_when_userNotFound() {
        when(userRepository.findByUuid(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.delete(userId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("User not found");

        assertThat(user.getSnapshots()).isEmpty();
    }


    @Test
    void should_updateUserAndSaveSnapshot_when_userExists() {
        UserRequest request = new UserRequest("new_email", "new_username", "new_password", Role.PRINCIPAL, "new_avatar.jpeg");

        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));

        userService.update(userId, request);

        assertThat(user.getEmail()).isEqualTo(request.getEmail());
        assertThat(user.getSnapshots()).hasSize(1);

        verify(userRepository).findByUuid(userId);

        verify(userSnapshotRepository).save(any(UserSnapshotEntity.class));
        verify(userRepository, never()).save(user);
    }

}
