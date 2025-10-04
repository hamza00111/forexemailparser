package com.ibanfirst.forex.infrastructure.adapter.in.rest;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ibanfirst.forex.domain.model.Trade;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class TradeResponse {

	@JsonProperty("reference")
	private String reference;

	@JsonProperty("tradeDate")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate tradeDate;

	@JsonProperty("symbol")
	private String symbol;

	@JsonProperty("currency")
	private String currency;

	@JsonProperty("amount")
	private BigDecimal amount;

	@JsonProperty("amountCounterValue")
	private BigDecimal amountCounterValue;

	@JsonProperty("rate")
	private BigDecimal rate;

	@JsonProperty("valueDate")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate valueDate;

	// Constructor, getters and setters
	public TradeResponse() {}

	public static TradeResponse fromDomain(Trade trade) {
		TradeResponse response = new TradeResponse();
		response.reference = trade.getReference();
		response.tradeDate = trade.getTradeDate();
		response.symbol = trade.getSymbol();
		response.currency = trade.getCurrency();
		response.amount = trade.getAmount();
		response.amountCounterValue = trade.getAmountCounterValue();
		response.rate = trade.getRate();
		response.valueDate = trade.getValueDate();
		return response;
	}
}
