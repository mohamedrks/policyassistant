package com.example.policyassistant.common.error;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ValidationController.class)
@Import(ApiExceptionHandler.class)
class ApiExceptionHandlerTests {

	private final MockMvc mockMvc;

	@Autowired
	ApiExceptionHandlerTests(MockMvc mockMvc) {
		this.mockMvc = mockMvc;
	}

	@Test
	void invalidBody_whenNameBlank_returnsValidationProblemDetail() throws Exception {
		mockMvc.perform(post("/__test/validation")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.detail").value("The request contains invalid values."))
				.andExpect(jsonPath("$.errors[0].field").value("name"))
				.andExpect(jsonPath("$.errors[0].message").value("must not be blank"))
				.andExpect(jsonPath("$.errors[0].rejectedValue").doesNotExist());
	}

	@Test
	void malformedJson_returnsProblemDetail() throws Exception {
		mockMvc.perform(post("/__test/validation")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Malformed request"))
				.andExpect(jsonPath("$.detail").value("The request body is invalid or malformed."));
	}

}

@RestController
class ValidationController {

	/**
	 * Accepts a test request to exercise validation handling.
	 *
	 * @param request the test request
	 */
	@PostMapping("/__test/validation")
	public void submit(@Valid @RequestBody TestRequest request) {
	}
}

record TestRequest(@NotBlank String name) {
}
