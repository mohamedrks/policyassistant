package com.example.policyassistant.client.service;

import java.util.UUID;

/** Indicates that a requested client does not exist. */
public class ClientNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Creates the exception for a missing client.
	 *
	 * @param id the missing client UUID
	 */
	public ClientNotFoundException(UUID id) {
		super("Client with id '%s' was not found.".formatted(id));
	}
}
