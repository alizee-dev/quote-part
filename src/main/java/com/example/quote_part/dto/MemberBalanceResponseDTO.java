package com.example.quote_part.dto;

import java.math.BigDecimal;

public record MemberBalanceResponseDTO(Long userId, String name, BigDecimal percentage, BigDecimal paid, BigDecimal share, BigDecimal balance) {
}
