package com.ibanfirst.forex.domain.model;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Trade {

	@EqualsAndHashCode.Include
	private final String reference;
	private final LocalDate tradeDate;
	private final String symbol;
	private final String currency;
	private final BigDecimal amount;
	private final BigDecimal amountCounterValue;
	private final BigDecimal rate;
	private final LocalDate valueDate;

	@Builder
	private Trade(String reference,
				  LocalDate tradeDate,
				  String symbol,
				  String currency,
				  BigDecimal amount,
				  BigDecimal amountCounterValue,
				  BigDecimal rate,
				  LocalDate valueDate) {
		this.reference = Objects.requireNonNull(reference, "Reference cannot be null");
		this.tradeDate = Objects.requireNonNull(tradeDate, "Trade date cannot be null");
		this.symbol = Objects.requireNonNull(symbol, "Symbol cannot be null");
		this.currency = Objects.requireNonNull(currency, "Currency cannot be null");
		this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
		this.amountCounterValue = Objects.requireNonNull(amountCounterValue,
				"Amount counter value cannot be null");
		this.rate = Objects.requireNonNull(rate, "Rate cannot be null");
		this.valueDate = Objects.requireNonNull(valueDate, "Value date cannot be null");

		validateSymbol();
		validateAmounts();
	}

	private void validateSymbol() {
		if (symbol.length() != 6) {
			throw new IllegalArgumentException("Symbol must be exactly 6 characters");
		}
	}

	private void validateAmounts() {
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount must be positive");
		}
		if (amountCounterValue.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount counter value must be positive");
		}
		if (rate.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Rate must be positive");
		}
	}

}
