package com.ibanfirst.forex.domain.service;

import com.ibanfirst.forex.domain.exception.TradeParsingException;
import com.ibanfirst.forex.domain.model.EmailContent;
import com.ibanfirst.forex.domain.model.Trade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TradeParserTest {

	private TradeParser tradeParser;

	@BeforeEach
	void setUp() {
		tradeParser = new TradeParser();
	}

	@Test
	@DisplayName("Should parse EUR to USD trade correctly")
	void shouldParseEurToUsdTrade() {
		// Given
		String subject = "FOREX Deal - 03/08/2021 (OUR REF : 624916107)";
		String body = """
            FROM: PARTNER LTD, LONDON, UK
            TO: IBANFIRST SA
            
            HEREBY WE CONFIRM FOREX DD: 03/08/2021
            WE SELL: EUR 65,948.79
            WE BUY: USD 78,361.67
            RATE: 1.18822000
            VALUE DATE: 05/08/2021
            OUR PAYMENT: SSI
            YOUR PAYMENT: SSI
            """;

		EmailContent emailContent = new EmailContent(subject, body);

		// When
		Trade trade = tradeParser.parse(emailContent);

		// Then
		assertThat(trade.getReference()).isEqualTo("624916107");
		assertThat(trade.getTradeDate()).isEqualTo(LocalDate.of(2021, 8, 3));
		assertThat(trade.getSymbol()).isEqualTo("EURUSD");
		assertThat(trade.getCurrency()).isEqualTo("EUR");
		assertThat(trade.getAmount()).isEqualByComparingTo(new BigDecimal("65948.79"));
		assertThat(trade.getAmountCounterValue()).isEqualByComparingTo(new BigDecimal("78361.67"));
		assertThat(trade.getRate()).isEqualByComparingTo(new BigDecimal("1.18822000"));
		assertThat(trade.getValueDate()).isEqualTo(LocalDate.of(2021, 8, 5));
	}

	@Test
	@DisplayName("Should parse CNH to EUR trade correctly")
	void shouldParseCnhToEurTrade() {
		// Given
		String subject = "FOREX Deal - 03/08/2021 (OUR REF : 624916332)";
		String body = """
            FROM: PARTNER LTD, LONDON, UK
            TO: IBANFIRST SA
            
            HEREBY WE CONFIRM FOREX DD: 03/08/2021
            WE SELL: CNH 300,864.14
            WE BUY: EUR 39,188.54
            RATE: 7.67735000
            VALUE DATE: 05/08/2021
            OUR PAYMENT: SSI
            YOUR PAYMENT: SSI
            """;

		EmailContent emailContent = new EmailContent(subject, body);

		// When
		Trade trade = tradeParser.parse(emailContent);

		// Then
		assertThat(trade.getReference()).isEqualTo("624916332");
		assertThat(trade.getSymbol()).isEqualTo("EURCNH");
		assertThat(trade.getCurrency()).isEqualTo("CNH");
		assertThat(trade.getAmount()).isEqualByComparingTo(new BigDecimal("300864.14"));
		assertThat(trade.getAmountCounterValue()).isEqualByComparingTo(new BigDecimal("39188.54"));
		assertThat(trade.getRate()).isEqualByComparingTo(new BigDecimal("7.67735"));
	}

	@Test
	@DisplayName("Should throw exception when reference is missing")
	void shouldThrowExceptionWhenReferenceIsMissing() {
		// Given
		String subject = "FOREX Deal - 03/08/2021";
		String body = """
            FROM: PARTNER LTD, LONDON, UK
            TO: IBANFIRST SA
            
            HEREBY WE CONFIRM FOREX DD: 03/08/2021
            WE SELL: EUR 65,948.79
            WE BUY: USD 78,361.67
            RATE: 1.18822000
            VALUE DATE: 05/08/2021
            """;

		EmailContent emailContent = new EmailContent(subject, body);

		// When & Then
		assertThatThrownBy(() -> tradeParser.parse(emailContent))
				.isInstanceOf(TradeParsingException.class)
				.hasMessageContaining("Could not extract reference");
	}

	@Test
	@DisplayName("Should handle amounts with different decimal separators")
	void shouldHandleAmountsWithDifferentDecimalSeparators() {
		// Given
		String subject = "FOREX Deal - 15/12/2021 (OUR REF : 999999999)";
		String body = """
            FROM: PARTNER LTD, LONDON, UK
            TO: IBANFIRST SA
            
            HEREBY WE CONFIRM FOREX DD: 15/12/2021
            WE SELL: GBP 1,234,567.89
            WE BUY: EUR 1,456,789.01
            RATE: 1.180000000
            VALUE DATE: 17/12/2021
            """;

		EmailContent emailContent = new EmailContent(subject, body);

		// When
		Trade trade = tradeParser.parse(emailContent);

		// Then
		assertThat(trade.getCurrency()).isEqualTo("GBP");
		assertThat(trade.getAmount()).isEqualByComparingTo(new BigDecimal("1234567.89"));
		assertThat(trade.getAmountCounterValue()).isEqualByComparingTo(new BigDecimal("1456789.01"));
	}

}
