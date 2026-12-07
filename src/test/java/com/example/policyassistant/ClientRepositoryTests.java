package com.example.policyassistant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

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

	@Test
	void saveAndFlush_whenUpdated_incrementsVersion() {
		Client saved = clientRepository.saveAndFlush(new Client("Example Client", "example@example.test", null));
		assertThat(saved.getVersion()).isZero();

		saved.update("Updated Client", "updated@example.test", "+1-555-0100");
		Client updated = clientRepository.saveAndFlush(saved);

		assertThat(updated.getVersion()).isEqualTo(1);
		assertThat(clientRepository.findById(saved.getId()).orElseThrow().getName()).isEqualTo("Updated Client");
	}

	@Test
	void saveAndFlush_whenVersionIsStale_throwsOptimisticLockingFailure() {
		Client saved = clientRepository.saveAndFlush(new Client("Example Client", "example@example.test", null));
		Client firstCopy = clientRepository.findById(saved.getId()).orElseThrow();
		Client staleCopy = clientRepository.findById(saved.getId()).orElseThrow();

		firstCopy.update("First Update", "first@example.test", null);
		clientRepository.saveAndFlush(firstCopy);
		staleCopy.update("Stale Update", "stale@example.test", null);

		assertThatThrownBy(() -> clientRepository.saveAndFlush(staleCopy))
				.isInstanceOf(ObjectOptimisticLockingFailureException.class);
	}
}
