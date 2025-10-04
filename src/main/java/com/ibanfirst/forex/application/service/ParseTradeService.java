package com.ibanfirst.forex.application.service;

import com.ibanfirst.forex.application.port.in.ParseTradeUseCase;
import com.ibanfirst.forex.application.port.out.EmailReader;
import com.ibanfirst.forex.domain.exception.EmailFormatException;
import com.ibanfirst.forex.domain.exception.ErrorCodes;
import com.ibanfirst.forex.domain.exception.ReadFileException;
import com.ibanfirst.forex.domain.exception.TradeParsingException;
import com.ibanfirst.forex.domain.model.EmailContent;
import com.ibanfirst.forex.domain.model.Trade;
import com.ibanfirst.forex.domain.service.TradeParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
@Slf4j
public class ParseTradeService implements ParseTradeUseCase {

	private static final Pattern EMAIL_PATTERN = Pattern.compile(
			"Subject:\\s*\n(.*?)\nBody:\\s*\n(.*)",
			Pattern.DOTALL
	);

	private final EmailReader emailReader;
	private final TradeParser tradeParser;

	@Override
	public Trade parseTradeFromFile(String filePath) {
		validateFilePath(filePath);

		try {
			log.info("Parsing trade from file: {}", filePath);
			String rawContent = emailReader.readEmailContent(filePath);
			EmailContent emailContent = parseEmailContent(rawContent);
			Trade trade = tradeParser.parse(emailContent);
			log.info("Successfully parsed trade from file: {} with reference: {}", filePath, trade.getReference());
			return trade;
		} catch (ReadFileException e) {
			log.error("Error while reading file: {}", filePath, e);
			throw e;
		} catch (EmailFormatException | TradeParsingException e) {
			log.error("Business logic error while parsing trade from file: {}", filePath, e);
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error while parsing trade from file: {}", filePath, e);
			throw new TradeParsingException(ErrorCodes.TRADE_PARSING_ERROR, "Failed to parse trade from file: " + filePath, e);
		}
	}

	private void validateFilePath(String filePath) {
		if (filePath == null || filePath.trim().isEmpty()) {
			throw new ReadFileException(ErrorCodes.INVALID_INPUT, "File path cannot be null or empty");
		}
	}

	private EmailContent parseEmailContent(String rawContent) {
		if (rawContent == null || rawContent.trim().isEmpty()) {
			throw new EmailFormatException(ErrorCodes.EMAIL_FORMAT_INVALID, "Email content cannot be null or empty");
		}

		Matcher matcher = EMAIL_PATTERN.matcher(rawContent);

		if (!matcher.find()) {
			log.error("Could not parse email content - invalid format");
			throw new EmailFormatException(ErrorCodes.EMAIL_FORMAT_INVALID, "Could not parse email content - invalid format. Expected format: 'Subject: <subject>\\nBody: <body>'");
		}

		String subject = extractAndValidateSubject(matcher.group(1));
		String body = extractAndValidateBody(matcher.group(2));

		return new EmailContent(subject, body);
	}

	private String extractAndValidateSubject(String subjectContent) {
		if (subjectContent == null) {
			throw new EmailFormatException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Subject content is missing");
		}

		String subject = subjectContent.trim();
		if (subject.isEmpty()) {
			throw new EmailFormatException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Subject cannot be empty");
		}

		log.debug("Extracted subject: {}", subject);
		return subject;
	}

	private String extractAndValidateBody(String bodyContent) {
		if (bodyContent == null) {
			throw new EmailFormatException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Body content is missing");
		}

		String body = bodyContent.trim();
		if (body.isEmpty()) {
			throw new EmailFormatException(ErrorCodes.EMAIL_MISSING_REQUIRED_FIELD, "Body cannot be empty");
		}

		log.debug("Extracted body with {} characters", body.length());
		return body;
	}
}
