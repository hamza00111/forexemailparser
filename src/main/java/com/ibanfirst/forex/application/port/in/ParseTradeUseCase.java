package com.ibanfirst.forex.application.port.in;

import com.ibanfirst.forex.domain.model.Trade;

/**
 * Primary port for parsing trade confirmations
 * This is the input boundary of our hexagonal architecture
 */
public interface ParseTradeUseCase {

	Trade parseTradeFromFile(String filePath);
}
