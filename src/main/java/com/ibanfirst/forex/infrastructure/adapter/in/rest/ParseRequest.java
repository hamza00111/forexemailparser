package com.ibanfirst.forex.infrastructure.adapter.in.rest;

import jakarta.validation.constraints.NotBlank;

public record ParseRequest(
		@NotBlank(message = "File path cannot be empty")
		String filePath
) {
}
