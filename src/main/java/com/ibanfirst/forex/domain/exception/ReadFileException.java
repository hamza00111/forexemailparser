package com.ibanfirst.forex.domain.exception;

/**
 * Exception thrown when file operations fail
 */
public class ReadFileException extends ForexEmailParserException {

    public ReadFileException(ErrorCodes errorCode) {
        super(errorCode);
    }

    public ReadFileException(ErrorCodes errorCode, String message) {
        super(errorCode, message);
    }

    public ReadFileException(ErrorCodes errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public ReadFileException(ErrorCodes errorCode, Throwable cause) {
        super(errorCode, cause);
    }
}
