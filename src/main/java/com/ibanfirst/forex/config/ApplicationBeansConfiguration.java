package com.ibanfirst.forex.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ibanfirst.forex.application.port.out.EmailReader;
import com.ibanfirst.forex.application.service.ParseTradeService;
import com.ibanfirst.forex.domain.service.TradeParser;
import com.ibanfirst.forex.infrastructure.adapter.out.FileSystemEmailReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationBeansConfiguration {

	@Bean
	public TradeParser tradeParser() {
		return new TradeParser();
	}

	@Bean
	@Qualifier("FileSystemEmailReader")
	public EmailReader emailReader() {
		return new FileSystemEmailReader();
	}

	@Bean
	public ParseTradeService parseTradeService(EmailReader emailReader, TradeParser tradeParser) {
		return new ParseTradeService(emailReader, tradeParser);
	}

	@Bean
	public ObjectMapper objectMapper() {
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
		return objectMapper;
	}
}
