package com.ria.ria.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record WeightRequest(
        @Positive(message = "El peso debe ser mayor a 0") float weight,
        @NotNull(message = "La fecha es obligatoria")
        @PastOrPresent(message = "La fecha no puede ser futura")
        LocalDate date,
        @NotNull(message = "El userId es obligatorio") Long userId
) {
}
