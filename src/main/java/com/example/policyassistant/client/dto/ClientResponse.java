package com.example.policyassistant.client.dto;

import java.util.UUID;

/**
 * Client data returned by the API.
 *
 * @param id the client identifier
 * @param name the client's name
 * @param email the client's email address
 * @param phone the client's optional phone number
 */
public record ClientResponse(UUID id, String name, String email, String phone) {
}
