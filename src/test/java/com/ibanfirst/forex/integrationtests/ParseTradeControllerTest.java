package com.ibanfirst.forex.integrationtests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class ParseTradeControllerTest {

	private static final String BASE_PATH = "/api/v1/trades";

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("Should parse trade from file through REST API")
	void shouldParseTradeFromFileThroughRestApi() throws Exception {
		String filePath = "src/test/resources/validemails/624916107.txt";

		String requestBody = """
            {
                "filePath": "%s"
            }
            """.formatted(filePath);

		// When & Then
		mockMvc.perform(post(BASE_PATH + "/parse")
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.reference", is("624916107")))
				.andExpect(jsonPath("$.tradeDate", is("2021-08-03")))
				.andExpect(jsonPath("$.symbol", is("EURUSD")))
				.andExpect(jsonPath("$.currency", is("EUR")))
				.andExpect(jsonPath("$.amount", is(65948.79)))
				.andExpect(jsonPath("$.amountCounterValue", is(78361.67)))
				.andExpect(jsonPath("$.rate", is(1.18822)))
				.andExpect(jsonPath("$.valueDate", is("2021-08-05")));

	}

	@Test
	@DisplayName("Should handle non existent path through REST API")
	void shouldHandleInexistentFilePathThroughRestApi() throws Exception {
		// Given
		String requestBody = """
            {
                "filePath": "/nonexistent/file.txt"
            }
            """;

		// When & Then
		mockMvc.perform(post(BASE_PATH + "/parse")
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code", is("FILE_001")))
				.andExpect(jsonPath("$.message", containsString("File does not exist")));
	}

	@Test
	@DisplayName("Should handle invalid file path through REST API")
	void shouldHandleInvalidFilePathThroughRestApi() throws Exception {
		// Given
		String requestBody = """
            {
                "filePath": "src/test/resources/invalidemails/invalid-email.txt"
            }
            """;

		// When & Then
		mockMvc.perform(post(BASE_PATH + "/parse")
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code", is("EMAIL_001")))
				.andExpect(jsonPath("$.message", containsString("Could not parse email content")));
	}
}
