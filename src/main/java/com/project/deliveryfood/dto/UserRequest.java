package com.project.deliveryfood.dto;

import com.project.deliveryfood.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class UserRequest {

    @NotNull
    private String email;

    @NotNull
    private String username;

    @NotNull
    private String password;

    @NotNull
    private Role role;

    private String avatar;
}
