package com.ibanfirst.forex.domain.exception;

/**
 * Exception thrown when trade parsing fails due to business logic errors
 */
public class TradeParsingException extends ForexEmailParserException {

    public TradeParsingException(ErrorCodes errorCode) {
        super(errorCode);
    }

    public TradeParsingException(ErrorCodes errorCode, String message) {
        super(errorCode, message);
    }

    public TradeParsingException(ErrorCodes errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public TradeParsingException(ErrorCodes errorCode, Throwable cause) {
        super(errorCode, cause);
    }
}
