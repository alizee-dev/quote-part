package com.example.quote_part.balance.domain;

import java.math.BigDecimal;

public record ExpenseLine(Long payerId, BigDecimal amount) {
}
