package com.ibanfirst.forex.domain.exception;

/**
 * Exception thrown when email content format is invalid
 */
public class EmailFormatException extends ForexEmailParserException {

    public EmailFormatException(ErrorCodes errorCode) {
        super(errorCode);
    }

    public EmailFormatException(ErrorCodes errorCode, String message) {
        super(errorCode, message);
    }

    public EmailFormatException(ErrorCodes errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public EmailFormatException(ErrorCodes errorCode, Throwable cause) {
        super(errorCode, cause);
    }
}
