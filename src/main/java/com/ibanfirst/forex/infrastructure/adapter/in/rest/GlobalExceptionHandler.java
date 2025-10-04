package com.ibanfirst.forex.infrastructure.adapter.in.rest;

import com.ibanfirst.forex.domain.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.io.FileNotFoundException;
import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ForexEmailParserException.class)
    public ResponseEntity<ErrorResponse> handleForexEmailParserException(
            ForexEmailParserException ex, WebRequest request) {
        log.error("Forex email parser error: {} - {}", ex.getErrorCode().getCode(), ex.getMessage(), ex);

        return ResponseEntity.badRequest().body(new ErrorResponse(
                ex.getErrorCode().getCode(),
                ex.getMessage(),
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    @ExceptionHandler(EmailFormatException.class)
    public ResponseEntity<ErrorResponse> handleEmailFormatException(
            EmailFormatException ex, WebRequest request) {
        log.error("Email format error: {} - {}", ex.getErrorCode().getCode(), ex.getMessage(), ex);

        return ResponseEntity.badRequest().body(new ErrorResponse(
                ex.getErrorCode().getCode(),
                ex.getMessage(),
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    @ExceptionHandler(ReadFileException.class)
    public ResponseEntity<ErrorResponse> handleReadFileException(
            ReadFileException ex, WebRequest request) {
        log.error("File read error: {} - {}", ex.getErrorCode().getCode(), ex.getMessage(), ex);

        HttpStatus status = determineFileErrorStatus(ex.getErrorCode());
        return ResponseEntity.status(status).body(new ErrorResponse(
                ex.getErrorCode().getCode(),
                ex.getMessage(),
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    @ExceptionHandler(TradeParsingException.class)
    public ResponseEntity<ErrorResponse> handleTradeParsingException(
            TradeParsingException ex, WebRequest request) {
        log.error("Trade parsing error: {} - {}", ex.getErrorCode().getCode(), ex.getMessage(), ex);

        return ResponseEntity.badRequest().body(new ErrorResponse(
                ex.getErrorCode().getCode(),
                ex.getMessage(),
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFileNotFoundException(
            FileNotFoundException ex, WebRequest request) {
        log.error("File not found: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                ErrorCodes.FILE_NOT_FOUND.getCode(),
                ErrorCodes.FILE_NOT_FOUND.getDefaultMessage(),
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
        log.error("Access denied: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                ErrorCodes.FILE_ACCESS_DENIED.getCode(),
                ErrorCodes.FILE_ACCESS_DENIED.getDefaultMessage(),
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request) {
        log.error("Validation error: {}", ex.getMessage());

        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        return ResponseEntity.badRequest().body(new ErrorResponse(
                ErrorCodes.VALIDATION_ERROR.getCode(),
                errorMessage,
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(
            BindException ex, WebRequest request) {
        log.error("Binding error: {}", ex.getMessage());

        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        return ResponseEntity.badRequest().body(new ErrorResponse(
                ErrorCodes.VALIDATION_ERROR.getCode(),
                errorMessage,
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
                ErrorCodes.INTERNAL_ERROR.getCode(),
                ErrorCodes.INTERNAL_ERROR.getDefaultMessage(),
                LocalDateTime.now(),
                extractPath(request)
        ));
    }

    private HttpStatus determineFileErrorStatus(ErrorCodes errorCode) {
        return switch (errorCode) {
            case FILE_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case FILE_ACCESS_DENIED -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.BAD_REQUEST;
        };
    }

    private String extractPath(WebRequest request) {
        return request.getDescription(false).replace("uri=", "");
    }

    public record ErrorResponse(
            String code,
            String message,
            LocalDateTime timestamp,
            String path
    ) {}
}
