package com.example.quote_part.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateExpenseRequestDTO(@NotBlank String description, @NotNull @DecimalMin("0.01") BigDecimal amount, @NotNull @PastOrPresent LocalDate expenseDate) {
}
