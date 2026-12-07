package com.example.policyassistant;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.example.policyassistant.client.domain.Client;
import com.example.policyassistant.client.repository.ClientRepository;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ClientRepositoryTests {

	private final ClientRepository clientRepository;

	@Autowired
	ClientRepositoryTests(ClientRepository clientRepository) {
		this.clientRepository = clientRepository;
	}

	@Test
	void saveAndFindById_returnsPersistedClient() {
		Client saved = clientRepository.saveAndFlush(new Client("Example Client", "example@example.test", null));

		assertThat(saved.getId()).isNotNull();

		Client found = clientRepository.findById(saved.getId()).orElseThrow();
		assertThat(found.getName()).isEqualTo("Example Client");
		assertThat(found.getEmail()).isEqualTo("example@example.test");
		assertThat(found.getPhone()).isNull();
	}
}
