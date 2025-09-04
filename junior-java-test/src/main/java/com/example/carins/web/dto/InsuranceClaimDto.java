package com.example.carins.web.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record InsuranceClaimDto(
        @NotNull(message = "Claim date is required") LocalDate claimDate,
        @NotBlank(message = "Description is required") String description,
        @Positive(message = "Amount must be positive") double amount
) {}
