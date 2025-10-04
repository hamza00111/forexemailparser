package com.ibanfirst.forex.infrastructure.adapter.in.rest;

import com.ibanfirst.forex.application.port.in.ParseTradeUseCase;
import com.ibanfirst.forex.domain.model.Trade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/trades")
@RequiredArgsConstructor
@Slf4j
public class ParseTradeController {

    private final ParseTradeUseCase parseTradeUseCase;

    @PostMapping("/parse")
    public ResponseEntity<TradeResponse> parseTrade(@Valid @RequestBody ParseTradeRequest request) {
        log.info("Received request to parse trade from file: {}", request.filePath());

        Trade trade = parseTradeUseCase.parseTradeFromFile(request.filePath());

        TradeResponse response = new TradeResponse(
            trade.getReference(),
            trade.getTradeDate().toString(),
            trade.getSymbol(),
            trade.getCurrency(),
            trade.getAmount(),
            trade.getAmountCounterValue(),
            trade.getRate(),
            trade.getValueDate().toString()
        );

        return ResponseEntity.ok(response);
    }

    public record ParseTradeRequest(String filePath) {}

    public record TradeResponse(
        String reference,
        String tradeDate,
        String symbol,
        String currency,
        java.math.BigDecimal amount,
        java.math.BigDecimal amountCounterValue,
        java.math.BigDecimal rate,
        String valueDate
    ) {}
}
