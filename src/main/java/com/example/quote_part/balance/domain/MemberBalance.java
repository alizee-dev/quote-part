package com.example.quote_part.balance.domain;

import java.math.BigDecimal;

public record MemberBalance(Long userId, String name, BigDecimal percentage, BigDecimal paid, BigDecimal share, BigDecimal balance) {
}
