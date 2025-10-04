package com.ibanfirst.forex.infrastructure.adapter.in.rest;

import java.time.LocalDateTime;

public record ErrorResponse(
    String errorCode,
    String message,
    LocalDateTime timestamp,
    String path
) {
}
