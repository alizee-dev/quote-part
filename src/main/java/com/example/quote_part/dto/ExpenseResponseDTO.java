package com.example.quote_part.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ExpenseResponseDTO(Long id, String description, BigDecimal amount, LocalDate expenseDate, Instant createdAt, Long paidByUserId, String paidByName) {
}
