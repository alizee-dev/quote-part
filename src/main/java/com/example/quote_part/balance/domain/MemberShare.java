package com.example.quote_part.balance.domain;

import java.math.BigDecimal;

public record MemberShare(Long userId, String name, BigDecimal percentage) {
}
