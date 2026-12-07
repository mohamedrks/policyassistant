package com.example.policyassistant.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request data for creating a client.
 *
 * @param name the client's required name
 * @param email the client's required email address
 * @param phone the client's optional phone number
 */
public record CreateClientRequest(
		@NotBlank @Size(max = 120) String name,
		@NotBlank @Email @Size(max = 254) String email,
		@Size(max = 32) String phone) {
}
