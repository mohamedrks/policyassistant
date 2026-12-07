package com.example.policyassistant;

import org.springframework.boot.SpringApplication;

/** Test launcher that starts the application with its Testcontainers configuration. */
public class TestPolicyAssistantApplication {

	/**
	 * Starts the test application using the Testcontainers configuration.
	 *
	 * @param args command-line application arguments
	 */
	public static void main(String[] args) {
		SpringApplication.from(PolicyAssistantApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
