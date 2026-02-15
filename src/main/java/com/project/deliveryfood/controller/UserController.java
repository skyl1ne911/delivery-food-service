package com.project.deliveryfood.controller;


import com.project.deliveryfood.dto.UserRegister;
import com.project.deliveryfood.dto.UserResponse;
import com.project.deliveryfood.dto.UserRequest;
import com.project.deliveryfood.entities.UserSnapshotEntity;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.mapper.UserMapper;
import com.project.deliveryfood.services.UserService;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.entities.UserEntity;
import io.swagger.v3.oas.annotations.Operation;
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
import java.util.stream.StreamSupport;

@RestController
@Tag(name = "User", description = "User API")
@RequestMapping("/api/users")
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

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable UUID id) {
        return userService.findByUUID(id).map(u -> ResponseEntity.ok().body(u))
                .orElseGet(() -> ResponseEntity.badRequest().body(null));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @RequestBody UserRequest userRequest) {
        userService.update(id, userRequest);
        return ResponseEntity.status(204).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.status(204).build();
    }


    @GetMapping("/")
    public List<UserEntity> getAll() {
        return userRepository.findAll().stream().toList();
    }

    @GetMapping("/snapshot/{id}")
    public List<UserSnapshotEntity> getSnapshots(@PathVariable UUID id) {
        return userRepository.findByUuid(id).map(UserEntity::getSnapshots).orElse(null);
    }

    @GetMapping("/snapshots/{id}")
    public List<UserSnapshotEntity> getAllSnap(@PathVariable UUID id) {
        return userRepository.findByUuidAllSnapshots(id).map(UserEntity::getSnapshots)
                .orElse(null);
    }

    @GetMapping("/filter-role")
    public List<UserResponse> getAllByRole(@RequestParam Role role) {
        return userRepository.findAllByRole(role).stream().map(UserMapper::toResponse).toList();
    }
}
