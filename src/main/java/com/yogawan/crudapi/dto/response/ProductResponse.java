package com.yogawan.crudapi.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
		Long id,
		String name,
		String description,
		BigDecimal price,
		LocalDateTime createdAt,
		LocalDateTime updatedAt) {
}
