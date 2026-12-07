package com.example.policyassistant.client.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Represents a client managed by the single-broker learning demo. */
@Entity
@Table(name = "clients")
public class Client {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(nullable = false, length = 254)
	private String email;

	@Column(length = 32)
	private String phone;

	@Version
	@Column(nullable = false)
	private long version;

	protected Client() {
	}

	/**
	 * Creates a client entity.
	 *
	 * @param name the client's name
	 * @param email the client's email address
	 * @param phone the client's optional phone number
	 */
	public Client(String name, String email, String phone) {
		this.name = name;
		this.email = email;
		this.phone = phone;
	}

	/**
	 * Replaces the client's editable details.
	 *
	 * @param name the client's new name
	 * @param email the client's new email address
	 * @param phone the client's new optional phone number
	 */
	public void update(String name, String email, String phone) {
		this.name = name;
		this.email = email;
		this.phone = phone;
	}

	/**
	 * Returns the client identifier.
	 *
	 * @return the client UUID, or {@code null} before persistence
	 */
	public UUID getId() {
		return id;
	}

	/**
	 * Returns the client's name.
	 *
	 * @return the client's name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Returns the client's email address.
	 *
	 * @return the client's email address
	 */
	public String getEmail() {
		return email;
	}

	/**
	 * Returns the client's optional phone number.
	 *
	 * @return the phone number, or {@code null} if none was provided
	 */
	public String getPhone() {
		return phone;
	}

	/**
	 * Returns the optimistic-locking version.
	 *
	 * @return the current entity version
	 */
	public long getVersion() {
		return version;
	}
}
