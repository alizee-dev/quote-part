package com.example.quote_part.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AddMemberRequestDTO(@NotBlank @Email String email, @NotNull @DecimalMin("0.01") @DecimalMax("100.00") BigDecimal percentage) {
}
