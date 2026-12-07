package com.example.policyassistant.client.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.policyassistant.client.domain.Client;
import com.example.policyassistant.client.dto.CreateClientRequest;
import com.example.policyassistant.client.dto.UpdateClientRequest;
import com.example.policyassistant.client.service.ClientNotFoundException;
import com.example.policyassistant.client.service.ClientService;
import com.example.policyassistant.common.error.ApiExceptionHandler;

@WebMvcTest(controllers = ClientController.class)
@Import(ApiExceptionHandler.class)
class ClientControllerTests {

	private static final UUID CLIENT_ID = UUID.fromString("6d28a2f5-51ec-4c02-8a14-ccde90fa11b4");

	private final MockMvc mockMvc;

	@MockitoBean
	private ClientService clientService;

	@Autowired
	ClientControllerTests(MockMvc mockMvc) {
		this.mockMvc = mockMvc;
	}

	@Test
	void createClient_returnsCreatedResponseAndLocation() throws Exception {
		Client createdClient = org.mockito.Mockito.mock(Client.class);
		when(createdClient.getId()).thenReturn(CLIENT_ID);
		when(createdClient.getName()).thenReturn("Example Client");
		when(createdClient.getEmail()).thenReturn("example@example.test");
		when(createdClient.getPhone()).thenReturn("+1-555-0100");
		when(clientService.createClient(any(CreateClientRequest.class))).thenReturn(createdClient);

		mockMvc.perform(post("/api/v1/clients")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Example Client","email":"example@example.test","phone":"+1-555-0100"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/api/v1/clients/" + CLIENT_ID))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.id").value(CLIENT_ID.toString()))
				.andExpect(jsonPath("$.name").value("Example Client"))
				.andExpect(jsonPath("$.email").value("example@example.test"))
				.andExpect(jsonPath("$.phone").value("+1-555-0100"));

		verify(clientService).createClient(any(CreateClientRequest.class));
	}

	@Test
	void createClient_whenRequestIsInvalid_returnsProblemDetailWithoutCallingService() throws Exception {
		mockMvc.perform(post("/api/v1/clients")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":" ","email":"not-an-email","phone":null}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors").isArray());

		verifyNoInteractions(clientService);
	}

	@Test
	void getClient_whenFound_returnsClientResponse() throws Exception {
		Client client = org.mockito.Mockito.mock(Client.class);
		when(client.getId()).thenReturn(CLIENT_ID);
		when(client.getName()).thenReturn("Example Client");
		when(client.getEmail()).thenReturn("example@example.test");
		when(client.getPhone()).thenReturn("+1-555-0100");
		when(clientService.getClient(CLIENT_ID)).thenReturn(client);

		mockMvc.perform(get("/api/v1/clients/{id}", CLIENT_ID))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.id").value(CLIENT_ID.toString()))
				.andExpect(jsonPath("$.name").value("Example Client"))
				.andExpect(jsonPath("$.email").value("example@example.test"))
				.andExpect(jsonPath("$.phone").value("+1-555-0100"));

		verify(clientService).getClient(CLIENT_ID);
	}

	@Test
	void getClient_whenMissing_returnsNotFoundProblemDetail() throws Exception {
		when(clientService.getClient(CLIENT_ID)).thenThrow(new ClientNotFoundException(CLIENT_ID));

		mockMvc.perform(get("/api/v1/clients/{id}", CLIENT_ID))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Client not found"))
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.detail").value("Client with id '%s' was not found.".formatted(CLIENT_ID)));

		verify(clientService).getClient(CLIENT_ID);
	}

	@Test
	void updateClient_whenFound_returnsUpdatedClientResponse() throws Exception {
		Client client = org.mockito.Mockito.mock(Client.class);
		when(client.getId()).thenReturn(CLIENT_ID);
		when(client.getName()).thenReturn("Updated Client");
		when(client.getEmail()).thenReturn("updated@example.test");
		when(client.getPhone()).thenReturn(null);
		when(clientService.updateClient(eq(CLIENT_ID), any(UpdateClientRequest.class))).thenReturn(client);

		mockMvc.perform(put("/api/v1/clients/{id}", CLIENT_ID)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Updated Client","email":"updated@example.test","phone":null}
						"""))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.id").value(CLIENT_ID.toString()))
				.andExpect(jsonPath("$.name").value("Updated Client"))
				.andExpect(jsonPath("$.email").value("updated@example.test"))
				.andExpect(jsonPath("$.phone").doesNotExist());

		verify(clientService).updateClient(eq(CLIENT_ID), any(UpdateClientRequest.class));
	}

	@Test
	void updateClient_whenRequestIsInvalid_returnsProblemDetailWithoutCallingService() throws Exception {
		mockMvc.perform(put("/api/v1/clients/{id}", CLIENT_ID)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"","email":"not-an-email","phone":null}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors").isArray());

		verifyNoInteractions(clientService);
	}

	@Test
	void updateClient_whenMissing_returnsNotFoundProblemDetail() throws Exception {
		when(clientService.updateClient(eq(CLIENT_ID), any(UpdateClientRequest.class)))
				.thenThrow(new ClientNotFoundException(CLIENT_ID));

		mockMvc.perform(put("/api/v1/clients/{id}", CLIENT_ID)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Updated Client","email":"updated@example.test","phone":null}
						"""))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Client not found"))
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void updateClient_whenConcurrentlyModified_returnsConflictProblemDetail() throws Exception {
		when(clientService.updateClient(eq(CLIENT_ID), any(UpdateClientRequest.class)))
				.thenThrow(new ObjectOptimisticLockingFailureException(Client.class, CLIENT_ID));

		mockMvc.perform(put("/api/v1/clients/{id}", CLIENT_ID)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Updated Client","email":"updated@example.test","phone":null}
						"""))
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Concurrent modification"))
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.detail").value("The resource was modified by another request. Retrieve it and try again."));
	}
}
