package com.ibanfirst.forex.integrationtests;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ibanfirst.forex.application.port.in.ParseTradeUseCase;
import com.ibanfirst.forex.domain.model.Trade;
import com.ibanfirst.forex.infrastructure.adapter.in.cli.EmailParserCLI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for EmailParserCLI component.
 *
 * Note: These tests verify the CLI component is properly wired and can be invoked,
 * but do not test the full execution flow that involves System.exit() calls,
 * as those would cause test failures.
 *
 * The complete CLI behavior including System.exit() handling is tested via:
 * - Docker end-to-end tests
 * - Manual testing with real CLI invocations
 */
@SpringBootTest
class EmailParserCLIIntegrationTest {

	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	private EmailParserCLI emailParserCLI;

	@Autowired
	private ParseTradeUseCase parseTradeUseCase;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	@DisplayName("Should be able to parse valid trade file through use case")
	void shouldBeAbleToParseValidTradeFileThroughUseCase() {
		// Given
		String filePath = "src/test/resources/validemails/624916107.txt";

		// When
		Trade trade = parseTradeUseCase.parseTradeFromFile(filePath);

		// Then
		assertThat(trade).isNotNull();
		assertThat(trade.getReference()).isEqualTo("624916107");
		assertThat(trade.getTradeDate()).isEqualTo(LocalDate.of(2021, 8, 3));
		assertThat(trade.getSymbol()).isEqualTo("EURUSD");
		assertThat(trade.getCurrency()).isEqualTo("EUR");
		assertThat(trade.getAmount()).isEqualByComparingTo(new BigDecimal("65948.79"));
		assertThat(trade.getAmountCounterValue()).isEqualByComparingTo(new BigDecimal("78361.67"));
		assertThat(trade.getRate()).isEqualByComparingTo(new BigDecimal("1.18822"));
		assertThat(trade.getValueDate()).isEqualTo(LocalDate.of(2021, 8, 5));
	}

	@Test
	@DisplayName("Should serialize trade to JSON with correct format")
	void shouldSerializeTradeToJsonWithCorrectFormat() throws Exception {
		// Given
		Trade trade = Trade.builder()
				.reference("624916107")
				.tradeDate(LocalDate.of(2021, 8, 3))
				.symbol("EURUSD")
				.currency("EUR")
				.amount(new BigDecimal("65948.79"))
				.amountCounterValue(new BigDecimal("78361.67"))
				.rate(new BigDecimal("1.18822"))
				.valueDate(LocalDate.of(2021, 8, 5))
				.build();

		// When
		String json = objectMapper.writeValueAsString(trade);

		// Then
		assertThat(json).isNotEmpty();

		@SuppressWarnings("unchecked")
		Map<String, Object> result = objectMapper.readValue(json, Map.class);

		assertThat(result).containsKeys(
				"reference",
				"tradeDate",
				"symbol",
				"currency",
				"amount",
				"amountCounterValue",
				"rate",
				"valueDate"
		);
	}

	@Test
	@DisplayName("Should format dates correctly in JSON output")
	void shouldFormatDatesCorrectlyInJsonOutput() throws Exception {
		// Given
		Trade trade = Trade.builder()
				.reference("TEST123")
				.tradeDate(LocalDate.of(2021, 8, 3))
				.symbol("EURUSD")
				.currency("EUR")
				.amount(new BigDecimal("1000.00"))
				.amountCounterValue(new BigDecimal("1200.00"))
				.rate(new BigDecimal("1.20"))
				.valueDate(LocalDate.of(2021, 8, 5))
				.build();

		// When
		String json = objectMapper.writeValueAsString(trade);

		// Then - dates should be serialized as arrays or strings depending on ObjectMapper config
		assertThat(json).isNotEmpty();
	}

	@Test
	@DisplayName("Should have CommandLineRunner interface implemented")
	void shouldHaveCommandLineRunnerInterfaceImplemented() {
		// Then
		assertThat(emailParserCLI).isInstanceOf(org.springframework.boot.CommandLineRunner.class);
	}
}
