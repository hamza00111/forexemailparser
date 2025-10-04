package com.ibanfirst.forex.application.service;

import com.ibanfirst.forex.application.port.out.EmailReader;
import com.ibanfirst.forex.domain.exception.ReadFileException;
import com.ibanfirst.forex.domain.exception.TradeParsingException;
import com.ibanfirst.forex.domain.model.Trade;
import com.ibanfirst.forex.domain.service.TradeParser;
import lombok.Setter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParseTradeServiceTest {

	private ParseTradeService parseTradeService;
	private EmailReaderStub emailReaderStub;

	@BeforeEach
	void setUp() {
		emailReaderStub = new EmailReaderStub();
		TradeParser tradeParser = new TradeParser();
		parseTradeService = new ParseTradeService(emailReaderStub, tradeParser);
	}

	@Test
	@DisplayName("Should parse trade from file successfully")
	void shouldParseTradeFromFile() {
		// Given
		String filePath = "/test/email.txt";
		String emailContent = """
            Subject:
            FOREX Deal - 03/08/2021 (OUR REF : 624916107)
            
            Body:
            FROM: PARTNER LTD, LONDON, UK
            TO: IBANFIRST SA
            
            HEREBY WE CONFIRM FOREX DD: 03/08/2021
            WE SELL: EUR 65,948.79
            WE BUY: USD 78,361.67
            RATE: 1.18822000
            VALUE DATE: 05/08/2021
            """;

		emailReaderStub.addEmailContent(filePath, emailContent);

		// When
		Trade trade = parseTradeService.parseTradeFromFile(filePath);

		// Then
		assertThat(trade).isNotNull();
		assertThat(trade.getReference()).isEqualTo("624916107");
		assertThat(trade.getCurrency()).isEqualTo("EUR");
	}

	@Test
	@DisplayName("Should throw exception for null file path")
	void shouldThrowExceptionForNullFilePath() {
		// When & Then
		assertThatThrownBy(() -> parseTradeService.parseTradeFromFile(null))
				.isInstanceOf(ReadFileException.class)
				.hasMessageContaining("File path cannot be null or empty");
	}

	@Test
	@DisplayName("Should throw exception when email reader fails")
	void shouldThrowExceptionWhenEmailReaderFails() {
		// Given
		String filePath = "/nonexistent/file.txt";
		emailReaderStub.setShouldThrowException(true);

		// When & Then
		assertThatThrownBy(() -> parseTradeService.parseTradeFromFile(filePath))
				.isInstanceOf(TradeParsingException.class)
				.hasMessageContaining("Failed to parse trade from file");
	}

	@Setter
	private static class EmailReaderStub implements EmailReader {
		private final java.util.Map<String, String> emailContents = new java.util.HashMap<>();
		private boolean shouldThrowException = false;

		public void addEmailContent(String path, String content) {
			emailContents.put(path, content);
		}

		@Override
		public String readEmailContent(String sourceIdentifier) {
			if (shouldThrowException) {
				throw new RuntimeException("Simulated read error");
			}
			String content = emailContents.get(sourceIdentifier);
			if (content == null) {
				throw new RuntimeException("Email not found: " + sourceIdentifier);
			}
			return content;
		}
	}
}
