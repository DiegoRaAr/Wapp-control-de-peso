package com.ria.ria.dto;

import com.ria.ria.entities.Role;
import java.time.LocalDate;

public record UserResponse(
        Long id,
        String name,
        String email,
        LocalDate birthDate,
        int height,
        float weight,
        Role role
) {
}
