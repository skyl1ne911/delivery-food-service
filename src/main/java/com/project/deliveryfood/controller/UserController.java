package com.project.deliveryfood.controller;


import com.project.deliveryfood.DTO.UserRegister;
import com.project.deliveryfood.DTO.UserResponse;
import com.project.deliveryfood.DTO.UserSnapshot;
import com.project.deliveryfood.DTO.UserUpdate;
import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.mapper.UserMapper;
import com.project.deliveryfood.repository.UserSnapshotRepository;
import com.project.deliveryfood.services.UserService;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.user.UserEntity;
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

    @Autowired
    private UserSnapshotRepository userSnapshotRepository;

    @Operation(tags = "user")
    @ApiResponse(responseCode = "201", description = "User successfully registered",
            content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = String.class))}
    )
    @PostMapping(value = "/reg", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> registration(@RequestBody UserRegister userRegister) {
        return ResponseEntity.status(201).body(userService.signup(userRegister));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String id) {
        UUID uuid = UUID.fromString(id);
        return userService.findByUUID(uuid).map(u -> ResponseEntity.ok().body(u))
                .orElseGet(() -> ResponseEntity.badRequest().body(null));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable String id, @RequestBody UserUpdate userUpdate) {
        return ResponseEntity.ok().body(UserMapper.toResponse(userService.save(id, userUpdate)));
    }

    @DeleteMapping("/del/{id}")
    public ResponseEntity<UserResponse> delete(@PathVariable String id) {
        UUID uuid = UUID.fromString(id);
        return ResponseEntity.status(204).body(userService.delete(uuid).orElseThrow());
    }


    @GetMapping("/get-all")
    public List<UserEntity> getAll() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false).toList();
    }

    @GetMapping("/get-sp/{id}")
    public List<UserSnapshot> getSnapshots(@PathVariable String id) {
        UUID uuid = UUID.fromString(id);
        return userRepository.findByUUID(uuid).map(UserEntity::getUserSnapshots).orElse(null);
    }

    @GetMapping("/get-all-snap")
    public List<UserSnapshot> getAllSnap() {
        return StreamSupport.stream(userSnapshotRepository.findAll().spliterator(), false).toList();
    }

    @GetMapping(value = "/get-by-role", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public List<UserResponse> getAllByRole(@RequestParam Role role) {
        return userRepository.filterByRole(role).stream().map(UserMapper::toResponse).toList();
    }
}
