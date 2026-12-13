package com.example.quote_part.dto;

import java.math.BigDecimal;

public record MemberResponseDTO (Long id, Long userId, String name, String email, BigDecimal percentage) {
}
