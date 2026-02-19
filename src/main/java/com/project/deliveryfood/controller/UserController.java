package com.project.deliveryfood.controller;


import com.project.deliveryfood.dto.UserRegister;
import com.project.deliveryfood.dto.UserResponse;
import com.project.deliveryfood.dto.UserRequest;
import com.project.deliveryfood.entities.UserSnapshotEntity;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.services.UserService;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.entities.UserEntity;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Tag(name = "User", description = "User API")
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;


    @ApiResponse(responseCode = "201", description = "User successfully registered",
            content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = String.class))}
    )
    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> create(@RequestBody UserRegister userRegister) {
        return ResponseEntity.status(201).body(userService.create(userRegister));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable UUID userId) {
        return userService.findByUUID(userId).map(u -> ResponseEntity.ok().body(u))
                .orElseGet(() -> ResponseEntity.badRequest().body(null));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<Void> update(@PathVariable UUID userId, @RequestBody UserRequest userRequest) {
        userService.update(userId, userRequest);
        return ResponseEntity.status(204).build();
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> delete(@PathVariable UUID userId) {
        userService.delete(userId);
        return ResponseEntity.status(204).build();
    }



    // TODO: delete
    @GetMapping("/")
    public List<UserEntity> getAll() {
        return userRepository.findAll().stream().toList();
    }

    @GetMapping("/snapshot/{userId}")
    public List<UserSnapshotEntity> getSnapshots(@PathVariable UUID userId) {
        return userRepository.findByUuid(userId).map(UserEntity::getSnapshots).orElse(null);
    }

    @GetMapping("/snapshots/{userId}")
    public List<UserSnapshotEntity> getAllSnap(@PathVariable UUID userId) {
        return userRepository.findByUuidAllSnapshots(userId).map(UserEntity::getSnapshots)
                .orElse(null);
    }

    @GetMapping("/filter/role")
    public List<UserResponse> getAllByRole(@RequestParam Role role) {
        return userRepository.findAllByRole(role).stream().map(UserService::toResponse).toList();
    }



}
