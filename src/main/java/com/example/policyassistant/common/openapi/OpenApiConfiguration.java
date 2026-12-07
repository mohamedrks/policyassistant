package com.example.policyassistant.common.openapi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/** Configures the general information shown in the generated OpenAPI specification. */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {

	/**
	 * Describes the API for the OpenAPI specification and Swagger UI.
	 *
	 * @return the OpenAPI metadata
	 */
	@Bean
	public OpenAPI policyAssistantOpenApi() {
		return new OpenAPI().info(new Info()
				.title("Policy Assistant API")
				.version("v1")
				.description("Learning demo for simulated motor insurance policies. "
						+ "Synthetic data only; prices and coverages are fictional."));
	}
}
