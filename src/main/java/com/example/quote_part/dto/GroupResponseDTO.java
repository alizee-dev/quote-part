package com.example.quote_part.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record GroupResponseDTO(Long id, String name, Instant createdAt, BigDecimal totalPercentage, List<MemberResponseDTO> members) {
}
