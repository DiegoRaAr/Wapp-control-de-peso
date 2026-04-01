package com.ria.ria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record UserProfileUpdateRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser en el pasado")
        LocalDate birthDate,
        @Positive(message = "La altura debe ser mayor a 0") int height,
        @Positive(message = "El peso debe ser mayor a 0") float weight
) {
}
