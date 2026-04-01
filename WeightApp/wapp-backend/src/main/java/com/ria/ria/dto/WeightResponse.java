package com.ria.ria.dto;

import java.time.LocalDate;

public record WeightResponse(
        Long id,
        float weight,
        LocalDate date,
        Long userId
) {
}
