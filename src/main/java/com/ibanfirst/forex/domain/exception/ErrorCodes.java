package com.ibanfirst.forex.domain.exception;

public enum ErrorCodes {

    // File-related errors
    FILE_NOT_FOUND("FILE_001", "The specified file could not be found"),
    FILE_READ_ERROR("FILE_002", "Unable to read the file"),
    FILE_ACCESS_DENIED("FILE_003", "Access denied to the file"),

    // Email parsing errors
    EMAIL_FORMAT_INVALID("EMAIL_001", "Invalid email format"),
    EMAIL_MISSING_REQUIRED_FIELD("EMAIL_002", "Required field is missing in email"),
    EMAIL_INVALID_DATE_FORMAT("EMAIL_003", "Invalid date format in email"),
    EMAIL_INVALID_AMOUNT_FORMAT("EMAIL_004", "Invalid amount format in email"),
    EMAIL_INVALID_RATE_FORMAT("EMAIL_005", "Invalid exchange rate format in email"),

    // Trade parsing errors
    TRADE_PARSING_ERROR("TRADE_001", "Error parsing trade information"),
    TRADE_INVALID_SYMBOL("TRADE_002", "Invalid currency symbol"),
    TRADE_INVALID_CURRENCY("TRADE_003", "Invalid currency code"),
    TRADE_AMOUNT_MISMATCH("TRADE_004", "Amount calculation mismatch"),

    // Validation errors
    VALIDATION_ERROR("VALIDATION_001", "Validation failed"),
    INVALID_INPUT("VALIDATION_002", "Invalid input provided"),

    // System errors
    INTERNAL_ERROR("SYSTEM_001", "Internal system error"),
    CONFIGURATION_ERROR("SYSTEM_002", "System configuration error");

    private final String code;
    private final String defaultMessage;

    ErrorCodes(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
