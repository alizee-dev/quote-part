package com.example.quote_part.dto;

import java.math.BigDecimal;
import java.util.List;

public record GroupBalanceResponseDTO (Long groupId, BigDecimal totalExpenses, List<MemberBalanceResponseDTO> members) {
}
