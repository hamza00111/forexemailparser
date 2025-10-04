package com.ibanfirst.forex.domain.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.Objects;

@Getter
@EqualsAndHashCode
public class EmailContent {

	private final String subject;
	private final String body;

	public EmailContent(String subject, String body) {
		this.subject = Objects.requireNonNull(subject, "Subject cannot be null");
		this.body = Objects.requireNonNull(body, "Body cannot be null");

		if (subject.trim().isEmpty()) {
			throw new IllegalArgumentException("Subject cannot be empty");
		}
		if (body.trim().isEmpty()) {
			throw new IllegalArgumentException("Body cannot be empty");
		}
	}

	@Override
	public String toString() {
		return "EmailContent{" +
				"subject='" + subject + '\'' +
				", bodyLength=" + body.length() +
				'}';
	}
}
