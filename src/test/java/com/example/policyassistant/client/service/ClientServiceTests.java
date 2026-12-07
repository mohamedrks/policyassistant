package com.example.policyassistant.client.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import com.example.policyassistant.client.domain.Client;
import com.example.policyassistant.client.dto.CreateClientRequest;
import com.example.policyassistant.client.repository.ClientRepository;

@ExtendWith(MockitoExtension.class)
class ClientServiceTests {

	@Mock
	private ClientRepository clientRepository;

	private ClientService clientService;

	@BeforeEach
	void setUp() {
		clientService = new ClientService(clientRepository);
	}

	@Test
	void createClient_persistsRequestDetails() {
		when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));
		CreateClientRequest request = new CreateClientRequest("Example Client", "example@example.test", null);

		Client created = clientService.createClient(request);

		assertThat(created.getName()).isEqualTo("Example Client");
		assertThat(created.getEmail()).isEqualTo("example@example.test");
		assertThat(created.getPhone()).isNull();
		verify(clientRepository).save(any(Client.class));
	}

	@Test
	void createClient_whenRepositoryFails_propagatesFailure() {
		DataAccessResourceFailureException failure = new DataAccessResourceFailureException("Database unavailable");
		when(clientRepository.save(any(Client.class))).thenThrow(failure);
		CreateClientRequest request = new CreateClientRequest("Example Client", "example@example.test", null);

		assertThatThrownBy(() -> clientService.createClient(request)).isSameAs(failure);
	}

	@Test
	void getClient_whenFound_returnsClient() {
		UUID id = UUID.fromString("6d28a2f5-51ec-4c02-8a14-ccde90fa11b4");
		Client client = new Client("Example Client", "example@example.test", null);
		when(clientRepository.findById(id)).thenReturn(Optional.of(client));

		Client result = clientService.getClient(id);

		assertThat(result).isSameAs(client);
		verify(clientRepository).findById(id);
	}

	@Test
	void getClient_whenMissing_throwsNotFoundException() {
		UUID id = UUID.fromString("6d28a2f5-51ec-4c02-8a14-ccde90fa11b4");
		when(clientRepository.findById(id)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> clientService.getClient(id))
				.isInstanceOf(ClientNotFoundException.class)
				.hasMessage("Client with id '%s' was not found.".formatted(id));
	}
}
