package com.example.quote_part.balance.domain;

import java.math.BigDecimal;
import java.util.List;

public record GroupBalance(Long groupId, BigDecimal totalExpenses, List<MemberBalance> members) {
}
