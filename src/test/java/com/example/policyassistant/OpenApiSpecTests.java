package com.example.policyassistant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiSpecTests {

	private static final Path SPEC_FILE = Path.of("build", "openapi", "openapi.json");

	private final MockMvc mockMvc;

	@Autowired
	OpenApiSpecTests(MockMvc mockMvc) {
		this.mockMvc = mockMvc;
	}

	@Test
	void apiDocs_describeClientEndpointsAndAreWrittenToBuildFolder() throws Exception {
		String spec = mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Policy Assistant API"))
				.andExpect(jsonPath("$.paths['/api/v1/clients'].post").exists())
				.andExpect(jsonPath("$.paths['/api/v1/clients/{id}'].get.responses['404']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/clients/{id}'].put.responses['409']").exists())
				.andReturn().getResponse().getContentAsString();

		Files.createDirectories(SPEC_FILE.getParent());
		Files.writeString(SPEC_FILE, spec);
	}
}
