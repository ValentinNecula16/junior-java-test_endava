package com.example.carins.web.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record InsurancePolicyDto(
        @NotNull(message = "Car ID is required") Long carId,
        @NotNull(message = "Provider is required") String provider,
        @NotNull(message = "Start date is required") LocalDate startDate,
        @NotNull(message = "End date is required") LocalDate endDate
) {}
