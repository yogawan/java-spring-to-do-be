package com.yogawan.crudapi.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductRequest(
		@NotBlank(message = "name wajib diisi")
		@Size(max = 150, message = "name maksimal 150 karakter")
		String name,

		@Size(max = 1000, message = "description maksimal 1000 karakter")
		String description,

		@NotNull(message = "price wajib diisi")
		@DecimalMin(value = "0.00", inclusive = false, message = "price harus lebih dari 0")
		@Digits(integer = 17, fraction = 2, message = "price maksimal 17 digit bulat dan 2 digit desimal")
		BigDecimal price) {
}
