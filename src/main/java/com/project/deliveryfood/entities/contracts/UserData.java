package com.project.deliveryfood.entities.contracts;


import com.project.deliveryfood.enums.Role;
import com.project.deliveryfood.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;


@Data
@NoArgsConstructor
@SuperBuilder
public abstract class UserData {

    protected String email;
    protected String username;
    protected String avatar;
    protected String password;
    protected Instant updatedAt;
    protected BigDecimal balance;

    @Enumerated(EnumType.STRING)
    protected Role role;

    @Enumerated(EnumType.STRING)
    protected UserStatus status;

}
