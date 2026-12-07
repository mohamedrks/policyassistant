package com.example.policyassistant.client.controller;

import java.net.URI;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.example.policyassistant.client.domain.Client;
import com.example.policyassistant.client.dto.ClientResponse;
import com.example.policyassistant.client.dto.CreateClientRequest;
import com.example.policyassistant.client.dto.UpdateClientRequest;
import com.example.policyassistant.client.service.ClientService;

/** Provides HTTP endpoints for client operations. */
@RestController
@RequestMapping("/api/v1/clients")
public class ClientController {

	private final ClientService clientService;

	/**
	 * Creates the controller with its service dependency.
	 *
	 * @param clientService the client service
	 */
	public ClientController(ClientService clientService) {
		this.clientService = clientService;
	}

	/**
	 * Creates a client.
	 *
	 * @param request the validated client creation request
	 * @return the created client and its resource location
	 */
	@PostMapping
	public ResponseEntity<ClientResponse> createClient(@Valid @RequestBody CreateClientRequest request) {
		Client client = clientService.createClient(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(client.getId())
				.toUri();
		return ResponseEntity.created(location).body(toResponse(client));
	}

	/**
	 * Retrieves a client by its identifier.
	 *
	 * @param id the client UUID
	 * @return the matching client
	 */
	@GetMapping("/{id}")
	public ClientResponse getClient(@PathVariable UUID id) {
		return toResponse(clientService.getClient(id));
	}

	/**
	 * Replaces the editable details of a client.
	 *
	 * @param id the client UUID
	 * @param request the validated client update request
	 * @return the updated client
	 */
	@PutMapping("/{id}")
	public ClientResponse updateClient(@PathVariable UUID id, @Valid @RequestBody UpdateClientRequest request) {
		return toResponse(clientService.updateClient(id, request));
	}

	private ClientResponse toResponse(Client client) {
		return new ClientResponse(
				client.getId(),
				client.getName(),
				client.getEmail(),
				client.getPhone());
	}
}
