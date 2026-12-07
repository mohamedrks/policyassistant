package com.example.policyassistant.client.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.policyassistant.client.domain.Client;
import com.example.policyassistant.client.dto.CreateClientRequest;
import com.example.policyassistant.client.dto.UpdateClientRequest;
import com.example.policyassistant.client.repository.ClientRepository;

/** Provides client operations. */
@Service
public class ClientService {

	private final ClientRepository clientRepository;

	/**
	 * Creates the service with its persistence dependency.
	 *
	 * @param clientRepository the client repository
	 */
	public ClientService(ClientRepository clientRepository) {
		this.clientRepository = clientRepository;
	}

	/**
	 * Persists a client from a validated request.
	 *
	 * @param request the validated client creation request
	 * @return the persisted client
	 */
	@Transactional
	public Client createClient(CreateClientRequest request) {
		Client client = new Client(request.name(), request.email(), request.phone());
		return clientRepository.save(client);
	}

	/**
	 * Retrieves a client by its identifier.
	 *
	 * @param id the client UUID
	 * @return the matching client
	 * @throws ClientNotFoundException if no client has the given identifier
	 */
	@Transactional(readOnly = true)
	public Client getClient(UUID id) {
		return clientRepository.findById(id)
				.orElseThrow(() -> new ClientNotFoundException(id));
	}

	/**
	 * Replaces the editable details of an existing client.
	 *
	 * @param id the client UUID
	 * @param request the validated client update request
	 * @return the updated client
	 * @throws ClientNotFoundException if no client has the given identifier
	 */
	@Transactional
	public Client updateClient(UUID id, UpdateClientRequest request) {
		Client client = getClient(id);
		client.update(request.name(), request.email(), request.phone());
		return clientRepository.saveAndFlush(client);
	}
}
