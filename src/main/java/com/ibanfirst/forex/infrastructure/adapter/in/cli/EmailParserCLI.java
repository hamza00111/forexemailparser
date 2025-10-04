package com.ibanfirst.forex.infrastructure.adapter.in.cli;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ibanfirst.forex.application.port.in.ParseTradeUseCase;
import com.ibanfirst.forex.domain.exception.*;
import com.ibanfirst.forex.domain.model.Trade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class EmailParserCLI implements CommandLineRunner {

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private final ParseTradeUseCase parseTradeUseCase;
	private final ObjectMapper objectMapper;

	public EmailParserCLI(ParseTradeUseCase parseTradeUseCase, ObjectMapper objectMapper) {
		this.parseTradeUseCase = parseTradeUseCase;
		this.objectMapper = objectMapper;
	}

	public void run(String... args) {
		if (args.length == 0) {
			return;
		}

		try {
			String filePath = args[0];
			Trade trade = parseTradeUseCase.parseTradeFromFile(filePath);

			Map<String, Object> output = convertToJsonOutput(trade);
			String json = objectMapper.writeValueAsString(output);

			System.out.println(json);
			System.exit(0);
		} catch (ReadFileException e) {
			handleFileError(e);
		} catch (EmailFormatException e) {
			handleEmailFormatError(e);
		} catch (TradeParsingException e) {
			handleTradeParsingError(e);
		} catch (ForexEmailParserException e) {
			handleGenericForexError(e);
		} catch (Exception e) {
			handleUnexpectedError(e);
		}
	}

	private void handleFileError(ReadFileException e) {
		ErrorCodes errorCode = e.getErrorCode();
		switch (errorCode) {
			case FILE_NOT_FOUND -> {
				System.err.println("Error: File not found");
				System.err.println("Please check that the file path is correct and the file exists.");
			}
			case FILE_ACCESS_DENIED -> {
				System.err.println("Error: Access denied to file");
				System.err.println("Please check file permissions or run with appropriate privileges.");
			}
			case INVALID_INPUT -> {
				System.err.println("Error: Invalid file path");
				System.err.println("Please provide a valid file path.");
			}
			default -> {
				System.err.println("Error: File reading failed");
				System.err.println("Details: " + e.getMessage());
			}
		}
		System.err.println("Error Code: " + errorCode.getCode());
		System.exit(1);
	}

	private void handleEmailFormatError(EmailFormatException e) {
		ErrorCodes errorCode = e.getErrorCode();
		switch (errorCode) {
			case EMAIL_FORMAT_INVALID -> {
				System.err.println("Error: Invalid email format");
				System.err.println("The file does not contain a valid email format.");
				System.err.println("Expected format: 'Subject: <subject>\\nBody: <body>'");
			}
			case EMAIL_MISSING_REQUIRED_FIELD -> {
				System.err.println("Error: Required email field missing");
				System.err.println("The email is missing required information (subject or body).");
			}
			case EMAIL_INVALID_DATE_FORMAT -> {
				System.err.println("Error: Invalid date format in email");
				System.err.println("Expected date format: dd/MM/yyyy");
			}
			case EMAIL_INVALID_AMOUNT_FORMAT -> {
				System.err.println("Error: Invalid amount format in email");
				System.err.println("Please check the currency amounts in the email.");
			}
			case EMAIL_INVALID_RATE_FORMAT -> {
				System.err.println("Error: Invalid exchange rate format in email");
				System.err.println("Please check the exchange rate value in the email.");
			}
			default -> {
				System.err.println("Error: Email format problem");
				System.err.println("Details: " + e.getMessage());
			}
		}
		System.err.println("Error Code: " + errorCode.getCode());
		System.exit(2);
	}

	private void handleTradeParsingError(TradeParsingException e) {
		ErrorCodes errorCode = e.getErrorCode();
		switch (errorCode) {
			case TRADE_INVALID_SYMBOL -> {
				System.err.println("Error: Cannot determine currency symbol");
				System.err.println("The trade information contains inconsistent currency data.");
			}
			case TRADE_INVALID_CURRENCY -> {
				System.err.println("Error: Invalid currency code");
				System.err.println("Please check the currency codes in the email.");
			}
			case TRADE_AMOUNT_MISMATCH -> {
				System.err.println("Error: Trade amount calculation mismatch");
				System.err.println("The amounts and rate do not match expected calculations.");
			}
			default -> {
				System.err.println("Error: Trade parsing failed");
				System.err.println("Details: " + e.getMessage());
			}
		}
		System.err.println("Error Code: " + errorCode.getCode());
		System.exit(3);
	}

	private void handleGenericForexError(ForexEmailParserException e) {
		System.err.println("Error: Application error");
		System.err.println("Details: " + e.getMessage());
		System.err.println("Error Code: " + e.getErrorCode().getCode());
		System.exit(4);
	}

	private void handleUnexpectedError(Exception e) {
		System.err.println("Error: Unexpected system error");
		System.err.println("An unexpected error occurred while processing the file.");
		System.err.println("Details: " + e.getMessage());
		System.err.println("Error Code: " + ErrorCodes.INTERNAL_ERROR.getCode());
		System.exit(5);
	}

	private Map<String, Object> convertToJsonOutput(Trade trade) {
		Map<String, Object> output = new HashMap<>();

		output.put("reference", trade.getReference());
		output.put("tradeDate", trade.getTradeDate().format(formatter));
		output.put("symbol", trade.getSymbol());
		output.put("currency", trade.getCurrency());
		output.put("amount", trade.getAmount());
		output.put("amountCounterValue", trade.getAmountCounterValue());
		output.put("rate", trade.getRate());
		output.put("valueDate", trade.getValueDate().format(formatter));

		return output;
	}
}
