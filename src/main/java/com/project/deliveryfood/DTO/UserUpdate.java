package com.project.deliveryfood.DTO;

import com.project.deliveryfood.enums.Role;
import lombok.Data;

import java.time.Instant;


@Data
public class UserUpdate {
    private String email;
    private String username;
    private String avatar;
    private String password;
    private Role role;
}
