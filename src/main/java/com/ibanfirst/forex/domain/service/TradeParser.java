package com.ibanfirst.forex.domain.service;

import com.ibanfirst.forex.domain.exception.ErrorCodes;
import com.ibanfirst.forex.domain.exception.TradeParsingException;
import com.ibanfirst.forex.domain.model.EmailContent;
import com.ibanfirst.forex.domain.model.Trade;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Domain service responsible for parsing trade confirmations from email content
 * This contains the core business logic for extracting trade information
 */
@Slf4j
public class TradeParser {

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private static final Pattern REFERENCE_PATTERN = Pattern.compile("OUR REF\\s*:\\s*(\\d+)");
	private static final Pattern TRADE_DATE_PATTERN = Pattern.compile("FOREX DD:\\s*(\\d{2}/\\d{2}/\\d{4})");
	private static final Pattern WE_SELL_PATTERN = Pattern.compile("WE SELL:\\s*([A-Z]{3})\\s*([\\d,]+\\.\\d+)");
	private static final Pattern WE_BUY_PATTERN = Pattern.compile("WE BUY:\\s*([A-Z]{3})\\s*([\\d,]+\\.\\d+)");
	private static final Pattern RATE_PATTERN = Pattern.compile("RATE:\\s*([\\d.]+)");
	private static final Pattern VALUE_DATE_PATTERN = Pattern.compile("VALUE DATE:\\s*(\\d{2}/\\d{2}/\\d{4})");

	/**
	 * Parse trade information from email content
	 *
	 * @param emailContent the email to parse
	 * @return parsed Trade object
	 * @throws TradeParsingException if parsing fails
	 */
	public Trade parse(EmailContent emailContent) {
		if (emailContent == null) {
			throw new TradeParsingException(ErrorCodes.INVALID_INPUT, "Email content cannot be null");
		}

		String content = emailContent.getSubject() + "\n" + emailContent.getBody();
		log.info("Extracting trade from email content:\n{}", content);

		try {
			// Extract all fields with proper error handling
			String reference = extractReference(content);
			LocalDate tradeDate = extractTradeDate(content);
			LocalDate valueDate = extractValueDate(content);
			BigDecimal rate = extractRate(content);

			// Extract currency amounts (Partner perspective - we need to reverse)
			CurrencyAmount partnerSells = extractWeSell(content);
			CurrencyAmount partnerBuys = extractWeBuy(content);

			// From iBanFirst perspective:
			// Partner sells = iBanFirst buys
			// Partner buys = iBanFirst sells
			String ibanfirstBuysCurrency = partnerSells.currency;
			BigDecimal ibanfirstBuysAmount = partnerSells.amount;
			String ibanfirstSellsCurrency = partnerBuys.currency;
			BigDecimal ibanfirstSellsAmount = partnerBuys.amount;

			// Determine symbol based on what iBanFirst is buying vs selling
			String symbol = determineSymbol(ibanfirstBuysCurrency, ibanfirstSellsCurrency,
					ibanfirstBuysAmount, ibanfirstSellsAmount, rate);

			Trade trade = Trade.builder()
					.reference(reference)
					.tradeDate(tradeDate)
					.symbol(symbol)
					.currency(ibanfirstBuysCurrency)
					.amount(ibanfirstBuysAmount)
					.amountCounterValue(ibanfirstSellsAmount)
					.rate(rate)
					.valueDate(valueDate)
					.build();

			log.info("Successfully parsed trade with reference: {}", reference);
			return trade;
		} catch (TradeParsingException e) {
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error during trade parsing", e);
			throw new TradeParsingException(ErrorCodes.TRADE_PARSING_ERROR, "Unexpected error during trade parsing: " + e.getMessage(), e);
		}
	}

	private String extractReference(String content) {
		Matcher matcher = REFERENCE_PATTERN.matcher(content);
		if (matcher.find()) {
			String reference = matcher.group(1);
			log.debug("Extracted reference: {}", reference);
			return reference;
		}
		throw new TradeParsingException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Could not extract reference from email. Expected format: 'OUR REF: <number>'");
	}

	private LocalDate extractTradeDate(String content) {
		Matcher matcher = TRADE_DATE_PATTERN.matcher(content);
		if (matcher.find()) {
			try {
				LocalDate tradeDate = LocalDate.parse(matcher.group(1), DATE_FORMATTER);
				log.debug("Extracted trade date: {}", tradeDate);
				return tradeDate;
			} catch (DateTimeParseException e) {
				throw new TradeParsingException(ErrorCodes.EMAIL_INVALID_DATE_FORMAT, "Invalid trade date format: " + matcher.group(1) + ". Expected format: dd/MM/yyyy", e);
			}
		}
		throw new TradeParsingException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Could not extract trade date from email. Expected format: 'FOREX DD: dd/MM/yyyy'");
	}

	private LocalDate extractValueDate(String content) {
		Matcher matcher = VALUE_DATE_PATTERN.matcher(content);
		if (matcher.find()) {
			try {
				LocalDate valueDate = LocalDate.parse(matcher.group(1), DATE_FORMATTER);
				log.debug("Extracted value date: {}", valueDate);
				return valueDate;
			} catch (DateTimeParseException e) {
				throw new TradeParsingException(ErrorCodes.EMAIL_INVALID_DATE_FORMAT, "Invalid value date format: " + matcher.group(1) + ". Expected format: dd/MM/yyyy", e);
			}
		}
		throw new TradeParsingException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Could not extract value date from email. Expected format: 'VALUE DATE: dd/MM/yyyy'");
	}

	private BigDecimal extractRate(String content) {
		Matcher matcher = RATE_PATTERN.matcher(content);
		if (matcher.find()) {
			try {
				BigDecimal rate = new BigDecimal(matcher.group(1));
				log.debug("Extracted rate: {}", rate);
				return rate;
			} catch (NumberFormatException e) {
				throw new TradeParsingException(ErrorCodes.EMAIL_INVALID_RATE_FORMAT, "Invalid rate format: " + matcher.group(1), e);
			}
		}
		throw new TradeParsingException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Could not extract rate from email. Expected format: 'RATE: <decimal_number>'");
	}

	private CurrencyAmount extractWeSell(String content) {
		Matcher matcher = WE_SELL_PATTERN.matcher(content);
		if (matcher.find()) {
			try {
				String currency = matcher.group(1);
				String amountStr = matcher.group(2).replace(",", "");
				BigDecimal amount = new BigDecimal(amountStr);
				log.debug("Extracted WE SELL: {} {}", currency, amount);
				return new CurrencyAmount(currency, amount);
			} catch (NumberFormatException e) {
				throw new TradeParsingException(ErrorCodes.EMAIL_INVALID_AMOUNT_FORMAT, "Invalid amount format in WE SELL: " + matcher.group(2), e);
			}
		}
		throw new TradeParsingException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Could not extract 'WE SELL' information from email. Expected format: 'WE SELL: <CURRENCY> <amount>'");
	}

	private CurrencyAmount extractWeBuy(String content) {
		Matcher matcher = WE_BUY_PATTERN.matcher(content);
		if (matcher.find()) {
			try {
				String currency = matcher.group(1);
				String amountStr = matcher.group(2).replace(",", "");
				BigDecimal amount = new BigDecimal(amountStr);
				log.debug("Extracted WE BUY: {} {}", currency, amount);
				return new CurrencyAmount(currency, amount);
			} catch (NumberFormatException e) {
				throw new TradeParsingException(ErrorCodes.EMAIL_INVALID_AMOUNT_FORMAT, "Invalid amount format in WE BUY: " + matcher.group(2), e);
			}
		}
		throw new TradeParsingException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Could not extract 'WE BUY' information from email. Expected format: 'WE BUY: <CURRENCY> <amount>'");
	}

	/**
	 * Determine the currency pair symbol based on amounts and rate
	 * The symbol format is [base_currency][quote_currency]
	 * We need to figure out which currency is base and which is quote
	 */
	private String determineSymbol(String buysCurrency, String sellsCurrency,
								   BigDecimal buysAmount, BigDecimal sellsAmount,
								   BigDecimal rate) {

		// Try both possible combinations and see which one matches the rate
		String option1 = sellsCurrency + buysCurrency;  // sells is base, buys is quote
		String option2 = buysCurrency + sellsCurrency;  // buys is base, sells is quote

		try {
			BigDecimal calculatedRate1 = buysAmount.divide(sellsAmount, 8, RoundingMode.HALF_UP);

			BigDecimal calculatedRate2 = sellsAmount.divide(buysAmount, 8, RoundingMode.HALF_UP);

			BigDecimal tolerance = new BigDecimal("0.0001");

			if (rate.subtract(calculatedRate1).abs().compareTo(tolerance) < 0) {
				log.debug("Determined symbol: {} (option 1)", option1);
				return option1;
			} else if (rate.subtract(calculatedRate2).abs().compareTo(tolerance) < 0) {
				log.debug("Determined symbol: {} (option 2)", option2);
				return option2;
			} else {
				if ("EUR".equals(sellsCurrency)) {
					log.debug("Using EUR-first convention: {}", sellsCurrency + buysCurrency);
					return sellsCurrency + buysCurrency;
				} else if ("EUR".equals(buysCurrency)) {
					log.debug("Using EUR-first convention: {}", buysCurrency + sellsCurrency);
					return buysCurrency + sellsCurrency;
				}
				String alphabeticalSymbol = sellsCurrency.compareTo(buysCurrency) < 0 ?
						sellsCurrency + buysCurrency :
						buysCurrency + sellsCurrency;
				log.debug("Using alphabetical convention: {}", alphabeticalSymbol);
				return alphabeticalSymbol;
			}
		} catch (ArithmeticException e) {
			throw new TradeParsingException(ErrorCodes.TRADE_INVALID_SYMBOL, "Cannot determine currency symbol due to calculation error", e);
		}
	}

	private record CurrencyAmount(String currency, BigDecimal amount) {
	}
}
